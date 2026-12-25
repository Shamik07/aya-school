import 'package:stacked/stacked.dart';

import '../../core/auth/auth_api.dart';
import '../../core/auth/session.dart';
import '../../core/diagnostics/diagnostics.dart';
import '../../core/exams_eval/exam_eval_api.dart';
import '../../core/exams_eval/exam_eval_models.dart';
import '../../core/ops/ops_api.dart';

/// Top-level mode in the 360-Degree Evaluations Hub (`S2.10`).
enum EvaluationsWorkspaceSection {
  students('Students'),
  teachers('Teachers'),
  staff('Back-Office & Campus Staff'),
  hierarchy('Supervisor & Reporting Tree');

  const EvaluationsWorkspaceSection(this.label);

  final String label;

  EvaluationTargetType? get targetType => switch (this) {
    EvaluationsWorkspaceSection.students => EvaluationTargetType.student,
    EvaluationsWorkspaceSection.teachers => EvaluationTargetType.teacher,
    EvaluationsWorkspaceSection.staff => EvaluationTargetType.staff,
    EvaluationsWorkspaceSection.hierarchy => null,
  };
}

class EvaluationsViewModel extends BaseViewModel {
  EvaluationsViewModel(
    this._authApi,
    this._opsApi,
    this._examEvalApi,
    this._diagnostics,
  );

  final AuthApi _authApi;
  final OpsApi? _opsApi;
  final ExamEvalApi _examEvalApi;
  final Diagnostics _diagnostics;

  EvaluationsWorkspaceSection activeSection =
      EvaluationsWorkspaceSection.students;
  String? selectedMonth;

  EvaluationsBundle? evaluationsBundle;
  EvaluationRecord? selectedEvaluation;
  bool detailOpen = false;

  EvaluationHierarchyBundle? hierarchyBundle;
  ReportingHierarchyNode? selectedHierarchyNode;
  bool hierarchyDetailOpen = false;

  List<({EvaluationTargetType type, int id, String name, String subtitle})>
  directoryTargets = const [];

  bool hasLoaded = false;
  bool isSaving = false;
  String? errorMessage;
  int _loadCounter = 0;

  ActiveContext? get activeContext => _authApi.currentSession?.activeContext;

  bool get isStudentOrGuardian =>
      activeContext?.role.isStudentOrGuardian ?? false;

  bool get canSubmitEvaluation {
    final role = activeContext?.role;
    if (role == null) return false;
    return role == AyaRole.teacher ||
        role == AyaRole.staff ||
        role == AyaRole.principal ||
        role == AyaRole.schoolAdmin ||
        role == AyaRole.mainAdmin;
  }

  List<EvaluationsWorkspaceSection> get visibleSections =>
      isStudentOrGuardian
          ? const <EvaluationsWorkspaceSection>[
            EvaluationsWorkspaceSection.students,
          ]
          : EvaluationsWorkspaceSection.values;

  List<EvaluationRecord> get evaluations =>
      evaluationsBundle?.evaluations ?? const <EvaluationRecord>[];

  List<EvaluationRecord> historyForSelectedTarget() {
    final sel = selectedEvaluation;
    if (sel == null) return const <EvaluationRecord>[];
    return evaluations
        .where(
          (e) => e.targetType == sel.targetType && e.targetId == sel.targetId,
        )
        .toList();
  }

  List<({int id, String name, String subtitle})> candidatesForType(
    EvaluationTargetType type,
  ) {
    final fromDir =
        directoryTargets
            .where((t) => t.type == type)
            .map((t) => (id: t.id, name: t.name, subtitle: t.subtitle))
            .toList();
    if (fromDir.isNotEmpty) return fromDir;

    return switch (type) {
      EvaluationTargetType.student => const [
        (id: 1001, name: 'Asha Patel', subtitle: 'Grade 5-A • Roll #1'),
        (id: 1002, name: 'Rohan Patel', subtitle: 'Grade 5-A • Roll #2'),
      ],
      EvaluationTargetType.teacher => const [
        (
          id: 3001,
          name: 'Kabir Sharma',
          subtitle: 'Senior Mathematics Lead (5-A)',
        ),
        (id: 3002, name: 'Ananya Verma', subtitle: 'Subject Teacher (Science)'),
      ],
      EvaluationTargetType.staff => const [
        (
          id: 4001,
          name: 'Priya Kulkarni',
          subtitle: 'Head Registrar & Admissions',
        ),
        (
          id: 4002,
          name: 'Vikram Joshi',
          subtitle: 'Transport & Safety Coordinator',
        ),
      ],
    };
  }

