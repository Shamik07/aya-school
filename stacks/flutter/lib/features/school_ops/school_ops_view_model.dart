import 'package:stacked/stacked.dart';

import '../../core/auth/auth_api.dart';
import '../../core/auth/session.dart';
import '../../core/diagnostics/diagnostics.dart';
import '../../core/ops/ops_api.dart';
import '../../core/ops/ops_models.dart';

enum SchoolOpsSection {
  appStructure,
  structure,
  directory,
  approvalsAndSchools,
}

enum StructureEntityKind {
  schoolClass,
  division,
  monitor,
  classroom,
  allocation,
}

final class SelectedStructureItem {
  const SelectedStructureItem({
    required this.kind,
    required this.id,
    this.parentClassId,
    this.allocationType,
  });

  final StructureEntityKind kind;
  final int id;
  final int? parentClassId;
  final String? allocationType;
}

class SchoolOpsViewModel extends BaseViewModel {
  SchoolOpsViewModel(this._authApi, this._opsApi, this._diagnostics);

  final AuthApi _authApi;
  final OpsApi _opsApi;
  final Diagnostics _diagnostics;

  // Default to `structure` so opening School Ops immediately displays classes (`Grade 5`).
  SchoolOpsSection section = SchoolOpsSection.structure;

  // Tab 1: 7-level curriculum tree & breadcrumb drill-down
  CurriculumTree? curriculumTree;
  final List<CurriculumNode> curriculumPath = <CurriculumNode>[];
  CurriculumNode? selectedCurriculumNode;

  // Tab 2: School Structure
  SchoolStructure? structure;
  List<DivisionMonitorItem> monitors = const [];
  List<TeacherAllocationItem> allocations = const [];
  String structureFilter = 'all';
  SelectedStructureItem? selectedStructureItem;

  // Tab 3: 11-Role School Users
  List<SchoolUserDirectoryItem> _users = const [];
  List<SchoolUserDirectoryItem> allUsersCache = const [];
  SchoolUserDirectoryItem? selectedUser;
  String? roleFilter;
  String searchQuery = '';

  // Tab 4: Registration Approvals, Super-Admin Schools & Guest Schools
  List<RegistrationQueueItem> registrations = const [];
  String? registrationStageFilter;
  AdminSchoolsOverview? adminSchoolsOverview;
  List<GuestSchool> guestSchools = const [];
  GuestSchoolResultsBundle? selectedGuestResults;

  bool hasLoaded = false;
  bool isMutating = false;
  String? errorMessage;
  String? actionMessage;
  int _loadCounter = 0;

  ActiveContext? get activeContext => _authApi.currentSession?.activeContext;

  AyaRole get activeRole => activeContext?.role ?? AyaRole.student;

  int get activeSchoolId => activeContext?.schoolId ?? 0;

  bool get isFounderAdmin => activeRole == AyaRole.mainAdmin;

  bool canProvisionRole(String targetRole) {
    final normalized = targetRole.trim().toLowerCase();
    if (activeRole == AyaRole.mainAdmin) return true;
    if (activeRole.isAdminOrPrincipal) return normalized != 'main_admin';
    if (activeRole == AyaRole.staff) {
      final sub = activeContext?.subRole;
      if (sub == 'staff_type_a') {
        return const <String>[
          'student',
          'junior_kids',
          'guardian',
          'ex_student',
        ].contains(normalized);
      }
      if (sub == 'staff_type_b') {
        return const <String>['teacher', 'staff'].contains(normalized);
      }
    }
    return false;
  }

  bool canToggleUserStatus(SchoolUserDirectoryItem target) {
    if (activeContext?.primeId != null &&
        target.primeId == activeContext!.primeId) {
      return false;
    }
    return canProvisionRole(target.role);
  }

  bool get canEditCurriculum {
    if (activeRole.isAdminOrPrincipal) return true;
    if (activeRole == AyaRole.teacher) {
      final lvl = currentCurriculumLevel;
      return lvl == CurriculumLevel.subjects || lvl == CurriculumLevel.chapters;
    }
    return false;
  }

