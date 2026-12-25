import 'dart:async';

import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';

import '../../app/routes.dart';
import '../../core/auth/auth_api.dart';
import '../../core/config/url_sync.dart';
import '../../core/diagnostics/diagnostics.dart';
import '../../core/ops/ops_api.dart';
import '../../core/ops/ops_models.dart';

/// Public School Explorer (`S1.1`, `S1.3`) backed by `GET /api/v1/guest-schools`.
class GuestExplorerView extends StatefulWidget {
  const GuestExplorerView({
    required this.authApi,
    required this.opsApi,
    this.diagnostics = const NoopDiagnostics(),
    this.initialSchoolId,
    super.key,
  });

  final AuthApi authApi;
  final OpsApi opsApi;
  final Diagnostics diagnostics;
  final int? initialSchoolId;

  @override
  State<GuestExplorerView> createState() => _GuestExplorerViewState();
}

class _GuestExplorerViewState extends State<GuestExplorerView> {
  final TextEditingController _searchCtrl = TextEditingController();
  List<GuestSchool> _schools = const [];
  GuestSchool? _selectedSchool;
  GuestSchoolResultsBundle? _results;
  bool _loading = true;
  bool _loadingResults = false;
  String? _error;
  String? _resultsError;
  String _query = '';
  int _selectSeq = 0;

  @override
  void initState() {
    super.initState();
    unawaited(_loadSchools());
  }

  @override
  void dispose() {
    _searchCtrl.dispose();
    super.dispose();
  }

  Future<void> _loadSchools() async {
    setState(() {
      _loading = true;
      _error = null;
    });
    try {
      final loaded = await widget.opsApi.listGuestSchools();
      widget.diagnostics.record(DiagnosticEvent.opsReadSucceeded);
      if (!mounted) return;
      setState(() {
        _schools = loaded;
        _loading = false;
      });
      if (loaded.isNotEmpty && _selectedSchool == null) {
        final urlState = AyaUrlSync.readState();
        final requestedId =
            widget.initialSchoolId ??
            urlState.exploreSchoolId ??
            urlState.schoolId;
        final initialMatch =
            requestedId != null
                ? loaded
                    .where(
                      (s) =>
                          s.guestSchoolId == requestedId ||
                          s.schoolId == requestedId,
                    )
                    .firstOrNull
                : null;
        unawaited(_selectSchool(initialMatch ?? loaded.first));
      }
    } catch (error, stack) {
      widget.diagnostics.recordError(
        DiagnosticEvent.opsReadFailed,
        error,
        stack,
      );
      if (!mounted) return;
      setState(() {
        _loading = false;
        _error = 'Could not load public schools. Please try again.';
      });
    }
  }

  Future<void> _selectSchool(GuestSchool school) async {
    final seq = ++_selectSeq;
    setState(() {
      _selectedSchool = school;
      _loadingResults = true;
      _resultsError = null;
    });
    AyaUrlSync.replaceUrl(
      path: '${AppRoutes.explore}/${school.guestSchoolId}',
      queryParameters: <String, String?>{'schoolId': '${school.guestSchoolId}'},
    );
    try {
      final bundle = await widget.opsApi.getGuestSchoolResults(
        school.guestSchoolId,
      );
      widget.diagnostics.record(DiagnosticEvent.opsReadSucceeded);
      if (!mounted || seq != _selectSeq) return;
      setState(() {
        _results = bundle;
        _loadingResults = false;
      });
    } catch (error, stack) {
      widget.diagnostics.recordError(
        DiagnosticEvent.opsReadFailed,
        error,
        stack,
      );
      if (!mounted || seq != _selectSeq) return;
      setState(() {
        _results = null;
        _loadingResults = false;
        _resultsError = 'Could not load published results for this school.';
      });
    }
  }

  Future<void> _exitGuest(
    BuildContext context,
    String targetRoute, {
    Object? arguments,
  }) async {
    try {
      try {
        await widget.authApi.signOut();
      } catch (error, stack) {
        widget.diagnostics.recordError(
          DiagnosticEvent.authSignOutFailed,
          error,
          stack,
        );
      }
    } finally {
      AyaUrlSync.replaceUrl(
        path: targetRoute,
        queryParameters: const <String, String?>{'schoolId': null},
      );
      if (context.mounted) {
        unawaited(
          Navigator.of(context).pushNamedAndRemoveUntil(
            targetRoute,
            (_) => false,
            arguments: arguments,
          ),
        );
      }
    }
  }

