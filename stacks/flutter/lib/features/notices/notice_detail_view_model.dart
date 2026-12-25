import 'package:stacked/stacked.dart';

import '../../core/diagnostics/diagnostics.dart';
import '../../core/school/school_api.dart';
import '../../core/school/school_models.dart';

class NoticeDetailViewModel extends BaseViewModel {
  NoticeDetailViewModel(
    this._schoolApi,
    this._diagnostics, {
    required this.noticeId,
  });

  final SchoolApi _schoolApi;
  final Diagnostics _diagnostics;
  final int noticeId;

  NoticeItem? notice;
  String? errorMessage;

  Future<void> load() async {
    errorMessage = null;
    setBusy(true);
    try {
      notice = await _schoolApi.getNoticeDetail(noticeId);
      _diagnostics.record(DiagnosticEvent.noticesReadSucceeded);
    } catch (error, stackTrace) {
      errorMessage = 'Could not load this notice.';
      _diagnostics.recordError(
        DiagnosticEvent.noticesReadFailed,
        error,
        stackTrace,
      );
    } finally {
      setBusy(false);
    }
  }
}
