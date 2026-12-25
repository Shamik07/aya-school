import 'dart:async';
import 'dart:convert';
import 'dart:typed_data';

import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';
import 'package:pdfrx/pdfrx.dart';
import 'package:url_launcher/url_launcher.dart';

import '../../core/diagnostics/diagnostics.dart';
import '../../core/dms/dms_api.dart';
import '../../core/dms/dms_models.dart';
import '../../core/dms/file_download_adapter.dart';

Future<void> showDmsInlinePreviewModal({
  required BuildContext context,
  required DmsDocument document,
  required DmsApi dmsApi,
  required FileDownloadAdapter fileDownloader,
  int? versionId,
  Diagnostics diagnostics = const NoopDiagnostics(),
}) {
  return AppAdaptiveSheet.show<void>(
    context: context,
    title: document.title,
    subtitle:
        document.currentVersion != null
            ? '${document.currentVersion!.originalFilename} • ${document.currentVersion!.formattedSize}'
            : document.category,
    maxDialogWidth: 880,
    builder:
        (_) => DmsInlinePreview(
          document: document,
          dmsApi: dmsApi,
          fileDownloader: fileDownloader,
          versionId: versionId,
          height: 540,
          diagnostics: diagnostics,
        ),
  );
}

/// Authenticated inline DMS 2.0 previewer (`pdfrx` PDF + `AppZoomableImagePreview` + Text/CSV/Office).
class DmsInlinePreview extends StatefulWidget {
  const DmsInlinePreview({
    required this.document,
    required this.dmsApi,
    required this.fileDownloader,
    this.versionId,
    this.height = 520,
    this.diagnostics = const NoopDiagnostics(),
    this.onPreviewStateChanged,
    super.key,
  });

  final DmsDocument document;
  final DmsApi dmsApi;
  final FileDownloadAdapter fileDownloader;
  final int? versionId;
  final double height;
  final Diagnostics diagnostics;
  final ValueChanged<bool>? onPreviewStateChanged;

  @override
  State<DmsInlinePreview> createState() => _DmsInlinePreviewState();
}

class _DmsInlinePreviewState extends State<DmsInlinePreview> {
  final PdfViewerController _pdfController = PdfViewerController();

  DmsDownloadResult? _previewData;
  DmsPresignResult? _presignInfo;
  bool _loading = true;
  bool _pdfEngineReady = false;
  String? _error;
  int _fallbackPage = 1;
  double _fallbackZoom = 1.0;
  int _previewRequestId = 0;

  bool get _isHeadlessTestBinding =>
      WidgetsBinding.instance.runtimeType.toString().contains('Test');

  @override
  void initState() {
    super.initState();
    unawaited(_loadPreview());
  }

  @override
  void didUpdateWidget(covariant DmsInlinePreview oldWidget) {
    super.didUpdateWidget(oldWidget);
    if (oldWidget.document.documentId != widget.document.documentId ||
        oldWidget.versionId != widget.versionId ||
        oldWidget.document.versionCount != widget.document.versionCount) {
      unawaited(_loadPreview());
    }
  }

  Future<void> _loadPreview() async {
    if (widget.document.isLegacy) {
      setState(() {
        _loading = false;
        _error = null;
        _previewData = null;
      });
      widget.onPreviewStateChanged?.call(true);
      return;
    }

    final requestId = ++_previewRequestId;
    widget.onPreviewStateChanged?.call(false);
    setState(() {
      _loading = true;
      _error = null;
      _presignInfo = null;
      _fallbackPage = 1;
      _fallbackZoom = 1.0;
    });

    try {
      final targetVersion =
          widget.versionId == null
              ? widget.document.currentVersion
              : widget.document.versions
                  .where((v) => v.versionId == widget.versionId)
                  .firstOrNull;
      final prefersPresign =
          targetVersion != null && targetVersion.prefersPresignedStream;

      DmsPresignResult? presign;
      DmsDownloadResult result;
      if (prefersPresign) {
        presign = await widget.dmsApi.presignDocument(
          widget.document.documentId,
          versionId: widget.versionId,
        );
        result = await widget.dmsApi.previewDocument(
          widget.document.documentId,
          versionId: widget.versionId,
          presignToken: presign.presignToken,
        );
      } else {
        result = await widget.dmsApi.previewDocument(
          widget.document.documentId,
          versionId: widget.versionId,
        );
      }

      var engineReady = false;
      if (result.mimeType.toLowerCase().contains('pdf') &&
          !_isHeadlessTestBinding) {
        try {
          await pdfrxFlutterInitialize();
          engineReady = true;
        } catch (_) {
          engineReady = false;
        }
      }

      if (!mounted || requestId != _previewRequestId) return;
      widget.diagnostics.record(DiagnosticEvent.dmsReadSucceeded);
      setState(() {
        _presignInfo = presign;
        _previewData = result;
        _pdfEngineReady = engineReady;
        _loading = false;
      });
      widget.onPreviewStateChanged?.call(true);
    } catch (error, stackTrace) {
      widget.diagnostics.recordError(
        DiagnosticEvent.dmsReadFailed,
        error,
        stackTrace,
      );
      if (!mounted || requestId != _previewRequestId) return;
      setState(() {
        _error = 'Could not stream authenticated preview.';
        _loading = false;
      });
      widget.onPreviewStateChanged?.call(false);
    }
  }