  bool get canEditSchoolStructure =>
      activeRole.isAdminOrPrincipal ||
      (activeRole == AyaRole.staff && activeContext?.subRole == 'staff_type_a');

  bool get canManageMonitors =>
      canEditSchoolStructure || activeRole == AyaRole.teacher;

  bool get canViewDirectory =>
      activeRole.canWriteAcademic ||
      activeRole == AyaRole.staff ||
      activeRole == AyaRole.trustee;

  bool get canManageUsers =>
      activeRole.isAdminOrPrincipal ||
      (activeRole == AyaRole.staff &&
          (activeContext?.subRole == 'staff_type_a' ||
              activeContext?.subRole == 'staff_type_b'));

  bool get canManageRegistrations =>
      activeRole.isAdminOrPrincipal ||
      (activeRole == AyaRole.staff && activeContext?.subRole == 'staff_type_a');

  CurriculumLevel get currentCurriculumLevel {
    if (curriculumPath.isEmpty) return CurriculumLevel.streams;
    return curriculumPath.last.level.childLevel ?? CurriculumLevel.chapters;
  }

  List<CurriculumNode> get currentCurriculumItems {
    final tree = curriculumTree;
    if (tree == null) return const [];
    if (curriculumPath.isEmpty) return tree.streams;
    return curriculumPath.last.children;
  }

  List<SchoolUserDirectoryItem> get users {
    final q = searchQuery.trim().toLowerCase();
    if (q.isEmpty) return _users;
    return _users
        .where(
          (u) =>
              u.fullName.toLowerCase().contains(q) ||
              u.role.toLowerCase().contains(q) ||
              (u.subRole ?? '').toLowerCase().contains(q) ||
              (u.email ?? '').toLowerCase().contains(q),
        )
        .toList();
  }

  List<SchoolUserDirectoryItem> get studentOptions =>
      allUsersCache.where((u) => u.isStudentProfile).toList();

  List<SchoolUserDirectoryItem> get teacherOptions =>
      allUsersCache.where((u) => u.role == 'teacher').toList();

  List<SchoolUserDirectoryItem> get guardianOptions =>
      allUsersCache.where((u) => u.role == 'guardian').toList();

  List<StructureDivision> get allDivisions => <StructureDivision>[
    if (structure != null)
      for (final c in structure!.classes) ...c.divisions,
  ];

  Future<void> load() async {
    final ctx = activeContext;
    if (ctx == null || !ctx.hasSchool || activeSchoolId <= 0) return;
    final schoolId = activeSchoolId;
    final requestId = ++_loadCounter;
    errorMessage = null;
    setBusy(true);
    try {
      if (section == SchoolOpsSection.appStructure) {
        final tree = await _opsApi.getCurriculumTree();
        if (requestId != _loadCounter) return;
        curriculumTree = tree;
        _rebindCurriculumPath(tree);
      } else if (section == SchoolOpsSection.structure) {
        final loadedStructure = await _opsApi.getSchoolStructure(schoolId);
        List<DivisionMonitorItem> loadedMonitors = const [];
        List<TeacherAllocationItem> loadedAllocations = const [];
        CurriculumTree? loadedTree = curriculumTree;
        try {
          loadedMonitors = await _opsApi.listDivisionMonitors(schoolId);
          loadedAllocations = await _opsApi.listTeacherAllocations(schoolId);
          loadedTree ??= await _opsApi.getCurriculumTree();
          if (canViewDirectory && allUsersCache.isEmpty) {
            allUsersCache = await _opsApi.getSchoolUsers(schoolId);
          }
        } catch (_) {
          // Optional sub-resources degrade gracefully if role lacks access.
        }
        if (requestId != _loadCounter) return;
        structure = loadedStructure;
        monitors = loadedMonitors;
        allocations = loadedAllocations;
        curriculumTree = loadedTree;
      } else if (section == SchoolOpsSection.directory) {
        final loaded = await _opsApi.getSchoolUsers(schoolId, role: roleFilter);
        if (roleFilter == null) {
          allUsersCache = loaded;
        } else if (allUsersCache.isEmpty) {
          try {
            allUsersCache = await _opsApi.getSchoolUsers(schoolId);
          } catch (_) {}
        }
        if (requestId != _loadCounter) return;
        _users = loaded;
        if (selectedUser != null) {
          selectedUser =
              loaded
                  .where((u) => u.primeId == selectedUser!.primeId)
                  .firstOrNull;
        }
      } else {
        final loadedGuests = await _opsApi.listGuestSchools();
        List<RegistrationQueueItem> loadedRegs = const [];
        AdminSchoolsOverview? loadedAdminSchools;
        if (canManageRegistrations) {
          try {
            loadedRegs = await _opsApi.listRegistrations(
              stage: registrationStageFilter,
              schoolId: schoolId,
            );
          } catch (_) {}
        }
        if (isFounderAdmin) {
          try {
            loadedAdminSchools = await _opsApi.listAdminSchools();
          } catch (_) {}
        }
        if (requestId != _loadCounter) return;
        guestSchools = loadedGuests;
        registrations = loadedRegs;
        adminSchoolsOverview = loadedAdminSchools;
      }
      hasLoaded = true;
      _diagnostics.record(DiagnosticEvent.opsReadSucceeded);
    } catch (error, stackTrace) {
      if (requestId != _loadCounter) return;
      errorMessage = 'Could not load school operations data.';
      _diagnostics.recordError(
        DiagnosticEvent.opsReadFailed,
        error,
        stackTrace,
      );
    } finally {
      if (requestId == _loadCounter) setBusy(false);
    }
  }

