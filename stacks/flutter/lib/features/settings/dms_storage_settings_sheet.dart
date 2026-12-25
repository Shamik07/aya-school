import 'dart:async';

import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';

import '../../core/config/org_vocabulary.dart';
import '../../core/dms/dms_api.dart';
import '../../core/dms/dms_models.dart';

/// Admin modal sheet for configuring per-organization BYO DMS Storage
/// (Google Workspace Shared Drive 100 TB or Custom S3), Max Upload Size,
/// Integrity Check, and Organization Profile (`school` vs `ngo_general`).
class DmsStorageSettingsSheet extends StatefulWidget {
  const DmsStorageSettingsSheet({
    required this.dmsApi,
    this.embedded = false,
    super.key,
  });

  final DmsApi dmsApi;

  static Future<DmsStorageConfig?> show(BuildContext context, DmsApi dmsApi) {
    return AppAdaptiveSheet.show<DmsStorageConfig>(
      context: context,
      title: 'Document Storage & Organization Profile',
      subtitle:
          'Connect Google Workspace Shared Drive (100 TB), custom S3, or switch NGO mode.',
      maxDialogWidth: 680,
      builder: (_) => DmsStorageSettingsSheet(dmsApi: dmsApi, embedded: true),
    );
  }

  final bool embedded;

  @override
  State<DmsStorageSettingsSheet> createState() =>
      _DmsStorageSettingsSheetState();
}

class _DmsStorageSettingsSheetState extends State<DmsStorageSettingsSheet> {
  static const List<int> _uploadPresetsMiB = <int>[5, 10, 25, 50, 100];

  bool _loading = true;
  bool _busy = false;
  String? _error;
  String? _statusMessage;
  bool _statusIsError = false;
  DmsStorageConfig? _config;

  String _orgProfile = AyaOrgProfile.school.wireValue;
  String _driver = 'default';
  int _selectedMaxMiB = 10;

  final _labelCtrl = TextEditingController();
  final _driveIdCtrl = TextEditingController();
  final _rootFolderIdCtrl = TextEditingController();
  final _saJsonCtrl = TextEditingController();

  final _s3EndpointCtrl = TextEditingController();
  final _s3BucketCtrl = TextEditingController();
  final _s3RegionCtrl = TextEditingController(text: 'auto');
  final _s3AccessKeyCtrl = TextEditingController();
  final _s3SecretKeyCtrl = TextEditingController();

  @override
  void initState() {
    super.initState();
    unawaited(_load());
  }

  @override
  void dispose() {
    _labelCtrl.dispose();
    _driveIdCtrl.dispose();
    _rootFolderIdCtrl.dispose();
    _saJsonCtrl.dispose();
    _s3EndpointCtrl.dispose();
    _s3BucketCtrl.dispose();
    _s3RegionCtrl.dispose();
    _s3AccessKeyCtrl.dispose();
    _s3SecretKeyCtrl.dispose();
    super.dispose();
  }

  Future<void> _load() async {
    setState(() {
      _loading = true;
      _error = null;
    });
    try {
      final cfg = await widget.dmsApi.getStorageConfig();
      if (!mounted) return;
      _applyConfig(cfg);
    } catch (e) {
      if (!mounted) return;
      setState(() => _error = 'Failed to load storage configuration: $e');
    } finally {
      if (mounted) {
        setState(() => _loading = false);
      }
    }
  }

  void _applyConfig(DmsStorageConfig cfg) {
    _config = cfg;
    _orgProfile = cfg.orgProfile;
    _driver = cfg.storageDriver;
    _selectedMaxMiB = cfg.maxUploadMiB.clamp(1, cfg.ceilingMiB);
    _labelCtrl.text = cfg.displayLabel ?? '';
    _driveIdCtrl.text = (cfg.providerConfig['drive_id'] as String?) ?? '';
    _rootFolderIdCtrl.text =
        (cfg.providerConfig['root_folder_id'] as String?) ?? '';
    _s3EndpointCtrl.text = (cfg.providerConfig['endpoint'] as String?) ?? '';
    _s3BucketCtrl.text = (cfg.providerConfig['bucket'] as String?) ?? '';
    _s3RegionCtrl.text =
        (cfg.providerConfig['region'] as String?)?.isNotEmpty == true
            ? cfg.providerConfig['region'] as String
            : 'auto';
  }

