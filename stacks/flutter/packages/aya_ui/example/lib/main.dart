import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';

void main() => runApp(const ShowcaseApp());

class ShowcaseApp extends StatefulWidget {
  const ShowcaseApp({super.key});

  @override
  State<ShowcaseApp> createState() => _ShowcaseAppState();
}

class _ShowcaseAppState extends State<ShowcaseApp> {
  bool _dark = false;
  bool _busy = false;
  AyaRoleThemeId _role = AyaRoleThemeId.teacher;
  String _selectedCategory = 'All';
  String _activeBreadcrumbId = 'grade-5a';
  String? _selectedRecord;
  final _nameController = TextEditingController();
  final _searchController = TextEditingController();

  @override
  void dispose() {
    _nameController.dispose();
    _searchController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) => MaterialApp(
    title: 'Aya UI',
    theme: AppTheme.lightFor(role: _role),
    darkTheme: AppTheme.darkFor(role: _role),
    themeMode: _dark ? ThemeMode.dark : ThemeMode.light,
    home: Builder(
      builder:
          (homeContext) => AppPageScaffold(
            appBar: AppBar(
              title: Text('Aya UI · ${_role.displayName}'),
              actions: [
                IconButton(
                  tooltip: _dark ? 'Use light theme' : 'Use dark theme',
                  onPressed: () => setState(() => _dark = !_dark),
                  icon: Icon(
                    _dark
                        ? Icons.light_mode_outlined
                        : Icons.dark_mode_outlined,
                  ),
                ),
                const SizedBox(width: 8),
              ],
            ),
            title: 'Aya Material 3 Design System',
            subtitle:
                'Unified Chalk & Timber chrome, 6-group role ring identity, and DMS 2.0 primitives.',
            actions: [
              AppButton(
                label: 'Open adaptive sheet',
                icon: Icons.open_in_new,
                variant: AppButtonVariant.outlined,
                onPressed:
                    () => AppAdaptiveSheet.show<void>(
                      context: homeContext,
                      title: 'Workspace Context',
                      subtitle: 'Switch active school, role, or linked student',
                      actions: [
                        TextButton(
                          onPressed: () => Navigator.of(homeContext).pop(),
                          child: const Text('Done'),
                        ),
                      ],
                      builder:
                          (_) => const Column(
                            mainAxisSize: MainAxisSize.min,
                            crossAxisAlignment: CrossAxisAlignment.start,
                            children: [
                              Text(
                                'Displays as a modal bottom sheet below 720px '
                                'and a centered Material 3 dialog at 720px and above.',
                              ),
                            ],
                          ),
                    ),
              ),
            ],
            onRefresh: () async {},
            body: Column(
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                const AppSectionHeader(
                  title: 'Who\'s Who · 6-Group Role Ring Identity',
                  subtitle:
                      'Unified Chalk & Timber chrome across adult roles; avatar rings identify the person',
                ),
                const SizedBox(height: 12),
                const Wrap(
                  spacing: 12,
                  runSpacing: 12,
                  children: [
                    _RoleRingPreview(
                      name: 'Dr. Nair',
                      role: AyaRoleThemeId.principal,
                    ),
                    _RoleRingPreview(
                      name: 'Mrs. Aarti',
                      role: AyaRoleThemeId.teacher,
                    ),
                    _RoleRingPreview(
                      name: 'Sunita',
                      role: AyaRoleThemeId.staff,
                    ),
                    _RoleRingPreview(
                      name: 'Mr. Verma',
                      role: AyaRoleThemeId.guardian,
                    ),
                    _RoleRingPreview(
                      name: 'Rohan',
                      role: AyaRoleThemeId.student,
                    ),
                    _RoleRingPreview(
                      name: 'Aarav',
                      role: AyaRoleThemeId.exStudent,
                    ),
                  ],
                ),
                const SizedBox(height: 16),
                Wrap(
                  spacing: 8,
                  runSpacing: 8,
                  children: [
                    for (final role in AyaRoleThemeId.values)
                      ChoiceChip(
                        avatar: Icon(role.roleIcon, size: 16),
                        label: Text(role.chipLabel),
                        selected: _role == role,
                        onSelected: (_) => setState(() => _role = role),
                      ),
                  ],
                ),
                const SizedBox(height: 16),
                Wrap(
                  spacing: 8,
                  runSpacing: 8,
                  children: [
                    for (final dept in AyaStaffDepartment.values)
                      AppDepartmentPill(department: dept),
                  ],
                ),
                const SizedBox(height: 24),
                const AppSectionHeader(
                  title: 'Junior Kids Visual Tiles',
                  subtitle:
                      'Large rounded tactile tiles using Material 3 container roles',
                ),
                const SizedBox(height: 12),
                LayoutBuilder(
                  builder: (context, constraints) {
                    final columns = constraints.maxWidth >= 600 ? 3 : 2;
                    return GridView.count(
                      crossAxisCount: columns,
                      shrinkWrap: true,
                      physics: const NeverScrollableScrollPhysics(),
                      crossAxisSpacing: 12,
                      mainAxisSpacing: 12,
                      childAspectRatio: columns == 2 ? 1.25 : 1.45,
                      children: [
                        AppKidsTileCard(
                          title: 'Story Time',
                          subtitle: '3 new picture books',
                          badgeLabel: 'New',
                          icon: Icons.auto_stories_outlined,
                          tone: AppKidsTileTone.primary,
                          onTap: () {},
                        ),
                        AppKidsTileCard(
                          title: 'Fun Quizzes',
                          subtitle: 'Shapes & Numbers',
                          icon: Icons.extension_outlined,
                          tone: AppKidsTileTone.secondary,
                          onTap: () {},
                        ),
                        AppKidsTileCard(
                          title: 'Call Mom',
                          subtitle: '1-tap family call',
                          icon: Icons.call_outlined,
                          tone: AppKidsTileTone.tertiary,
                          onTap: () {},
                        ),
                      ],
                    );
                  },
                ),
                const SizedBox(height: 24),
                const AppSectionHeader(
                  title: 'DMS 2.0 Compliance & Master-Detail Explorer',
                  subtitle:
                      'Hierarchy breadcrumbs, expiry radar badges, and inline zoomable preview',
                ),
                const SizedBox(height: 12),
                const Wrap(
                  spacing: 8,
                  runSpacing: 8,
                  children: [
                    AppExpiryBadge(daysRemaining: -3),
                    AppExpiryBadge(daysRemaining: 5),
                    AppExpiryBadge(daysRemaining: 12),
                    AppExpiryBadge(daysRemaining: 24),
                    AppExpiryBadge(daysRemaining: 180),
                  ],
                ),
                const SizedBox(height: 12),
                const AppComplianceBanner(
                  title: 'Bus MH-12-AB-4021 Fitness Certificate',
                  message:
                      'RTO fitness renewal due within 5 days. Original RC stored in Safe B-14.',
                  daysRemaining: 5,
                  custodyLabel: 'Vault Safe B-14',
                ),
                const SizedBox(height: 16),
                SizedBox(
                  height: 360,
                  child: Card(
                    clipBehavior: Clip.antiAlias,
                    child: AppMasterDetailScaffold(
                      topBar: AppBreadcrumbBar(
                        nodes: const [
                          AppBreadcrumbNode(
                            id: 'root',
                            label: 'Root',
                            icon: Icons.folder_outlined,
                          ),
                          AppBreadcrumbNode(
                            id: 'admissions',
                            label: 'Admissions Office',
                          ),
                          AppBreadcrumbNode(id: '2026-27', label: '2026-27'),
                          AppBreadcrumbNode(id: 'grade-5a', label: 'Grade 5-A'),
                        ],
                        onNodeTap:
                            (node) =>
                                setState(() => _activeBreadcrumbId = node.id),
                      ),
                      detailTitle: _selectedRecord,
                      onClearSelection:
                          () => setState(() => _selectedRecord = null),
                      master: ListView(
                        padding: const EdgeInsets.all(12),
                        children: [
                          for (final item in [
                            'Birth Certificate ($_activeBreadcrumbId).png',
                            'Transfer Certificate #104.pdf',
                          ])
                            Padding(
                              padding: const EdgeInsets.only(bottom: 8),
                              child: AppFileTile(
                                title: item,
                                subtitle: 'Verified admission record',
                                badge: const AppExpiryBadge(daysRemaining: 120),
                                onTap:
                                    () =>
                                        setState(() => _selectedRecord = item),
                              ),
                            ),
                        ],
                      ),
                      detail:
                          _selectedRecord == null
                              ? null
                              : Padding(
                                padding: const EdgeInsets.all(12),
                                child: AppZoomableImagePreview(
                                  title: _selectedRecord,
                                  metadataLabel: 'Page 1 of 1 · Verified Scan',
                                  badge: const AppStatusBadge(
                                    label: 'Verified',
                                    tone: AppStatusTone.primary,
                                  ),
                                  child: const SizedBox(
                                    width: 240,
                                    height: 160,
                                    child: Center(
                                      child: Icon(
                                        Icons.document_scanner_outlined,
                                        size: 64,
                                      ),
                                    ),
                                  ),
                                ),
                              ),
                    ),
                  ),
                ),
                const SizedBox(height: 24),
                const AppSectionHeader(
                  title: 'Overview metrics',
                  subtitle: 'KPI cards with status tones and icon containers',
                ),
                const SizedBox(height: 12),
                LayoutBuilder(
                  builder: (context, constraints) {
                    final columns = constraints.maxWidth >= 600 ? 3 : 1;
                    return GridView.count(
                      crossAxisCount: columns,
                      shrinkWrap: true,
                      physics: const NeverScrollableScrollPhysics(),
                      crossAxisSpacing: 12,
                      mainAxisSpacing: 12,
                      childAspectRatio: columns == 1 ? 2.1 : 1.35,
                      children: const [
                        AppMetricCard(
                          label: 'Attendance today',
                          value: '96.4%',
                          icon: Icons.fact_check_outlined,
                          badge: AppStatusBadge(
                            label: 'On track',
                            tone: AppStatusTone.primary,
                          ),
                        ),
                        AppMetricCard(
                          label: 'Pending notices',
                          value: '4',
                          icon: Icons.campaign_outlined,
                          badge: AppStatusBadge(
                            label: 'Review',
                            tone: AppStatusTone.warning,
                          ),
                        ),
                        AppMetricCard(
                          label: 'Shared documents',
                          value: '128',
                          icon: Icons.folder_copy_outlined,
                          subtitle: '24 updated this week',
                        ),
                      ],
                    );
                  },
                ),
                const SizedBox(height: 24),
                AppSectionHeader(
                  title: 'Search & Documents',
                  subtitle:
                      'Material 3 SearchBar, filter chips, and file tiles',
                  trailing: TextButton(
                    onPressed: () {},
                    child: const Text('View all'),
                  ),
                ),
                const SizedBox(height: 12),
                AppSearchFilterBar(
                  controller: _searchController,
                  hintText: 'Search circulars, timetables, or records',
                  onChanged: (_) => setState(() {}),
                  filters: [
                    for (final category in ['All', 'Policies', 'Circulars'])
                      FilterChip(
                        label: Text(category),
                        selected: _selectedCategory == category,
                        onSelected:
                            (_) => setState(() => _selectedCategory = category),
                      ),
                  ],
                ),
                const SizedBox(height: 12),
                AppFileTile(
                  title: 'Term 2 Academic Calendar.pdf',
                  subtitle: 'Published for teachers, guardians, and students',
                  mimeType: 'application/pdf',
                  versionLabel: 'v2',
                  sizeLabel: '1.4 MB',
                  dateLabel: 'Dec 20, 2026',
                  badge: const AppStatusBadge(
                    label: 'School-wide',
                    tone: AppStatusTone.primary,
                  ),
                  actions: [
                    IconButton(
                      tooltip: 'Download file',
                      onPressed: () {},
                      icon: const Icon(Icons.download_outlined),
                    ),
                  ],
                  onTap: () {},
                ),
                const SizedBox(height: 24),
                const AppSectionHeader(title: 'Buttons & Form controls'),
                const SizedBox(height: 12),
                Wrap(
                  spacing: 12,
                  runSpacing: 12,
                  crossAxisAlignment: WrapCrossAlignment.center,
                  children: [
                    AppButton(
                      label: 'Continue',
                      icon: Icons.arrow_forward,
                      onPressed: () {},
                    ),
                    AppButton(
                      label: 'Secondary action',
                      variant: AppButtonVariant.outlined,
                      onPressed: () {},
                    ),
                    AppButton(
                      label: _busy ? 'Saving' : 'Show busy state',
                      isBusy: _busy,
                      onPressed: () {
                        setState(() => _busy = true);
                        Future<void>.delayed(const Duration(seconds: 2), () {
                          if (mounted) setState(() => _busy = false);
                        });
                      },
                    ),
                    const AppButton(label: 'Disabled', onPressed: null),
                  ],
                ),
                const SizedBox(height: 16),
                AppTextField(
                  label: 'Your name',
                  controller: _nameController,
                  hintText: 'e.g. Kabir Sharma',
                  textInputAction: TextInputAction.next,
                  validator:
                      (value) =>
                          value == null || value.trim().isEmpty
                              ? 'Enter your name to continue.'
                              : null,
                ),
                const SizedBox(height: 12),
                const AppTextField(
                  label: 'Email address',
                  keyboardType: TextInputType.emailAddress,
                  textInputAction: TextInputAction.done,
                  prefixIcon: Icon(Icons.mail_outline),
                  hintText: 'teacher@aya.example.test',
                ),
                const SizedBox(height: 24),
                const AppSectionHeader(title: 'Confirmation & Content states'),
                const SizedBox(height: 12),
                Align(
                  alignment: Alignment.centerLeft,
                  child: AppButton(
                    label: 'Show destructive confirmation',
                    onPressed:
                        () => showDialog<void>(
                          context: homeContext,
                          builder:
                              (dialogContext) => AppConfirmationDialog(
                                title: 'Delete this document?',
                                message:
                                    'This example document will be archived.',
                                cancelLabel: 'Keep file',
                                confirmLabel: 'Delete',
                                isDestructive: true,
                                onCancel:
                                    () => Navigator.of(dialogContext).pop(),
                                onConfirm:
                                    () => Navigator.of(dialogContext).pop(),
                              ),
                        ),
                  ),
                ),
                const SizedBox(height: 16),
                LayoutBuilder(
                  builder: (context, constraints) {
                    final columns = constraints.maxWidth > 560 ? 2 : 1;
                    return GridView.count(
                      crossAxisCount: columns,
                      shrinkWrap: true,
                      physics: const NeverScrollableScrollPhysics(),
                      childAspectRatio: columns == 2 ? 1.35 : 1.55,
                      crossAxisSpacing: 12,
                      mainAxisSpacing: 12,
                      children: const [
                        _StatePanel(child: AppLoadingIndicator()),
                        _StatePanel(
                          child: AppEmptyState(
                            title: 'Nothing here yet',
                            message:
                                'New items will show up here when they are ready.',
                          ),
                        ),
                        _StatePanel(
                          child: AppErrorState(
                            title: 'Could not load items',
                            message: 'Check your connection, then try again.',
                            onRetry: _noop,
                          ),
                        ),
                      ],
                    );
                  },
                ),
              ],
            ),
          ),
    ),
  );

  static void _noop() {}
}

class _StatePanel extends StatelessWidget {
  const _StatePanel({required this.child});

  final Widget child;

  @override
  Widget build(BuildContext context) =>
      Card(child: Padding(padding: const EdgeInsets.all(8), child: child));
}

class _RoleRingPreview extends StatelessWidget {
  const _RoleRingPreview({required this.name, required this.role});

  final String name;
  final AyaRoleThemeId role;

  @override
  Widget build(BuildContext context) => Row(
    mainAxisSize: MainAxisSize.min,
    children: [
      AppRoleAvatar(name: name, role: role, radius: 18),
      const SizedBox(width: 8),
      Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        mainAxisSize: MainAxisSize.min,
        children: [
          Text(name, style: Theme.of(context).textTheme.labelMedium),
          const SizedBox(height: 2),
          AppRoleChip(role: role),
        ],
      ),
    ],
  );
}