  void _rebindCurriculumPath(CurriculumTree tree) {
    if (curriculumPath.isEmpty) {
      if (selectedCurriculumNode != null) {
        selectedCurriculumNode =
            tree.streams
                .where((n) => n.id == selectedCurriculumNode!.id)
                .firstOrNull;
      }
      return;
    }
    final rebuilt = <CurriculumNode>[];
    var candidates = tree.streams;
    for (final old in curriculumPath) {
      final match =
          candidates
              .where((c) => c.id == old.id && c.level == old.level)
              .firstOrNull;
      if (match == null) break;
      rebuilt.add(match);
      candidates = match.children;
    }
    curriculumPath
      ..clear()
      ..addAll(rebuilt);
    if (selectedCurriculumNode != null) {
      final pool =
          curriculumPath.isEmpty ? tree.streams : curriculumPath.last.children;
      selectedCurriculumNode =
          pool
              .where(
                (n) =>
                    n.id == selectedCurriculumNode!.id &&
                    n.level == selectedCurriculumNode!.level,
              )
              .firstOrNull ??
          curriculumPath.lastOrNull;
    }
  }

  Future<void> setSection(SchoolOpsSection next) async {
    if (section == next) return;
    section = next;
    await load();
  }

  // ---------------------------------------------------------------------------
  // S1.4 — Curriculum Navigation & CRUD
  // ---------------------------------------------------------------------------

  void selectCurriculumItem(CurriculumNode? node) {
    selectedCurriculumNode = node;
    notifyListeners();
  }

  void drillIntoCurriculumNode(CurriculumNode node) {
    if (node.level.childLevel == null) {
      selectedCurriculumNode = node;
      notifyListeners();
      return;
    }
    curriculumPath.add(node);
    selectedCurriculumNode = null;
    notifyListeners();
  }

  void popCurriculumToIndex(int index) {
    if (index < 0) {
      curriculumPath.clear();
    } else if (index < curriculumPath.length) {
      curriculumPath.removeRange(index + 1, curriculumPath.length);
    }
    selectedCurriculumNode = null;
    notifyListeners();
  }