  Map<String, dynamic> _buildPayload() {
    final map = <String, dynamic>{
      'org_profile': _orgProfile,
      'storage_driver': _driver,
      'max_upload_bytes': _selectedMaxMiB * 1024 * 1024,
      if (_labelCtrl.text.trim().isNotEmpty)
        'display_label': _labelCtrl.text.trim(),
    };
    if (_driver == 'google_drive') {
      map['drive_id'] = _driveIdCtrl.text.trim();
      if (_rootFolderIdCtrl.text.trim().isNotEmpty) {
        map['root_folder_id'] = _rootFolderIdCtrl.text.trim();
      }
      if (_saJsonCtrl.text.trim().isNotEmpty) {
        map['service_account_json'] = _saJsonCtrl.text.trim();
      }
    } else if (_driver == 's3_custom') {
      map['endpoint'] = _s3EndpointCtrl.text.trim();
      map['bucket'] = _s3BucketCtrl.text.trim();
      map['region'] = _s3RegionCtrl.text.trim();
      if (_s3AccessKeyCtrl.text.trim().isNotEmpty) {
        map['access_key'] = _s3AccessKeyCtrl.text.trim();
      }
      if (_s3SecretKeyCtrl.text.trim().isNotEmpty) {
        map['secret_key'] = _s3SecretKeyCtrl.text.trim();
      }
    }
    return map;
  }

  Future<void> _save() async {
    setState(() {
      _busy = true;
      _statusMessage = null;
      _statusIsError = false;
    });
    try {
      final updated = await widget.dmsApi.updateStorageConfig(_buildPayload());
      if (!mounted) return;
      setState(() {
        _applyConfig(updated);
        _saJsonCtrl.clear();
        _s3AccessKeyCtrl.clear();
        _s3SecretKeyCtrl.clear();
        _statusMessage =
            'Saved: ${updated.driverDisplayLabel} (max ${updated.maxUploadMiB} MiB/file).';
        _statusIsError = false;
      });
    } catch (e) {
      if (!mounted) return;
      setState(() {
        _statusMessage = '$e';
        _statusIsError = true;
      });
    } finally {
      if (mounted) setState(() => _busy = false);
    }
  }

  Future<void> _testConnection() async {
    setState(() {
      _busy = true;
      _statusMessage = null;
      _statusIsError = false;
    });
    try {
      final res = await widget.dmsApi.testStorageConnection(_buildPayload());
      if (!mounted) return;
      setState(() {
        _statusMessage = res.message;
        _statusIsError = !res.ok;
      });
    } catch (e) {
      if (!mounted) return;
      setState(() {
        _statusMessage = 'Connection test failed: $e';
        _statusIsError = true;
      });
    } finally {
      if (mounted) setState(() => _busy = false);
    }
  }

  Future<void> _verifyIntegrity() async {
    setState(() {
      _busy = true;
      _statusMessage = null;
      _statusIsError = false;
    });
    try {
      final res = await widget.dmsApi.verifyStorageIntegrity(limit: 50);
      if (!mounted) return;
      setState(() {
        _statusMessage =
            res.missingCount == 0
                ? 'Integrity verified: ${res.healthyCount}/${res.checkedCount} recent files present in storage.'
                : 'Warning: ${res.missingCount} of ${res.checkedCount} files are missing in remote storage.';
        _statusIsError = res.missingCount > 0;
      });
    } catch (e) {
      if (!mounted) return;
      setState(() {
        _statusMessage = 'Integrity check failed: $e';
        _statusIsError = true;
      });
    } finally {
      if (mounted) setState(() => _busy = false);
    }
  }

