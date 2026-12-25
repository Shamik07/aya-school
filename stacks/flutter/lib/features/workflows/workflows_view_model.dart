import 'package:aya_ui/aya_ui.dart';
import 'package:stacked/stacked.dart';

import '../../core/auth/auth_api.dart';
import '../../core/auth/session.dart';
import '../../core/diagnostics/diagnostics.dart';
import '../../core/workflows_hiring/workflows_hiring_api.dart';
import '../../core/workflows_hiring/workflows_hiring_models.dart';

enum WorkflowHubTab {
  assignments('Task Assignments'),
  plans('Project Plans'),
  workload('Staff Workload');

  const WorkflowHubTab(this.label);

  final String label;
}

enum WorkflowFilterChipId {
  all('All'),
  open('Open'),
  closed('Closed'),
  urgent('Urgent'),
  high('High');

  const WorkflowFilterChipId(this.label);

  final String label;
}

class WorkflowsViewModel extends BaseViewModel {
  WorkflowsViewModel(this._authApi, this._workflowsApi, this._diagnostics);

  final AuthApi _authApi;
  final WorkflowsHiringApi _workflowsApi;
  final Diagnostics _diagnostics;

  WorkflowHubTab _activeTab = WorkflowHubTab.assignments;
  WorkflowFilterChipId _assignmentFilter = WorkflowFilterChipId.all;
  WorkflowFilterChipId _planFilter = WorkflowFilterChipId.all;
  String _searchQuery = '';
  bool _unassignedOnly = false;
  AyaStaffDepartment? _departmentFilter;

  List<WorkflowAssignment> _assignments = const <WorkflowAssignment>[];
  List<WorkflowPlan> _plans = const <WorkflowPlan>[];
  StaffWorkloadBundle? _workload;

  int? _selectedTaskId;
  int? _selectedPlanId;
  int? _selectedStaffPrimeId;
  bool _submitting = false;
  String? _errorMessage;

  WorkflowHubTab get activeTab => _activeTab;
  WorkflowFilterChipId get assignmentFilter => _assignmentFilter;
  WorkflowFilterChipId get planFilter => _planFilter;
  String get searchQuery => _searchQuery;
  bool get unassignedOnly => _unassignedOnly;
  AyaStaffDepartment? get departmentFilter => _departmentFilter;
  bool get submitting => _submitting;
  String? get errorMessage => _errorMessage;

  List<WorkflowAssignment> get allAssignments => _assignments;
  List<WorkflowPlan> get allPlans => _plans;
  StaffWorkloadBundle? get workload => _workload;
  List<StaffWorkloadEntry> get rosterStaff =>
      _workload?.staff ?? const <StaffWorkloadEntry>[];

  ActiveContext? get activeContext => _authApi.currentSession?.activeContext;

  bool get canWriteWorkflows {
    final role = activeContext?.role;
    if (role == null) return false;
    return role == AyaRole.teacher ||
        role == AyaRole.staff ||
        role == AyaRole.principal ||
        role == AyaRole.schoolAdmin ||
        role == AyaRole.mainAdmin;
  }

  bool canModifyAssignment(WorkflowAssignment item) {
    final ctx = activeContext;
    if (ctx == null || !canWriteWorkflows) return false;
    if (ctx.role == AyaRole.schoolAdmin || ctx.role == AyaRole.mainAdmin) {
      return true;
    }
    return ctx.primeId != null &&
        item.assignees.any((p) => p.isCreator && p.primeId == ctx.primeId);
  }

  bool canModifyPlan(WorkflowPlan item) {
    final ctx = activeContext;
    if (ctx == null || !canWriteWorkflows) return false;
    if (ctx.role == AyaRole.schoolAdmin || ctx.role == AyaRole.mainAdmin) {
      return true;
    }
    return ctx.primeId != null &&
        item.assignees.any((p) => p.isCreator && p.primeId == ctx.primeId);
  }

  List<WorkflowAssignment> get filteredAssignments {
    final q = _searchQuery.trim().toLowerCase();
    return _assignments.where((item) {
      final matchesFilter = switch (_assignmentFilter) {
        WorkflowFilterChipId.all => true,
        WorkflowFilterChipId.open => !item.isClosed,
        WorkflowFilterChipId.closed => item.isClosed,
        WorkflowFilterChipId.urgent =>
          item.priority == WorkflowPriority.urgent && !item.isClosed,
        WorkflowFilterChipId.high =>
          item.priority == WorkflowPriority.high && !item.isClosed,
      };
      if (!matchesFilter) return false;
      if (q.isEmpty) return true;
      final hay =
          [
            item.title,
            item.description,
            ...item.assigneeLabels,
          ].join(' ').toLowerCase();
      return hay.contains(q);
    }).toList();
  }