  Future<bool> createCurriculum({
    required CurriculumLevel level,
    required String title,
    String abbreviation = '',
    String description = '',
    bool isOptional = false,
    int? position,
  }) async {
    final parent = curriculumPath.lastOrNull;
    final body = <String, dynamic>{
      'title': title.trim(),
      if (abbreviation.trim().isNotEmpty) 'abbreviation': abbreviation.trim(),
      if (description.trim().isNotEmpty) 'description': description.trim(),
      if (level == CurriculumLevel.subjects) 'is_optional': isOptional,
      if (level == CurriculumLevel.chapters && position != null)
        'position': position,
    };
    if (parent != null) {
      switch (level) {
        case CurriculumLevel.streams:
          break;
        case CurriculumLevel.courses:
          body['stream_id'] = parent.id;
        case CurriculumLevel.years:
          body['course_id'] = parent.id;
        case CurriculumLevel.sems:
          body['course_year_id'] = parent.id;
        case CurriculumLevel.units:
          body['course_sem_id'] = parent.id;
        case CurriculumLevel.subjects:
          final yearNode =
              curriculumPath
                  .where((n) => n.level == CurriculumLevel.years)
                  .firstOrNull;
          final courseNode =
              curriculumPath
                  .where((n) => n.level == CurriculumLevel.courses)
                  .firstOrNull;
          final semNode =
              curriculumPath
                  .where((n) => n.level == CurriculumLevel.sems)
                  .firstOrNull;
          body['course_unit_id'] = parent.id;
          body['course_year_id'] = yearNode?.id ?? parent.courseYearId ?? 1;
          if (courseNode != null) body['course_id'] = courseNode.id;
          if (semNode != null) body['course_sem_id'] = semNode.id;
        case CurriculumLevel.chapters:
          body['subject_id'] = parent.id;
      }
    }
    return _runMutation(() async {
      final created = await _opsApi.createCurriculumItem(level, body);
      await load();
      selectedCurriculumNode = created;
    });
  }

  Future<bool> updateCurriculum({
    required CurriculumNode node,
    required String title,
    String abbreviation = '',
    String description = '',
    int? position,
  }) async {
    return _runMutation(() async {
      final updated = await _opsApi.updateCurriculumItem(node.level, node.id, {
        'title': title.trim(),
        if (abbreviation.trim().isNotEmpty) 'abbreviation': abbreviation.trim(),
        'description': description.trim(),
        if (position != null) 'position': position,
      });
      await load();
      selectedCurriculumNode = updated;
    });
  }

  Future<bool> deleteCurriculum(CurriculumNode node) async {
    return _runMutation(() async {
      await _opsApi.deleteCurriculumItem(node.level, node.id);
      if (selectedCurriculumNode?.id == node.id) {
        selectedCurriculumNode = null;
      }
      await load();
    });
  }

  // ---------------------------------------------------------------------------
  // S1.5 — School Structure CRUD
  // ---------------------------------------------------------------------------

  void setStructureFilter(String filter) {
    structureFilter = filter;
    selectedStructureItem = null;
    notifyListeners();
  }

  void selectStructureItem(SelectedStructureItem? item) {
    selectedStructureItem = item;
    notifyListeners();
  }

  Future<bool> saveSchoolClass({
    int? classId,
    required String className,
    String? classAbb,
    int? courseYearId,
    String? description,
  }) => _runMutation(() async {
    if (classId == null) {
      await _opsApi.createSchoolClass(
        activeSchoolId,
        className: className,
        classAbb: classAbb,
        courseYearId: courseYearId,
        description: description,
      );
    } else {
      await _opsApi.updateSchoolClass(
        activeSchoolId,
        classId,
        className: className,
        classAbb: classAbb,
        description: description,
      );
    }
    await load();
  });

  Future<bool> removeSchoolClass(int classId) => _runMutation(() async {
    await _opsApi.deleteSchoolClass(activeSchoolId, classId);
    selectedStructureItem = null;
    await load();
  });

  Future<bool> saveSchoolDivision({
    int? divisionId,
    required int schoolClassId,
    required String divName,
    String? divAbb,
    String? description,
  }) => _runMutation(() async {
    if (divisionId == null) {
      await _opsApi.createSchoolDivision(
        activeSchoolId,
        schoolClassId: schoolClassId,
        divName: divName,
        divAbb: divAbb,
        description: description,
      );
    } else {
      await _opsApi.updateSchoolDivision(
        activeSchoolId,
        divisionId,
        divName: divName,
        divAbb: divAbb,
        description: description,
      );
    }
    await load();
  });

  Future<bool> removeSchoolDivision(int divisionId) => _runMutation(() async {
    await _opsApi.deleteSchoolDivision(activeSchoolId, divisionId);
    selectedStructureItem = null;
    await load();
  });