  Future<void> _downloadCurrent() async {
    try {
      final res =
          _previewData ??
          await widget.dmsApi.downloadDocument(
            widget.document.documentId,
            versionId: widget.versionId,
          );
      await widget.fileDownloader.saveBytes(
        filename: res.filename,
        bytes: res.bytes,
        mimeType: res.mimeType,
      );
      if (!mounted) return;
      ScaffoldMessenger.of(context)
        ..clearSnackBars()
        ..showSnackBar(SnackBar(content: Text('Downloaded ${res.filename}')));
    } catch (_) {
      if (!mounted) return;
      ScaffoldMessenger.of(
        context,
      ).showSnackBar(const SnackBar(content: Text('Could not download file.')));
    }
  }

  bool _isAllowedExternalUrl(Uri uri) {
    final scheme = uri.scheme.toLowerCase();
    if (scheme == 'https') return true;
    if (scheme == 'http') {
      final host = uri.host.toLowerCase();
      return host == '127.0.0.1' || host == 'localhost';
    }
    return false;
  }

  Future<void> _openPresignedExternal(String url) async {
    final parsed = Uri.tryParse(url);
    if (parsed == null || !_isAllowedExternalUrl(parsed)) {
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(
          content: Text(
            'External preview blocked: insecure or unsupported URL.',
          ),
        ),
      );
      return;
    }
    await launchUrl(parsed, mode: LaunchMode.externalApplication);
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;