  List<WorkflowPlan> get filteredPlans {
    final q = _searchQuery.trim().toLowerCase();
    return _plans.where((item) {
      final matchesFilter = switch (_planFilter) {
        WorkflowFilterChipId.all => true,
        WorkflowFilterChipId.open => !item.isClosed,
        WorkflowFilterChipId.closed => item.isClosed,
        WorkflowFilterChipId.urgent =>
          item.priority == WorkflowPriority.urgent && !item.isClosed,
        WorkflowFilterChipId.high =>
          item.priority == WorkflowPriority.high && !item.isClosed,
      };
      if (!matchesFilter) return false;
      if (q.isEmpty) return true;
      final hay =
          [
            item.title,
            item.description,
            ...item.assigneeLabels,
          ].join(' ').toLowerCase();
      return hay.contains(q);
    }).toList();
  }

  List<StaffWorkloadEntry> get filteredStaffWorkload {
    final q = _searchQuery.trim().toLowerCase();
    final source = _workload?.staff ?? const <StaffWorkloadEntry>[];
    return source.where((entry) {
      if (_unassignedOnly && !entry.isUnassigned) return false;
      if (_departmentFilter != null &&
          entry.staffDepartment != _departmentFilter) {
        return false;
      }
      if (q.isEmpty) return true;
      final hay =
          [
            entry.name,
            entry.jobTitle,
            entry.subRoleDisplayLabel,
            entry.employeeRegId,
          ].join(' ').toLowerCase();
      return hay.contains(q);
    }).toList();
  }

  WorkflowAssignment? get selectedAssignment {
    if (_selectedTaskId == null) return null;
    return _assignments.where((a) => a.taskId == _selectedTaskId).firstOrNull;
  }

  WorkflowPlan? get selectedPlan {
    if (_selectedPlanId == null) return null;
    return _plans.where((p) => p.planId == _selectedPlanId).firstOrNull;
  }

  StaffWorkloadEntry? get selectedStaff {
    if (_selectedStaffPrimeId == null) return null;
    return (_workload?.staff ?? const <StaffWorkloadEntry>[])
        .where((s) => s.primeId == _selectedStaffPrimeId)
        .firstOrNull;
  }

  int get openAssignmentsCount => _assignments.where((a) => !a.isClosed).length;

  int get activePlansCount => _plans.where((p) => !p.isClosed).length;

  int get unassignedStaffCount => _workload?.summary.unassignedCount ?? 0;

  void setActiveTab(WorkflowHubTab tab) {
    if (_activeTab == tab) return;
    _activeTab = tab;
    notifyListeners();
  }

  void setAssignmentFilter(WorkflowFilterChipId filter) {
    _assignmentFilter = filter;
    notifyListeners();
  }

  void setPlanFilter(WorkflowFilterChipId filter) {
    _planFilter = filter;
    notifyListeners();
  }

  void setSearchQuery(String query) {
    _searchQuery = query;
    notifyListeners();
  }

  void setUnassignedOnly(bool value) {
    _unassignedOnly = value;
    notifyListeners();
  }

  void setDepartmentFilter(AyaStaffDepartment? department) {
    _departmentFilter = department;
    notifyListeners();
  }

  void selectAssignment(int? taskId) {
    _selectedTaskId = taskId;
    notifyListeners();
  }

  void selectPlan(int? planId) {
    _selectedPlanId = planId;
    notifyListeners();
  }

  void selectStaff(int? primeId) {
    _selectedStaffPrimeId = primeId;
    notifyListeners();
  }