  Future<bool> saveMonitor({
    int? monitorId,
    required int schoolDivId,
    required int studentId,
  }) => _runMutation(() async {
    if (monitorId == null) {
      await _opsApi.createDivisionMonitor(
        activeSchoolId,
        schoolDivId: schoolDivId,
        studentId: studentId,
      );
    } else {
      await _opsApi.updateDivisionMonitor(
        activeSchoolId,
        monitorId,
        studentId: studentId,
      );
    }
    await load();
  });

  Future<bool> removeMonitor(int monitorId) => _runMutation(() async {
    await _opsApi.deleteDivisionMonitor(activeSchoolId, monitorId);
    selectedStructureItem = null;
    await load();
  });

  Future<bool> saveClassroom({
    int? classroomId,
    required String title,
    required String floor,
    String? abb,
    String? description,
    bool isOccupied = false,
  }) => _runMutation(() async {
    if (classroomId == null) {
      await _opsApi.createClassroom(
        activeSchoolId,
        title: title,
        floor: floor,
        abb: abb,
        description: description,
        isOccupied: isOccupied,
      );
    } else {
      await _opsApi.updateClassroom(
        activeSchoolId,
        classroomId,
        title: title,
        floor: floor,
        abb: abb,
        description: description,
        isOccupied: isOccupied,
      );
    }
    await load();
  });

  Future<bool> removeClassroom(int classroomId) => _runMutation(() async {
    await _opsApi.deleteClassroom(activeSchoolId, classroomId);
    selectedStructureItem = null;
    await load();
  });

  Future<bool> saveAllocation({
    int? allocationId,
    required String allocationType,
    required int schoolDivId,
    required int teacherId,
    int? subjectId,
  }) => _runMutation(() async {
    if (allocationId == null) {
      await _opsApi.createTeacherAllocation(
        activeSchoolId,
        allocationType: allocationType,
        schoolDivId: schoolDivId,
        teacherId: teacherId,
        subjectId: subjectId,
      );
    } else {
      await _opsApi.updateTeacherAllocation(
        activeSchoolId,
        allocationId,
        allocationType: allocationType,
        teacherId: teacherId,
        subjectId: subjectId,
      );
    }
    await load();
  });

  Future<bool> removeAllocation(int allocationId, String allocationType) =>
      _runMutation(() async {
        await _opsApi.deleteTeacherAllocation(
          activeSchoolId,
          allocationId,
          allocationType: allocationType,
        );
        selectedStructureItem = null;
        await load();
      });

  // ---------------------------------------------------------------------------
  // S1.6 — 11-Role School Users & Guardian-Student Linking
  // ---------------------------------------------------------------------------

  Future<void> setRoleFilter(String? role) async {
    if (roleFilter == role) return;
    roleFilter = role;
    selectedUser = null;
    await load();
  }

  void setSearchQuery(String q) {
    if (searchQuery == q) return;
    searchQuery = q;
    notifyListeners();
  }

  void selectUser(SchoolUserDirectoryItem? user) {
    selectedUser = user;
    notifyListeners();
  }

  Future<bool> createUser({
    required String name,
    required String role,
    String? subRole,
    String? email,
    String? phone,
    String? jobTitle,
    int? schoolDivId,
    int? studentId,
  }) => _runMutation(() async {
    if (!canProvisionRole(role)) {
      throw StateError('You do not have permission to create this role.');
    }
    if (activeSchoolId <= 0) {
      throw StateError('Select an active school before creating users.');
    }
    final created = await _opsApi.createSchoolUser(
      activeSchoolId,
      name: name,
      role: role,
      subRole: subRole,
      email: email,
      phone: phone,
      jobTitle: jobTitle,
      schoolDivId: schoolDivId,
      studentId: studentId,
    );
    await load();
    selectedUser = created;
  });

