import 'dart:async';

import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';

import '../../core/masters/masters_api.dart';
import '../../core/masters/masters_models.dart';

/// Material 3 School Masters admin sheet (Academic Years, Fee Heads, Dropdown Lists).
class SchoolMastersSheet extends StatefulWidget {
  const SchoolMastersSheet({required this.mastersApi, super.key});

  final MastersApi mastersApi;

  static Future<void> show(BuildContext context, MastersApi mastersApi) {
    return AppAdaptiveSheet.show<void>(
      context: context,
      title: 'School Masters',
      subtitle:
          'Configure academic years, fee heads, and customizable dropdown lists',
      maxDialogWidth: 760,
      builder: (_) => SchoolMastersSheet(mastersApi: mastersApi),
    );
  }

  @override
  State<SchoolMastersSheet> createState() => _SchoolMastersSheetState();
}

class _SchoolMastersSheetState extends State<SchoolMastersSheet>
    with SingleTickerProviderStateMixin {
  late final TabController _tabController = TabController(
    length: 3,
    vsync: this,
  );
  List<AcademicYearItem> _years = const <AcademicYearItem>[];
  List<FeeHeadItem> _feeHeads = const <FeeHeadItem>[];
  Map<String, List<MasterValueItem>> _masters =
      const <String, List<MasterValueItem>>{};
  String _selectedCategory = 'leave_type';
  bool _loading = true;
  String? _error;

  @override
  void initState() {
    super.initState();
    unawaited(_loadAll());
  }

  @override
  void dispose() {
    _tabController.dispose();
    super.dispose();
  }

  Future<void> _loadAll() async {
    setState(() {
      _loading = true;
      _error = null;
    });
    try {
      final results = await Future.wait<Object>(<Future<Object>>[
        widget.mastersApi.listAcademicYears(),
        widget.mastersApi.listFeeHeads(includeInactive: true),
        widget.mastersApi.listMasters(includeInactive: true),
      ]);
      if (!mounted) return;
      final map = results[2] as Map<String, List<MasterValueItem>>;
      setState(() {
        _years = results[0] as List<AcademicYearItem>;
        _feeHeads = results[1] as List<FeeHeadItem>;
        _masters = map;
        if (map.isNotEmpty && !map.containsKey(_selectedCategory)) {
          _selectedCategory = map.keys.first;
        }
        _loading = false;
      });
    } catch (_) {
      if (!mounted) return;
      setState(() {
        _loading = false;
        _error = 'Could not load school masters. Please retry.';
      });
    }
  }

  Future<void> _activateYear(int id) async {
    await widget.mastersApi.activateAcademicYear(id);
    await _loadAll();
  }

  Future<void> _toggleFeeHead(FeeHeadItem head) async {
    await widget.mastersApi.updateFeeHead(
      id: head.feeHeadId,
      isActive: !head.isActive,
    );
    await _loadAll();
  }

  Future<void> _addCustomDropdownValue() async {
    final codeCtrl = TextEditingController();
    final labelCtrl = TextEditingController();
    final confirmed = await showDialog<bool>(
      context: context,
      builder:
          (ctx) => AlertDialog(
            title: Text('Add to $_selectedCategory'),
            content: Column(
              mainAxisSize: MainAxisSize.min,
              children: [
                TextField(
                  controller: codeCtrl,
                  decoration: const InputDecoration(
                    labelText: 'Code (e.g. bereavement)',
                  ),
                ),
                const SizedBox(height: 12),
                TextField(
                  controller: labelCtrl,
                  decoration: const InputDecoration(labelText: 'Display Label'),
                ),
              ],
            ),
            actions: [
              TextButton(
                onPressed: () => Navigator.of(ctx).pop(false),
                child: const Text('Cancel'),
              ),
              FilledButton(
                onPressed: () => Navigator.of(ctx).pop(true),
                child: const Text('Save'),
              ),
            ],
          ),
    );
    if (confirmed == true &&
        codeCtrl.text.trim().isNotEmpty &&
        labelCtrl.text.trim().isNotEmpty) {
      await widget.mastersApi.upsertMasterValue(
        category: _selectedCategory,
        code: codeCtrl.text.trim().toLowerCase(),
        label: labelCtrl.text.trim(),
      );
      await _loadAll();
    }
  }

  Future<void> _revertOrDeactivate(MasterValueItem item) async {
    await widget.mastersApi.deleteMasterValue(
      category: item.category,
      id: item.id,
    );
    await _loadAll();
  }

  @override
  Widget build(BuildContext context) {
    if (_loading) {
      return const Padding(
        padding: EdgeInsets.all(24),
        child: AppSkeletonList(label: 'Loading school masters'),
      );
    }
    if (_error != null) {
      return AppErrorState(
        title: 'Masters unavailable',
        message: _error!,
        onRetry: _loadAll,
      );
    }

    final categories = _masters.keys.toList()..sort();
    final items = _masters[_selectedCategory] ?? const <MasterValueItem>[];

    return SizedBox(
      height: 440,
      child: Column(
        children: [
          TabBar(
            controller: _tabController,
            tabs: const [
              Tab(text: 'Academic Years'),
              Tab(text: 'Fee Heads'),
              Tab(text: 'Dropdown Lists'),
            ],
          ),
          const SizedBox(height: 12),
          Expanded(
            child: TabBarView(
              controller: _tabController,
              children: [
                // Tab 1: Academic Years
                ListView.separated(
                  itemCount: _years.length,
                  separatorBuilder: (_, __) => const Divider(height: 1),
                  itemBuilder: (context, index) {
                    final year = _years[index];
                    return ListTile(
                      title: Text(year.label),
                      subtitle: Text('${year.startDate} to ${year.endDate}'),
                      trailing:
                          year.isCurrent
                              ? const AppStatusBadge(
                                label: 'Current',
                                tone: AppStatusTone.primary,
                              )
                              : OutlinedButton(
                                onPressed:
                                    () => unawaited(
                                      _activateYear(year.academicYearId),
                                    ),
                                child: const Text('Activate'),
                              ),
                    );
                  },
                ),
                // Tab 2: Fee Heads
                ListView.separated(
                  itemCount: _feeHeads.length,
                  separatorBuilder: (_, __) => const Divider(height: 1),
                  itemBuilder: (context, index) {
                    final head = _feeHeads[index];
                    return SwitchListTile(
                      title: Text(head.name),
                      subtitle: Text(
                        '₹${head.defaultAmount.toStringAsFixed(2)} • ${head.frequency}',
                      ),
                      value: head.isActive,
                      onChanged: (_) => unawaited(_toggleFeeHead(head)),
                    );
                  },
                ),
                // Tab 3: Dropdown Lists
                Column(
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    Row(
                      children: [
                        Expanded(
                          child: DropdownButtonFormField<String>(
                            initialValue:
                                categories.contains(_selectedCategory)
                                    ? _selectedCategory
                                    : null,
                            decoration: const InputDecoration(
                              labelText: 'Category',
                              isDense: true,
                            ),
                            items: [
                              for (final cat in categories)
                                DropdownMenuItem(value: cat, child: Text(cat)),
                            ],
                            onChanged: (val) {
                              if (val != null) {
                                setState(() => _selectedCategory = val);
                              }
                            },
                          ),
                        ),
                        const SizedBox(width: 12),
                        FilledButton.icon(
                          onPressed: () => unawaited(_addCustomDropdownValue()),
                          icon: const Icon(Icons.add),
                          label: const Text('Add'),
                        ),
                      ],
                    ),
                    const SizedBox(height: 12),
                    Expanded(
                      child: ListView.separated(
                        itemCount: items.length,
                        separatorBuilder: (_, __) => const Divider(height: 1),
                        itemBuilder: (context, index) {
                          final item = items[index];
                          return ListTile(
                            title: Text(item.label),
                            subtitle: Text(
                              '${item.code} • ${item.isSchoolOverride ? "School Override" : (item.isGlobal ? "Global Default" : "Custom")}',
                            ),
                            trailing:
                                item.isGlobal
                                    ? const AppStatusBadge(
                                      label: 'Default',
                                      tone: AppStatusTone.neutral,
                                    )
                                    : TextButton(
                                      onPressed:
                                          () => unawaited(
                                            _revertOrDeactivate(item),
                                          ),
                                      child: Text(
                                        item.isSchoolOverride
                                            ? 'Reset'
                                            : 'Deactivate',
                                      ),
                                    ),
                          );
                        },
                      ),
                    ),
                  ],
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }
}