  Future<void> load({bool autoSelectOnWide = true}) async {
    setBusy(true);
    _errorMessage = null;
    try {
      final results = await Future.wait<Object>([
        _workflowsApi.listWorkflowAssignments(),
        _workflowsApi.listWorkflowPlans(),
        _workflowsApi.getStaffWorkload(),
      ]);
      final assignBundle = results[0] as WorkflowAssignmentsBundle;
      final planBundle = results[1] as WorkflowPlansBundle;
      final workloadBundle = results[2] as StaffWorkloadBundle;

      _assignments = assignBundle.assignments;
      _plans = planBundle.plans;
      _workload = workloadBundle;

      if (autoSelectOnWide) {
        if (_selectedTaskId == null ||
            !_assignments.any((a) => a.taskId == _selectedTaskId)) {
          _selectedTaskId = _assignments.firstOrNull?.taskId;
        }
        if (_selectedPlanId == null ||
            !_plans.any((p) => p.planId == _selectedPlanId)) {
          _selectedPlanId = _plans.firstOrNull?.planId;
        }
        if (_selectedStaffPrimeId == null ||
            !workloadBundle.staff.any(
              (s) => s.primeId == _selectedStaffPrimeId,
            )) {
          _selectedStaffPrimeId = workloadBundle.staff.firstOrNull?.primeId;
        }
      }
      _diagnostics.record(DiagnosticEvent.opsReadSucceeded);
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsReadFailed,
        error,
        stackTrace,
      );
      _errorMessage = 'Could not load staff workflows. Pull to retry.';
    } finally {
      setBusy(false);
    }
  }

  Future<WorkflowAssignment?> createAssignment({
    required String title,
    required String description,
    required WorkflowPriority priority,
    String? dueDate,
    required List<int> assigneePrimeIds,
    required List<WorkflowStepDraft> steps,
  }) async {
    _submitting = true;
    notifyListeners();
    try {
      final created = await _workflowsApi.createWorkflowAssignment(
        title: title,
        description: description,
        priority: priority,
        dueDate: dueDate,
        assigneePrimeIds: assigneePrimeIds,
        steps: steps,
      );
      _assignments = [created, ..._assignments];
      _selectedTaskId = created.taskId;
      _workload = await _workflowsApi.getStaffWorkload();
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      return created;
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
      return null;
    } finally {
      _submitting = false;
      notifyListeners();
    }
  }

  Future<bool> toggleAssignmentClosed(WorkflowAssignment item) async {
    _submitting = true;
    notifyListeners();
    try {
      final updated = await _workflowsApi.updateWorkflowAssignment(
        item.taskId,
        isClosed: !item.isClosed,
      );
      _replaceAssignment(updated);
      _workload = await _workflowsApi.getStaffWorkload();
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      return true;
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
      return false;
    } finally {
      _submitting = false;
      notifyListeners();
    }
  }

  Future<bool> deleteAssignment(int taskId) async {
    _submitting = true;
    notifyListeners();
    try {
      await _workflowsApi.deleteWorkflowAssignment(taskId);
      _assignments = _assignments.where((a) => a.taskId != taskId).toList();
      if (_selectedTaskId == taskId) {
        _selectedTaskId = _assignments.firstOrNull?.taskId;
      }
      _workload = await _workflowsApi.getStaffWorkload();
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      return true;
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
      return false;
    } finally {
      _submitting = false;
      notifyListeners();
    }
  }

  Future<bool> addStepToAssignment(int taskId, String stepTitle) async {
    if (stepTitle.trim().isEmpty) return false;
    _submitting = true;
    notifyListeners();
    try {
      final updated = await _workflowsApi.addAssignmentStep(
        taskId,
        stepTitle: stepTitle,
      );
      _replaceAssignment(updated);
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      return true;
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
      return false;
    } finally {
      _submitting = false;
      notifyListeners();
    }
  }

  Future<bool> toggleAssignmentStep(
    int taskId,
    int stepId,
    bool isCompleted,
  ) async {
    try {
      final updated = await _workflowsApi.toggleAssignmentStep(
        taskId,
        stepId,
        isCompleted: isCompleted,
      );
      _replaceAssignment(updated);
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      notifyListeners();
      return true;
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
      return false;
    }
  }

  Future<WorkflowPlan?> createPlan({
    required String title,
    required String description,
    required WorkflowPriority priority,
    String? dueDate,
    required List<int> assigneePrimeIds,
    required List<WorkflowStepDraft> steps,
  }) async {
    _submitting = true;
    notifyListeners();
    try {
      final created = await _workflowsApi.createWorkflowPlan(
        title: title,
        description: description,
        priority: priority,
        dueDate: dueDate,
        assigneePrimeIds: assigneePrimeIds,
        steps: steps,
      );
      _plans = [created, ..._plans];
      _selectedPlanId = created.planId;
      _workload = await _workflowsApi.getStaffWorkload();
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      return created;
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
      return null;
    } finally {
      _submitting = false;
      notifyListeners();
    }
  }

  Future<bool> togglePlanClosed(WorkflowPlan plan) async {
    _submitting = true;
    notifyListeners();
    try {
      final updated = await _workflowsApi.updateWorkflowPlan(
        plan.planId,
        isClosed: !plan.isClosed,
      );
      _replacePlan(updated);
      _workload = await _workflowsApi.getStaffWorkload();
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      return true;
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
      return false;
    } finally {
      _submitting = false;
      notifyListeners();
    }
  }

  Future<bool> deletePlan(int planId) async {
    _submitting = true;
    notifyListeners();
    try {
      await _workflowsApi.deleteWorkflowPlan(planId);
      _plans = _plans.where((p) => p.planId != planId).toList();
      if (_selectedPlanId == planId) {
        _selectedPlanId = _plans.firstOrNull?.planId;
      }
      _workload = await _workflowsApi.getStaffWorkload();
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      return true;
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
      return false;
    } finally {
      _submitting = false;
      notifyListeners();
    }
  }

  Future<bool> addStepToPlan(int planId, String stepTitle) async {
    if (stepTitle.trim().isEmpty) return false;
    _submitting = true;
    notifyListeners();
    try {
      final updated = await _workflowsApi.addPlanStep(
        planId,
        stepTitle: stepTitle,
      );
      _replacePlan(updated);
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      return true;
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
      return false;
    } finally {
      _submitting = false;
      notifyListeners();
    }
  }

  Future<bool> togglePlanStep(int planId, int stepId, bool isCompleted) async {
    try {
      final updated = await _workflowsApi.togglePlanStep(
        planId,
        stepId,
        isCompleted: isCompleted,
      );
      _replacePlan(updated);
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      notifyListeners();
      return true;
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
      return false;
    }
  }

  void _replaceAssignment(WorkflowAssignment updated) {
    _assignments = [
      for (final item in _assignments)
        if (item.taskId == updated.taskId) updated else item,
    ];
  }

  void _replacePlan(WorkflowPlan updated) {
    _plans = [
      for (final item in _plans)
        if (item.planId == updated.planId) updated else item,
    ];
  }
}