  Future<void> _seedNgoStarterPack() async {
    setState(() {
      _busy = true;
      _statusMessage = null;
      _statusIsError = false;
    });
    try {
      final res = await widget.dmsApi.seedNgoStarterPack();
      if (!mounted) return;
      setState(() {
        _orgProfile = res.orgProfile;
        _statusMessage =
            'NGO Starter Pack ready: ${res.foldersCreated} statutory folders & ${res.requirementsCreated} compliance checklists added.';
        _statusIsError = false;
      });
    } catch (e) {
      if (!mounted) return;
      setState(() {
        _statusMessage = 'Failed to seed NGO starter pack: $e';
        _statusIsError = true;
      });
    } finally {
      if (mounted) setState(() => _busy = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final ceilingMiB = _config?.ceilingMiB ?? 100;

    final bodyContent =
        _loading
            ? const Padding(
              padding: EdgeInsets.symmetric(vertical: 48),
              child: Center(child: CircularProgressIndicator()),
            )
            : _error != null
            ? Padding(
              padding: const EdgeInsets.all(20),
              child: Text(_error!, style: TextStyle(color: scheme.error)),
            )
            : Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              mainAxisSize: MainAxisSize.min,
              children: [
                if (_statusMessage != null) ...[
                  Container(
                    width: double.infinity,
                    padding: const EdgeInsets.all(10),
                    decoration: BoxDecoration(
                      color:
                          _statusIsError
                              ? scheme.errorContainer
                              : scheme.primaryContainer,
                      borderRadius: BorderRadius.circular(10),
                    ),
                    child: Text(
                      _statusMessage!,
                      style: theme.textTheme.bodySmall?.copyWith(
                        color:
                            _statusIsError
                                ? scheme.onErrorContainer
                                : scheme.onPrimaryContainer,
                      ),
                    ),
                  ),
                  const SizedBox(height: 12),
                ],
                const AppSectionHeader(title: 'Organization Profile'),
                const SizedBox(height: 6),
                Wrap(
                  spacing: 12,
                  runSpacing: 8,
                  crossAxisAlignment: WrapCrossAlignment.center,
                  children: [
                    SegmentedButton<String>(
                      segments: const [
                        ButtonSegment(
                          value: 'school',
                          icon: Icon(Icons.school_outlined, size: 18),
                          label: Text('School / Edu NGO'),
                        ),
                        ButtonSegment(
                          value: 'ngo_general',
                          icon: Icon(
                            Icons.volunteer_activism_outlined,
                            size: 18,
                          ),
                          label: Text('General NGO / Trust'),
                        ),
                      ],
                      selected: <String>{_orgProfile},
                      onSelectionChanged:
                          _busy
                              ? null
                              : (sel) =>
                                  setState(() => _orgProfile = sel.first),
                    ),
                    if (_orgProfile == 'ngo_general')
                      OutlinedButton.icon(
                        onPressed:
                            _busy
                                ? null
                                : () => unawaited(_seedNgoStarterPack()),
                        icon: const Icon(
                          Icons.auto_fix_high_outlined,
                          size: 18,
                        ),
                        label: const Text(
                          'Load NGO Statutory Starter Pack (12A / 80G / FCRA)',
                        ),
                      ),
                  ],
                ),
                const SizedBox(height: 16),
                const AppSectionHeader(title: 'Storage Backend'),
                const SizedBox(height: 6),
                SegmentedButton<String>(
                  segments: const [
                    ButtonSegment(value: 'default', label: Text('Aya Managed')),
                    ButtonSegment(
                      value: 'google_drive',
                      label: Text('Google Drive'),
                    ),
                    ButtonSegment(value: 's3_custom', label: Text('Custom S3')),
                  ],
                  selected: <String>{_driver},
                  onSelectionChanged:
                      _busy
                          ? null
                          : (sel) => setState(() => _driver = sel.first),
                ),
                const SizedBox(height: 12),
                TextField(
                  controller: _labelCtrl,
                  decoration: const InputDecoration(
                    isDense: true,
                    labelText: 'Storage Display Label (optional)',
                    hintText: 'e.g. Seva Trust — Google Shared Drive',
                    border: OutlineInputBorder(),
                  ),
                ),
                const SizedBox(height: 12),
                if (_driver == 'google_drive')
                  _buildGoogleDriveFields(theme, scheme),
                if (_driver == 's3_custom') _buildCustomS3Fields(),
                const SizedBox(height: 16),
                AppSectionHeader(
                  title:
                      'Max Upload Size per File (Server Ceiling: $ceilingMiB MiB)',
                ),
                const SizedBox(height: 6),
                Wrap(
                  spacing: 8,
                  runSpacing: 8,
                  children: [
                    for (final mb in _uploadPresetsMiB)
                      if (mb <= ceilingMiB)
                        ChoiceChip(
                          label: Text('$mb MiB'),
                          selected: _selectedMaxMiB == mb,
                          onSelected:
                              _busy
                                  ? null
                                  : (_) => setState(() => _selectedMaxMiB = mb),
                        ),
                  ],
                ),
                const SizedBox(height: 16),
                SizedBox(
                  width: double.infinity,
                  child: FilledButton.icon(
                    onPressed: _busy ? null : () => unawaited(_save()),
                    icon: const Icon(Icons.save_outlined, size: 18),
                    label: const Text('Save Configuration'),
                  ),
                ),
                const SizedBox(height: 10),
                Row(
                  children: [
                    Expanded(
                      child: OutlinedButton.icon(
                        onPressed:
                            _busy ? null : () => unawaited(_testConnection()),
                        icon: const Icon(
                          Icons.wifi_tethering_outlined,
                          size: 18,
                        ),
                        label: const Text(
                          'Test Connection',
                          maxLines: 1,
                          overflow: TextOverflow.ellipsis,
                        ),
                      ),
                    ),
                    const SizedBox(width: 10),
                    Expanded(
                      child: OutlinedButton.icon(
                        onPressed:
                            _busy ? null : () => unawaited(_verifyIntegrity()),
                        icon: const Icon(
                          Icons.verified_user_outlined,
                          size: 18,
                        ),
                        label: const Text(
                          'Verify Integrity',
                          maxLines: 1,
                          overflow: TextOverflow.ellipsis,
                        ),
                      ),
                    ),
                  ],
                ),
              ],
            );

    if (widget.embedded) {
      return bodyContent;
    }

    return Column(
      children: [
        Padding(
          padding: const EdgeInsets.fromLTRB(20, 14, 14, 8),
          child: Row(
            children: [
              Icon(Icons.cloud_sync_outlined, color: scheme.primary),
              const SizedBox(width: 12),
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(
                      'Document Storage & Organization Profile',
                      style: theme.textTheme.titleMedium?.copyWith(
                        fontWeight: FontWeight.w700,
                      ),
                    ),
                    Text(
                      'Connect Google Workspace Shared Drive (100 TB), custom S3, or switch NGO mode.',
                      style: theme.textTheme.bodySmall?.copyWith(
                        color: scheme.onSurfaceVariant,
                      ),
                    ),
                  ],
                ),
              ),
              IconButton(
                onPressed: () => Navigator.of(context).pop(_config),
                icon: const Icon(Icons.close),
                tooltip: 'Close',
              ),
            ],
          ),
        ),
        const Divider(height: 1),
        Expanded(
          child: SingleChildScrollView(
            padding: const EdgeInsets.all(20),
            child: bodyContent,
          ),
        ),
      ],
    );
  }

  Widget _buildGoogleDriveFields(ThemeData theme, ColorScheme scheme) {
    final savedEmail =
        (_config?.providerConfig['client_email'] as String?) ?? '';
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Container(
          width: double.infinity,
          padding: const EdgeInsets.all(12),
          decoration: BoxDecoration(
            color: scheme.surfaceContainerHighest,
            borderRadius: BorderRadius.circular(12),
          ),
          child: Text(
            'Quick Setup (Google Workspace for Nonprofits 100 TB):\n'
            '1. Create a Shared Drive (e.g. "Aya DMS Vault") in Google Drive.\n'
            '2. Create a Google Cloud Service Account & download its JSON key.\n'
            '3. Add that Service Account email as "Content Manager" on the Shared Drive.\n'
            '4. Paste the Shared Drive ID (from its URL) and JSON key below, then click Test Connection.',
            style: theme.textTheme.bodySmall,
          ),
        ),
        const SizedBox(height: 12),
        if (savedEmail.isNotEmpty) ...[
          Text(
            'Connected Service Account: $savedEmail',
            style: theme.textTheme.bodySmall?.copyWith(
              color: scheme.primary,
              fontWeight: FontWeight.w600,
            ),
          ),
          const SizedBox(height: 8),
        ],
        TextField(
          controller: _driveIdCtrl,
          decoration: const InputDecoration(
            labelText: 'Google Shared Drive ID',
            hintText: 'e.g. 0ABcDeFgHiJkLmNoPqR',
            border: OutlineInputBorder(),
          ),
        ),
        const SizedBox(height: 12),
        TextField(
          controller: _rootFolderIdCtrl,
          decoration: const InputDecoration(
            labelText:
                'Root Folder ID (optional, defaults to Shared Drive root)',
            border: OutlineInputBorder(),
          ),
        ),
        const SizedBox(height: 12),
        TextField(
          controller: _saJsonCtrl,
          minLines: 3,
          maxLines: 5,
          decoration: InputDecoration(
            labelText:
                savedEmail.isNotEmpty
                    ? 'Service Account JSON Key (leave blank to keep existing)'
                    : 'Service Account JSON Key',
            hintText:
                '{"type": "service_account", "client_email": "...", "private_key": "..."}',
            border: const OutlineInputBorder(),
          ),
        ),
      ],
    );
  }

  Widget _buildCustomS3Fields() {
    return Column(
      children: [
        TextField(
          controller: _s3EndpointCtrl,
          decoration: const InputDecoration(
            labelText: 'S3-Compatible Endpoint URL',
            hintText:
                'https://s3.ap-south-1.amazonaws.com or https://storage.googleapis.com',
            border: OutlineInputBorder(),
          ),
        ),
        const SizedBox(height: 12),
        Row(
          children: [
            Expanded(
              child: TextField(
                controller: _s3BucketCtrl,
                decoration: const InputDecoration(
                  labelText: 'Bucket Name',
                  border: OutlineInputBorder(),
                ),
              ),
            ),
            const SizedBox(width: 12),
            Expanded(
              child: TextField(
                controller: _s3RegionCtrl,
                decoration: const InputDecoration(
                  labelText: 'Region',
                  hintText: 'ap-south-1 or auto',
                  border: OutlineInputBorder(),
                ),
              ),
            ),
          ],
        ),
        const SizedBox(height: 12),
        TextField(
          controller: _s3AccessKeyCtrl,
          decoration: const InputDecoration(
            labelText: 'Access Key ID (leave blank to keep existing)',
            border: OutlineInputBorder(),
          ),
        ),
        const SizedBox(height: 12),
        TextField(
          controller: _s3SecretKeyCtrl,
          obscureText: true,
          decoration: const InputDecoration(
            labelText: 'Secret Access Key (leave blank to keep existing)',
            border: OutlineInputBorder(),
          ),
        ),
      ],
    );
  }
}