  static String _formatResultStats(GuestSchoolResult r) {
    final parts = <String>[
      if (r.overallAverage != null) 'Average score: ${r.overallAverage}%',
      if (r.overallFirst != null) 'First division: ${r.overallFirst}%',
      if (r.overallSecond != null) 'Second division: ${r.overallSecond}%',
      if (r.overallThird != null) 'Third division: ${r.overallThird}%',
    ];
    return parts.isEmpty
        ? 'Summary figures not published yet'
        : parts.join(' • ');
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final surfaces = AppTheme.surfaceOf(context);
    final filtered =
        _query.trim().isEmpty
            ? _schools
            : _schools
                .where(
                  (s) =>
                      s.title.toLowerCase().contains(_query.toLowerCase()) ||
                      s.description.toLowerCase().contains(
                        _query.toLowerCase(),
                      ) ||
                      s.abb.toLowerCase().contains(_query.toLowerCase()),
                )
                .toList();

    return Scaffold(
      appBar: AppBar(
        backgroundColor: scheme.surfaceContainerLow,
        surfaceTintColor: Colors.transparent,
        shape: Border(bottom: BorderSide(color: surfaces.cardBorder)),
        title: const Text('Aya School Explorer'),
        actions: [
          TextButton.icon(
            onPressed:
                () => _exitGuest(
                  context,
                  AppRoutes.register,
                  arguments:
                      _selectedSchool?.schoolId ??
                      _selectedSchool?.guestSchoolId,
                ),
            icon: const Icon(Icons.person_add_alt_1_outlined, size: 18),
            label: const Text('Register'),
          ),
          TextButton.icon(
            onPressed: () => _exitGuest(context, AppRoutes.signIn),
            icon: const Icon(Icons.login, size: 18),
            label: const Text('Sign in'),
          ),
          const SizedBox(width: 8),
        ],
      ),
      body:
          _error != null
              ? AppErrorState(
                title: 'School Explorer unavailable',
                message: _error!,
                retryLabel: 'Retry',
                onRetry: _loadSchools,
              )
              : _loading
              ? const Padding(
                padding: EdgeInsets.all(24),
                child: AppSkeletonList(label: 'Loading public schools'),
              )
              : AppMasterDetailScaffold(
                hasSelection: _selectedSchool != null,
                onClearSelection: () {
                  setState(() => _selectedSchool = null);
                  AyaUrlSync.replaceUrl(
                    path: AppRoutes.explore,
                    queryParameters: const <String, String?>{'schoolId': null},
                  );
                },
                detailTitle: _selectedSchool?.title ?? 'School Profile',
                emptyDetailTitle: 'Select a school to explore',
                emptyDetailMessage:
                    'View campus highlights, published board results, and apply for admission or staff access.',
                master: Padding(
                  padding: const EdgeInsets.all(16),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.stretch,
                    children: [
                      AppSearchFilterBar(
                        controller: _searchCtrl,
                        hintText: 'Search schools',
                        onChanged: (val) => setState(() => _query = val),
                      ),
                      const SizedBox(height: 12),
                      Expanded(
                        child:
                            filtered.isEmpty
                                ? const AppEmptyState(
                                  title: 'No matching schools',
                                  message:
                                      'Try clearing the search filter to browse all campuses.',
                                  icon: Icons.apartment_outlined,
                                )
                                : DecoratedBox(
                                  decoration: BoxDecoration(
                                    color: surfaces.card,
                                    borderRadius: BorderRadius.circular(16),
                                    border: Border.all(
                                      color: surfaces.cardBorder,
                                    ),
                                    boxShadow: surfaces.cardShadows,
                                  ),
                                  child: ClipRRect(
                                    borderRadius: BorderRadius.circular(16),
                                    child: ListView.builder(
                                      itemCount: filtered.length,
                                      itemBuilder: (context, index) {
                                        final school = filtered[index];
                                        final selected =
                                            _selectedSchool?.guestSchoolId ==
                                            school.guestSchoolId;
                                        return AyaScannableRow(
                                          title: school.title,
                                          subtitle: school.description,
                                          selected: selected,
                                          minHeight: 60,
                                          showDivider:
                                              index < filtered.length - 1,
                                          leading: DecoratedBox(
                                            decoration: BoxDecoration(
                                              color: scheme.primaryContainer,
                                              borderRadius:
                                                  BorderRadius.circular(12),
                                            ),
                                            child: SizedBox.square(
                                              dimension:
                                                  AyaBreakpoints
                                                      .mobileLeadingWellSize,
                                              child: Icon(
                                                Icons.school_outlined,
                                                size: 20,
                                                color:
                                                    scheme.onPrimaryContainer,
                                              ),
                                            ),
                                          ),
                                          trailing: AppStatusBadge(
                                            label:
                                                school.abb.isEmpty
                                                    ? 'Campus'
                                                    : school.abb,
                                            tone: AppStatusTone.primary,
                                          ),
                                          hoverActions: [
                                            TextButton(
                                              onPressed:
                                                  () => _selectSchool(school),
                                              child: const Text('View profile'),
                                            ),
                                          ],
                                          onTap: () => _selectSchool(school),
                                        );
                                      },
                                    ),
                                  ),
                                ),
                      ),
                    ],
                  ),
                ),
                detail:
                    _selectedSchool == null
                        ? null
                        : Align(
                          alignment: Alignment.topLeft,
                          child: SingleChildScrollView(
                            padding: const EdgeInsets.all(24),
                            child: Column(
                              crossAxisAlignment: CrossAxisAlignment.start,
                              children: [
                                DecoratedBox(
                                  decoration: BoxDecoration(
                                    color: surfaces.card,
                                    borderRadius: BorderRadius.circular(16),
                                    border: Border.all(
                                      color: surfaces.cardBorder,
                                    ),
                                    boxShadow: surfaces.cardShadows,
                                  ),
                                  child: Padding(
                                    padding: const EdgeInsets.all(20),
                                    child: Column(
                                      crossAxisAlignment:
                                          CrossAxisAlignment.start,
                                      children: [
                                        Row(
                                          children: [
                                            Expanded(
                                              child: Text(
                                                _selectedSchool!.title,
                                                style:
                                                    theme
                                                        .textTheme
                                                        .headlineSmall,
                                              ),
                                            ),
                                            if (_selectedSchool!.abb.isNotEmpty)
                                              AppStatusBadge(
                                                label: _selectedSchool!.abb,
                                                tone: AppStatusTone.primary,
                                              ),
                                          ],
                                        ),
                                        const SizedBox(height: 8),
                                        Text(_selectedSchool!.description),
                                        const SizedBox(height: 16),
                                        Wrap(
                                          spacing: 12,
                                          runSpacing: 8,
                                          children: [
                                            AppButton(
                                              label:
                                                  'Apply to ${_selectedSchool!.title}',
                                              icon: Icons.how_to_reg_outlined,
                                              onPressed:
                                                  () => _exitGuest(
                                                    context,
                                                    AppRoutes.register,
                                                    arguments:
                                                        _selectedSchool!
                                                            .schoolId ??
                                                        _selectedSchool!
                                                            .guestSchoolId,
                                                  ),
                                            ),
                                            OutlinedButton.icon(
                                              icon: const Icon(
                                                Icons.open_in_new_rounded,
                                              ),
                                              label: const Text(
                                                'View School Page',
                                              ),
                                              onPressed:
                                                  () => unawaited(
                                                    Navigator.of(
                                                      context,
                                                    ).pushNamed(
                                                      AppRoutes.guestMicrosite,
                                                      arguments:
                                                          _selectedSchool!
                                                              .guestSchoolId,
                                                    ),
                                                  ),
                                            ),
                                          ],
                                        ),
                                      ],
                                    ),
                                  ),
                                ),
                                const SizedBox(height: 20),
                                const AppSectionHeader(
                                  title: 'Published Academic Results',
                                ),
                                const SizedBox(height: 8),
                                if (_loadingResults)
                                  const AppSkeletonList(
                                    label: 'Loading results',
                                    itemCount: 2,
                                  )
                                else if (_resultsError != null)
                                  AppErrorState(
                                    title: 'Results unavailable',
                                    message: _resultsError!,
                                    retryLabel: 'Retry',
                                    onRetry:
                                        () => _selectSchool(_selectedSchool!),
                                  )
                                else if (_results == null ||
                                    _results!.results.isEmpty)
                                  const AppEmptyState(
                                    title: 'No results published yet',
                                    message:
                                        'Aggregate board result summaries for this campus will appear here.',
                                    icon: Icons.workspace_premium_outlined,
                                  )
                                else
                                  DecoratedBox(
                                    decoration: BoxDecoration(
                                      color: surfaces.card,
                                      borderRadius: BorderRadius.circular(16),
                                      border: Border.all(
                                        color: surfaces.cardBorder,
                                      ),
                                      boxShadow: surfaces.cardShadows,
                                    ),
                                    child: ClipRRect(
                                      borderRadius: BorderRadius.circular(16),
                                      child: Column(
                                        children: [
                                          for (
                                            var i = 0;
                                            i < _results!.results.length;
                                            i++
                                          )
                                            AyaScannableRow(
                                              title: _results!.results[i].title,
                                              subtitle: _formatResultStats(
                                                _results!.results[i],
                                              ),
                                              showDivider:
                                                  i <
                                                  _results!.results.length - 1,
                                              leading: DecoratedBox(
                                                decoration: BoxDecoration(
                                                  color:
                                                      scheme.primaryContainer,
                                                  borderRadius:
                                                      BorderRadius.circular(12),
                                                ),
                                                child: SizedBox.square(
                                                  dimension:
                                                      AyaBreakpoints
                                                          .mobileLeadingWellSize,
                                                  child: Icon(
                                                    Icons
                                                        .workspace_premium_outlined,
                                                    size: 20,
                                                    color:
                                                        scheme
                                                            .onPrimaryContainer,
                                                  ),
                                                ),
                                              ),
                                            ),
                                        ],
                                      ),
                                    ),
                                  ),
                              ],
                            ),
                          ),
                        ),
              ),
    );
  }
}