  Future<void> load() async {
    final schoolId = activeContext?.schoolId;
    if (schoolId == null || schoolId <= 0) return;
    final requestId = ++_loadCounter;
    errorMessage = null;
    setBusy(true);

    try {
      if (directoryTargets.isEmpty && _opsApi != null && !isStudentOrGuardian) {
        try {
          final users = await _opsApi.getSchoolUsers(schoolId);
          final mapped =
              <
                ({
                  EvaluationTargetType type,
                  int id,
                  String name,
                  String subtitle,
                })
              >[];
          for (final u in users) {
            if (u.isStudentProfile && (u.studentId ?? u.accountId) > 0) {
              mapped.add((
                type: EvaluationTargetType.student,
                id: u.studentId ?? u.accountId,
                name: u.fullName,
                subtitle: 'Roll #${u.rollNumber ?? '-'}',
              ));
            } else if (u.role == 'teacher' && u.accountId > 0) {
              mapped.add((
                type: EvaluationTargetType.teacher,
                id: u.accountId,
                name: u.fullName,
                subtitle: u.jobTitle ?? 'Faculty',
              ));
            } else if (u.role == 'staff' && u.accountId > 0) {
              mapped.add((
                type: EvaluationTargetType.staff,
                id: u.accountId,
                name: u.fullName,
                subtitle: u.jobTitle ?? 'Campus Staff',
              ));
            }
          }
          if (mapped.isNotEmpty) {
            directoryTargets = mapped;
          }
        } catch (_) {}
      }

      if (activeSection == EvaluationsWorkspaceSection.hierarchy) {
        final loadedTree = await _examEvalApi.getEvaluationHierarchy();
        if (requestId != _loadCounter) return;
        hierarchyBundle = loadedTree;
        selectedHierarchyNode ??= loadedTree.reportingTree.firstOrNull;
      } else {
        final loaded = await _examEvalApi.listEvaluations(
          targetType: activeSection.targetType,
          evaluationMonth: selectedMonth,
        );
        if (requestId != _loadCounter) return;
        evaluationsBundle = loaded;
        _reconcileSelectedEvaluation();
      }

      hasLoaded = true;
      _diagnostics.record(DiagnosticEvent.opsReadSucceeded);
    } catch (error, stackTrace) {
      if (requestId != _loadCounter) return;
      errorMessage = 'Could not load 360-degree evaluations.';
      _diagnostics.recordError(
        DiagnosticEvent.opsReadFailed,
        error,
        stackTrace,
      );
    } finally {
      if (requestId == _loadCounter) {
        setBusy(false);
      }
    }
  }

  void _reconcileSelectedEvaluation() {
    final list = evaluations;
    if (list.isEmpty) {
      selectedEvaluation = null;
      return;
    }
    final prevId = selectedEvaluation?.evaluationId;
    selectedEvaluation =
        list.where((e) => e.evaluationId == prevId).firstOrNull ?? list.first;
  }

  Future<void> setSection(EvaluationsWorkspaceSection next) async {
    if (activeSection == next) return;
    activeSection = next;
    detailOpen = false;
    hierarchyDetailOpen = false;
    notifyListeners();
    await load();
  }

  Future<void> setMonthFilter(String? month) async {
    final normalized =
        (month == null || month.trim().isEmpty) ? null : month.trim();
    if (selectedMonth == normalized) return;
    selectedMonth = normalized;
    detailOpen = false;
    notifyListeners();
    await load();
  }

  void selectEvaluation(EvaluationRecord record, {bool openDetail = true}) {
    selectedEvaluation = record;
    detailOpen = openDetail;
    notifyListeners();
  }

  void closeEvaluationDetail() {
    detailOpen = false;
    notifyListeners();
  }

  void selectHierarchyNode(
    ReportingHierarchyNode node, {
    bool openDetail = true,
  }) {
    selectedHierarchyNode = node;
    hierarchyDetailOpen = openDetail;
    notifyListeners();
  }

  void closeHierarchyDetail() {
    hierarchyDetailOpen = false;
    notifyListeners();
  }

  Future<EvaluationRecord?> submitEvaluation({
    required EvaluationTargetType targetType,
    required int targetId,
    int? subjectId,
    required String evaluationMonth,
    required EvaluationDimensions dimensions,
    String? strengthsNote,
    String? improvementNote,
  }) async {
    isSaving = true;
    notifyListeners();
    try {
      final created = await _examEvalApi.createEvaluation(
        targetType: targetType,
        targetId: targetId,
        subjectId: subjectId,
        evaluationMonth: evaluationMonth,
        dimensions: dimensions,
        strengthsNote: strengthsNote,
        improvementNote: improvementNote,
      );
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);

      final matchingSection = switch (targetType) {
        EvaluationTargetType.student => EvaluationsWorkspaceSection.students,
        EvaluationTargetType.teacher => EvaluationsWorkspaceSection.teachers,
        EvaluationTargetType.staff => EvaluationsWorkspaceSection.staff,
      };
      activeSection = matchingSection;
      if (selectedMonth != null && selectedMonth != evaluationMonth.trim()) {
        selectedMonth = null;
      }
      await load();
      selectedEvaluation =
          evaluations
              .where((e) => e.evaluationId == created.evaluationId)
              .firstOrNull ??
          created;
      detailOpen = true;
      notifyListeners();
      return created;
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
      return null;
    } finally {
      isSaving = false;
      notifyListeners();
    }
  }
}