    if (widget.document.isLegacy) {
      return Card(
        child: Padding(
          padding: const EdgeInsets.all(16),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            mainAxisSize: MainAxisSize.min,
            children: [
              const AppStatusBadge(
                label: 'Read-only legacy record',
                tone: AppStatusTone.warning,
              ),
              const SizedBox(height: 8),
              Text(
                widget.document.externalUrl ??
                    'Legacy student_documents archive entry.',
                style: theme.textTheme.bodyMedium,
              ),
            ],
          ),
        ),
      );
    }

    if (_loading) {
      return SizedBox(
        height: widget.height,
        child: const AppSkeletonList(label: 'Streaming authenticated preview'),
      );
    }

    if (_error != null || _previewData == null) {
      return AppErrorState(
        title: 'Preview unavailable',
        message: _error ?? 'No preview bytes returned.',
        onRetry: _loadPreview,
      );
    }

    final data = _previewData!;
    final mime = data.mimeType.toLowerCase();

    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      mainAxisSize: MainAxisSize.min,
      children: [
        if (_presignInfo != null) ...[
          Card(
            color: scheme.secondaryContainer,
            child: Padding(
              padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 8),
              child: Row(
                children: [
                  Icon(
                    Icons.bolt_outlined,
                    size: 18,
                    color: scheme.onSecondaryContainer,
                  ),
                  const SizedBox(width: 8),
                  Expanded(
                    child: Text(
                      '5-minute presigned R2 stream active (>5 MB direct delivery)',
                      style: theme.textTheme.labelMedium?.copyWith(
                        color: scheme.onSecondaryContainer,
                      ),
                    ),
                  ),
                  if (_presignInfo!.url.startsWith('http'))
                    TextButton(
                      onPressed:
                          () => unawaited(
                            _openPresignedExternal(_presignInfo!.url),
                          ),
                      child: const Text('Open Stream'),
                    ),
                ],
              ),
            ),
          ),
          const SizedBox(height: 8),
        ],
        SizedBox(
          height: widget.height,
          child: _buildMimeSurface(context, data, mime),
        ),
      ],
    );
  }

  Widget _buildMimeSurface(
    BuildContext context,
    DmsDownloadResult data,
    String mime,
  ) {
    if (mime.contains('pdf')) {
      return _buildPdfSurface(context, data);
    }
    if (mime.startsWith('image/')) {
      return AppZoomableImagePreview(
        imageProvider: MemoryImage(data.bytes),
        title: data.filename,
        metadataLabel: '${_formatBytes(data.bytes.length)} • ${data.mimeType}',
        semanticLabel: 'Inline image scan preview for ${data.filename}',
        actions: [
          IconButton(
            tooltip: 'Download previewed image',
            onPressed: () => unawaited(_downloadCurrent()),
            icon: const Icon(Icons.download_outlined),
          ),
        ],
      );
    }
    if (mime.contains('csv')) {
      return _buildCsvSurface(context, data);
    }
    if (mime.startsWith('text/')) {
      return _buildTextSurface(context, data);
    }
    return _buildOfficeMetadataSurface(context, data);
  }

  Widget _buildPdfSurface(BuildContext context, DmsDownloadResult data) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final extractedLines = _extractPdfReadableLines(data.bytes);

    return Card(
      clipBehavior: Clip.antiAlias,
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          DecoratedBox(
            decoration: BoxDecoration(
              color: scheme.surfaceContainerLow,
              border: Border(bottom: BorderSide(color: scheme.outlineVariant)),
            ),
            child: Padding(
              padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 6),
              child: Wrap(
                alignment: WrapAlignment.spaceBetween,
                crossAxisAlignment: WrapCrossAlignment.center,
                spacing: 8,
                runSpacing: 4,
                children: [
                  Row(
                    mainAxisSize: MainAxisSize.min,
                    children: [
                      Icon(
                        Icons.picture_as_pdf_outlined,
                        size: 18,
                        color: scheme.primary,
                      ),
                      const SizedBox(width: 8),
                      Flexible(
                        child: Text(
                          '${data.filename} • ${_formatBytes(data.bytes.length)}',
                          style: theme.textTheme.labelLarge?.copyWith(
                            fontWeight: FontWeight.w600,
                          ),
                          overflow: TextOverflow.ellipsis,
                        ),
                      ),
                    ],
                  ),
                  Row(
                    mainAxisSize: MainAxisSize.min,
                    children: [
                      IconButton(
                        tooltip: 'Previous PDF page',
                        onPressed: () {
                          if (_pdfEngineReady && _pdfController.isReady) {
                            final current = _pdfController.pageNumber ?? 1;
                            if (current > 1) {
                              unawaited(
                                _pdfController.goToPage(
                                  pageNumber: current - 1,
                                ),
                              );
                            }
                          } else if (_fallbackPage > 1) {
                            setState(() => _fallbackPage -= 1);
                          }
                        },
                        icon: const Icon(Icons.chevron_left),
                      ),
                      Text(
                        _pdfEngineReady && _pdfController.isReady
                            ? 'Page ${_pdfController.pageNumber ?? 1}/${_pdfController.pageCount}'
                            : 'Page $_fallbackPage',
                        style: theme.textTheme.labelMedium,
                      ),
                      IconButton(
                        tooltip: 'Next PDF page',
                        onPressed: () {
                          if (_pdfEngineReady && _pdfController.isReady) {
                            final current = _pdfController.pageNumber ?? 1;
                            if (current < _pdfController.pageCount) {
                              unawaited(
                                _pdfController.goToPage(
                                  pageNumber: current + 1,
                                ),
                              );
                            }
                          } else {
                            setState(() => _fallbackPage += 1);
                          }
                        },
                        icon: const Icon(Icons.chevron_right),
                      ),
                      IconButton(
                        tooltip: 'Zoom out PDF',
                        onPressed: () {
                          if (_pdfEngineReady && _pdfController.isReady) {
                            unawaited(_pdfController.zoomDown());
                          } else {
                            setState(
                              () =>
                                  _fallbackZoom = (_fallbackZoom - 0.25).clamp(
                                    0.75,
                                    2.5,
                                  ),
                            );
                          }
                        },
                        icon: const Icon(Icons.zoom_out),
                      ),
                      IconButton(
                        tooltip: 'Zoom in PDF',
                        onPressed: () {
                          if (_pdfEngineReady && _pdfController.isReady) {
                            unawaited(_pdfController.zoomUp());
                          } else {
                            setState(
                              () =>
                                  _fallbackZoom = (_fallbackZoom + 0.25).clamp(
                                    0.75,
                                    2.5,
                                  ),
                            );
                          }
                        },
                        icon: const Icon(Icons.zoom_in),
                      ),
                      IconButton(
                        tooltip: 'Download PDF',
                        onPressed: () => unawaited(_downloadCurrent()),
                        icon: const Icon(Icons.download_outlined),
                      ),
                    ],
                  ),
                ],
              ),
            ),
          ),
          Expanded(
            child:
                _pdfEngineReady
                    ? PdfViewer.data(
                      data.bytes,
                      sourceName:
                          'aya-dms-${widget.document.documentId}-v${widget.versionId ?? 0}-${data.sha256}',
                      controller: _pdfController,
                      params: PdfViewerParams(
                        backgroundColor: scheme.surfaceContainerLowest,
                        pageDropShadow: null,
                        onViewerReady: (_, _) {
                          if (mounted) setState(() {});
                        },
                        onPageChanged: (_) {
                          if (mounted) setState(() {});
                        },
                        errorBannerBuilder:
                            (ctx, _, _, _) => _buildPdfFallbackSheet(
                              ctx,
                              data,
                              extractedLines,
                            ),
                      ),
                    )
                    : _buildPdfFallbackSheet(context, data, extractedLines),
          ),
        ],
      ),
    );
  }

  Widget _buildPdfFallbackSheet(
    BuildContext context,
    DmsDownloadResult data,
    List<String> extractedLines,
  ) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;

    return ColoredBox(
      color: scheme.surfaceContainerLowest,
      child: SingleChildScrollView(
        padding: const EdgeInsets.all(16),
        child: Center(
          child: ConstrainedBox(
            constraints: const BoxConstraints(maxWidth: 640),
            child: DecoratedBox(
              decoration: BoxDecoration(
                color: scheme.surface,
                borderRadius: BorderRadius.circular(12),
                border: Border.all(color: scheme.outlineVariant),
              ),
              child: Padding(
                padding: const EdgeInsets.all(20),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Wrap(
                      spacing: 8,
                      runSpacing: 8,
                      children: [
                        const AppStatusBadge(
                          label: 'Authenticated PDF Preview',
                          tone: AppStatusTone.primary,
                        ),
                        AppStatusBadge(
                          label: '${(_fallbackZoom * 100).round()}%',
                        ),
                      ],
                    ),
                    const SizedBox(height: 12),
                    Text(
                      widget.document.title,
                      style: theme.textTheme.titleMedium?.copyWith(
                        fontWeight: FontWeight.w700,
                      ),
                    ),
                    const SizedBox(height: 8),
                    if (extractedLines.isNotEmpty)
                      for (final line in extractedLines)
                        Padding(
                          padding: const EdgeInsets.only(bottom: 6),
                          child: Text(
                            line,
                            style: theme.textTheme.bodyMedium?.copyWith(
                              fontSize: 13 * _fallbackZoom.clamp(0.85, 1.4),
                            ),
                          ),
                        )
                    else
                      Text(
                        'PDF document verified (${_formatBytes(data.bytes.length)}). Use Download PDF to save a local copy.',
                        style: theme.textTheme.bodyMedium?.copyWith(
                          color: scheme.onSurfaceVariant,
                        ),
                      ),
                  ],
                ),
              ),
            ),
          ),
        ),
      ),
    );
  }

  Widget _buildTextSurface(BuildContext context, DmsDownloadResult data) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final textContent = utf8.decode(data.bytes, allowMalformed: true);

    return Card(
      clipBehavior: Clip.antiAlias,
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          _buildSimpleToolbar(context, data, Icons.article_outlined),
          Expanded(
            child: SingleChildScrollView(
              padding: const EdgeInsets.all(16),
              child: SelectableText(
                textContent.isEmpty ? '(Empty text document)' : textContent,
                style: theme.textTheme.bodyMedium?.copyWith(
                  color: scheme.onSurface,
                ),
              ),
            ),
          ),
        ],
      ),
    );
  }

  Widget _buildCsvSurface(BuildContext context, DmsDownloadResult data) {
    final raw = utf8.decode(data.bytes, allowMalformed: true).trim();
    final lines =
        raw
            .split(RegExp(r'\r?\n'))
            .where((l) => l.trim().isNotEmpty)
            .take(50)
            .toList();
    if (lines.isEmpty) {
      return _buildTextSurface(context, data);
    }
    final rows = [for (final line in lines) line.split(',')];
    final colCount = rows.first.length;

    return Card(
      clipBehavior: Clip.antiAlias,
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          _buildSimpleToolbar(context, data, Icons.table_chart_outlined),
          Expanded(
            child: SingleChildScrollView(
              padding: const EdgeInsets.all(12),
              child: SingleChildScrollView(
                scrollDirection: Axis.horizontal,
                child: DataTable(
                  columns: [
                    for (var c = 0; c < colCount; c++)
                      DataColumn(label: Text(rows.first[c].trim())),
                  ],
                  rows: [
                    for (final r in rows.skip(1))
                      DataRow(
                        cells: [
                          for (var c = 0; c < colCount; c++)
                            DataCell(Text(c < r.length ? r[c].trim() : '')),
                        ],
                      ),
                  ],
                ),
              ),
            ),
          ),
        ],
      ),
    );
  }

  Widget _buildOfficeMetadataSurface(
    BuildContext context,
    DmsDownloadResult data,
  ) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    return Card(
      child: Center(
        child: Padding(
          padding: const EdgeInsets.all(24),
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              Icon(Icons.description_outlined, size: 40, color: scheme.primary),
              const SizedBox(height: 12),
              Text(data.filename, style: theme.textTheme.titleMedium),
              const SizedBox(height: 4),
              Text(
                '${_formatBytes(data.bytes.length)} • ${data.mimeType}',
                style: theme.textTheme.bodySmall?.copyWith(
                  color: scheme.onSurfaceVariant,
                ),
                textAlign: TextAlign.center,
              ),
              const SizedBox(height: 16),
              AppButton(
                label: 'Download Office File',
                icon: Icons.download_outlined,
                onPressed: () => unawaited(_downloadCurrent()),
              ),
            ],
          ),
        ),
      ),
    );
  }

  Widget _buildSimpleToolbar(
    BuildContext context,
    DmsDownloadResult data,
    IconData icon,
  ) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    return DecoratedBox(
      decoration: BoxDecoration(
        color: scheme.surfaceContainerLow,
        border: Border(bottom: BorderSide(color: scheme.outlineVariant)),
      ),
      child: Padding(
        padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 6),
        child: Row(
          children: [
            Icon(icon, size: 18, color: scheme.primary),
            const SizedBox(width: 8),
            Expanded(
              child: Text(
                '${data.filename} • ${_formatBytes(data.bytes.length)}',
                style: theme.textTheme.labelLarge?.copyWith(
                  fontWeight: FontWeight.w600,
                ),
                overflow: TextOverflow.ellipsis,
              ),
            ),
            IconButton(
              tooltip: 'Download file',
              onPressed: () => unawaited(_downloadCurrent()),
              icon: const Icon(Icons.download_outlined),
            ),
          ],
        ),
      ),
    );
  }

  static List<String> _extractPdfReadableLines(Uint8List bytes) {
    final raw = latin1.decode(bytes, allowInvalid: true);
    final matches = RegExp(r'\(([^()]{2,200})\)\s*Tj').allMatches(raw);
    final lines = <String>[];
    for (final m in matches) {
      final cleaned =
          (m.group(1) ?? '')
              .replaceAll(r'\(', '(')
              .replaceAll(r'\)', ')')
              .replaceAll(r'\\', r'\')
              .trim();
      if (cleaned.isNotEmpty) {
        lines.add(cleaned);
      }
    }
    return lines;
  }

  static String _formatBytes(int bytes) {
    if (bytes < 1024) return '$bytes B';
    final kb = bytes / 1024;
    if (kb < 1024) return '${kb.toStringAsFixed(1)} KB';
    return '${(kb / 1024).toStringAsFixed(2)} MB';
  }
}