  Future<bool> editUser({
    required int primeId,
    String? name,
    String? subRole,
    String? jobTitle,
    bool? userBlocked,
  }) => _runMutation(() async {
    if (!canManageUsers) {
      throw StateError('You do not have permission to edit school users.');
    }
    if (activeSchoolId <= 0) {
      throw StateError('Select an active school before updating users.');
    }
    final target = allUsersCache.where((u) => u.primeId == primeId).firstOrNull;
    if (target != null && !canProvisionRole(target.role)) {
      throw StateError('You do not have permission to manage this user role.');
    }
    if (userBlocked == true &&
        activeContext?.primeId != null &&
        primeId == activeContext!.primeId) {
      throw StateError('You cannot block your own account.');
    }
    await _opsApi.updateSchoolUser(
      activeSchoolId,
      primeId,
      name: name,
      subRole: subRole,
      jobTitle: jobTitle,
      userBlocked: userBlocked,
    );
    await load();
  });

  Future<bool> linkGuardian({
    required int guardianPrimeId,
    int? guardianId,
    required int studentId,
    String subRole = 'guardian_type_a',
  }) => _runMutation(() async {
    if (!canManageRegistrations) {
      throw StateError(
        'You do not have permission to link guardians to students.',
      );
    }
    if (activeSchoolId <= 0) {
      throw StateError('Select an active school before linking guardians.');
    }
    await _opsApi.linkGuardianToStudent(
      activeSchoolId,
      guardianPrimeId: guardianPrimeId,
      guardianId: guardianId,
      studentId: studentId,
      subRole: subRole,
    );
    await load();
  });

  // ---------------------------------------------------------------------------
  // UDISE+ Onboarding Dropzone & APAAR Export
  // ---------------------------------------------------------------------------

  Future<UdiseImportResult?> importUdiseRoster({
    required String csvText,
    String filename = 'udise-roster.csv',
    bool dryRun = true,
  }) async {
    UdiseImportResult? outcome;
    final ok = await _runMutation(() async {
      outcome = await _opsApi.importUdiseRoster(
        schoolId: activeSchoolId,
        csvText: csvText,
        filename: filename,
        dryRun: dryRun,
      );
      if (!dryRun) {
        allUsersCache = const [];
        await load();
      }
    });
    return ok ? outcome : null;
  }

  Future<ApaarExportResult?> exportApaarCsv() async {
    try {
      final result = await _opsApi.exportApaarCsv(schoolId: activeSchoolId);
      _diagnostics.record(DiagnosticEvent.opsReadSucceeded);
      return result;
    } catch (error, stackTrace) {
      actionMessage = 'Could not generate APAAR / UDISE+ export.';
      _diagnostics.recordError(
        DiagnosticEvent.opsReadFailed,
        error,
        stackTrace,
      );
      notifyListeners();
      return null;
    }
  }

  // ---------------------------------------------------------------------------
  // S1.3 & S1.1 — Registration Approvals, Founder Switcher & Guest Results
  // ---------------------------------------------------------------------------

  Future<void> setRegistrationStageFilter(String? stage) async {
    if (registrationStageFilter == stage) return;
    registrationStageFilter = stage;
    await load();
  }

  Future<bool> decideRegistration(
    int registrationId, {
    required bool approve,
    String? reviewerNotes,
  }) => _runMutation(() async {
    await _opsApi.decideRegistration(
      registrationId,
      approve: approve,
      reviewerNotes: reviewerNotes,
    );
    await load();
  });

  Future<bool> switchFounderSchool(int schoolId) => _runMutation(() async {
    await _authApi.switchContext(schoolId: schoolId, role: AyaRole.mainAdmin);
    await load();
  });

  Future<GuestSchoolResultsBundle?> loadGuestResults(int guestSchoolId) async {
    try {
      final res = await _opsApi.getGuestSchoolResults(guestSchoolId);
      selectedGuestResults = res;
      _diagnostics.record(DiagnosticEvent.opsReadSucceeded);
      return res;
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsReadFailed,
        error,
        stackTrace,
      );
      return null;
    }
  }

  Future<bool> _runMutation(Future<void> Function() action) async {
    actionMessage = null;
    isMutating = true;
    notifyListeners();
    try {
      await action();
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      return true;
    } catch (error, stackTrace) {
      actionMessage = 'Operation failed. Please check permissions or inputs.';
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
      return false;
    } finally {
      isMutating = false;
      notifyListeners();
    }
  }
}
