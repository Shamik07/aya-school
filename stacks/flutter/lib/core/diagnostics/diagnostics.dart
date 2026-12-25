import 'dart:developer' as developer;

import 'package:flutter/foundation.dart';

/// Privacy-safe event names recorded locally without user credentials or PII.
enum DiagnosticEvent {
  authSignInSucceeded,
  authSignInFailed,
  authSignOutSucceeded,
  authSignOutFailed,
  contextSwitchSucceeded,
  contextSwitchFailed,
  classesReadSucceeded,
  classesReadFailed,
  attendanceReadSucceeded,
  attendanceReadFailed,
  attendanceSubmitSucceeded,
  attendanceSubmitFailed,
  noticesReadSucceeded,
  noticesReadFailed,
  noticeCreateSucceeded,
  noticeCreateFailed,
  timetableReadSucceeded,
  timetableReadFailed,
  dmsReadSucceeded,
  dmsReadFailed,
  dmsWriteSucceeded,
  dmsWriteFailed,
  opsReadSucceeded,
  opsReadFailed,
  opsWriteSucceeded,
  opsWriteFailed,
  appError,
}

/// Replaceable boundary for local diagnostics and a future analytics adapter.
abstract interface class Diagnostics {
  void record(DiagnosticEvent event);

  void recordError(DiagnosticEvent event, Object error, StackTrace stackTrace);
}

/// Records event names locally in debug builds and does nothing in release.
final class LocalDiagnostics implements Diagnostics {
  const LocalDiagnostics();

  @override
  void record(DiagnosticEvent event) {
    if (kDebugMode) {
      developer.log(
        event.name,
        name: _categoryFor(event),
        level: _levelFor(event),
      );
    }
  }

  @override
  void recordError(DiagnosticEvent event, Object error, StackTrace stackTrace) {
    if (kDebugMode) {
      developer.log(
        '${event.name}: ${error.runtimeType}',
        name: _categoryFor(event),
        level: _levelFor(event),
        stackTrace: stackTrace,
      );
    }
  }

  String _categoryFor(DiagnosticEvent event) => switch (event) {
    DiagnosticEvent.authSignInSucceeded ||
    DiagnosticEvent.authSignInFailed ||
    DiagnosticEvent.authSignOutSucceeded ||
    DiagnosticEvent.authSignOutFailed ||
    DiagnosticEvent.contextSwitchSucceeded ||
    DiagnosticEvent.contextSwitchFailed => 'aya.auth',
    DiagnosticEvent.dmsReadSucceeded ||
    DiagnosticEvent.dmsReadFailed ||
    DiagnosticEvent.dmsWriteSucceeded ||
    DiagnosticEvent.dmsWriteFailed => 'aya.dms',
    DiagnosticEvent.opsReadSucceeded ||
    DiagnosticEvent.opsReadFailed ||
    DiagnosticEvent.opsWriteSucceeded ||
    DiagnosticEvent.opsWriteFailed => 'aya.ops',
    DiagnosticEvent.appError => 'aya.app',
    _ => 'aya.school',
  };

  int _levelFor(DiagnosticEvent event) => switch (event) {
    DiagnosticEvent.authSignInSucceeded ||
    DiagnosticEvent.authSignOutSucceeded ||
    DiagnosticEvent.contextSwitchSucceeded ||
    DiagnosticEvent.classesReadSucceeded ||
    DiagnosticEvent.attendanceReadSucceeded ||
    DiagnosticEvent.attendanceSubmitSucceeded ||
    DiagnosticEvent.noticesReadSucceeded ||
    DiagnosticEvent.noticeCreateSucceeded ||
    DiagnosticEvent.timetableReadSucceeded ||
    DiagnosticEvent.dmsReadSucceeded ||
    DiagnosticEvent.dmsWriteSucceeded ||
    DiagnosticEvent.opsReadSucceeded ||
    DiagnosticEvent.opsWriteSucceeded => 800,
    DiagnosticEvent.appError => 1000,
    _ => 900,
  };
}

/// A no-op implementation for callers that need diagnostics disabled.
final class NoopDiagnostics implements Diagnostics {
  const NoopDiagnostics();

  @override
  void record(DiagnosticEvent event) {}

  @override
  void recordError(
    DiagnosticEvent event,
    Object error,
    StackTrace stackTrace,
  ) {}
}
