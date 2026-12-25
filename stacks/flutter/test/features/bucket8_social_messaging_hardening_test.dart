import 'package:aya_ui/aya_ui.dart';
import 'package:flutter_aya/core/auth/mock_auth_api.dart';
import 'package:flutter_aya/core/auth/session.dart';
import 'package:flutter_aya/core/diagnostics/diagnostics.dart';
import 'package:flutter_aya/core/dms/file_picker_adapter.dart';
import 'package:flutter_aya/core/dms/mock_dms_api.dart';
import 'package:flutter_aya/core/api/api_exception.dart';
import 'package:flutter_aya/core/social_messaging/mock_social_messaging_api.dart';
import 'package:flutter_aya/core/social_messaging/social_messaging_models.dart';
import 'package:flutter_aya/features/campus_social/campus_social_view_model.dart';
import 'package:flutter_aya/features/messages/messages_view_model.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  group('Bucket 8 RBAC & Safety Hardening', () {
    test(
      'Junior Kids are fail-closed in Messages and Campus Social VMs',
      () async {
        final authApi = MockAuthApi();
        await authApi.signIn(
          identifier: MockAuthApi.juniorIdentifier,
          password: MockAuthApi.demoPassword,
        );
        final api = MockSocialMessagingApi(authApi: authApi);
        final dmsApi = MockDmsApi(authApi: authApi);
        final diagnostics = const NoopDiagnostics();
        final picker = MemoryFilePickerAdapter();
        final messagesVm = MessagesViewModel(
          authApi: authApi,
          socialMessagingApi: api,
          dmsApi: dmsApi,
          filePicker: picker,
          diagnostics: diagnostics,
        );
        final socialVm = CampusSocialViewModel(
          authApi: authApi,
          socialMessagingApi: api,
          dmsApi: dmsApi,
          filePicker: picker,
          diagnostics: diagnostics,
        );

        expect(messagesVm.isJuniorKids, isTrue);
        expect(messagesVm.canCreateThreads, isFalse);
        expect(messagesVm.visibleContextTypes, isEmpty);
        expect(socialVm.isJuniorKids, isTrue);
        expect(socialVm.canAccessSocial, isFalse);
        expect(socialVm.canParticipateInClubsAndDiscuss, isFalse);
        expect(socialVm.isStudentAuthor, isFalse);
      },
    );

    test('Vacancy thread context is restricted to staff and faculty', () async {
      final authApi = MockAuthApi();
      await authApi.signIn(
        identifier: MockAuthApi.studentIdentifier,
        password: MockAuthApi.demoPassword,
      );
      final api = MockSocialMessagingApi(authApi: authApi);
      final dmsApi = MockDmsApi(authApi: authApi);
      final diagnostics = const NoopDiagnostics();
      final picker = MemoryFilePickerAdapter();
      final studentVm = MessagesViewModel(
        authApi: authApi,
        socialMessagingApi: api,
        dmsApi: dmsApi,
        filePicker: picker,
        diagnostics: diagnostics,
      );
      expect(
        studentVm.canAccessContextType(AppThreadContextType.vacancy),
        isFalse,
      );

      await authApi.signIn(
        identifier: MockAuthApi.teacherIdentifier,
        password: MockAuthApi.demoPassword,
      );
      final teacherVm = MessagesViewModel(
        authApi: authApi,
        socialMessagingApi: api,
        dmsApi: dmsApi,
        filePicker: picker,
        diagnostics: diagnostics,
      );
      expect(
        teacherVm.canAccessContextType(AppThreadContextType.vacancy),
        isTrue,
      );
    });

    test(
      'Mock createDiscussion handles short messages without RangeError',
      () async {
        final authApi = MockAuthApi();
        await authApi.signIn(
          identifier: MockAuthApi.studentIdentifier,
          password: MockAuthApi.demoPassword,
        );
        final api = MockSocialMessagingApi(authApi: authApi);
        final created = await api.createDiscussion(
          title: '',
          message: 'Short body',
          category: 'general',
        );
        expect(created.title, 'Short body');
      },
    );

    test(
      'Editing a published student article reverts it to pendingReview',
      () async {
        final authApi = MockAuthApi();
        await authApi.signIn(
          identifier: MockAuthApi.studentIdentifier,
          password: MockAuthApi.demoPassword,
        );
        final api = MockSocialMessagingApi(authApi: authApi);
        final draft = await api.createNewsArticle(
          headline: 'Science Week Recap',
          edition: NewsEdition.campusBuzz,
          pages: const [
            NewsPageDraft(
              pageNumber: 1,
              headline: 'Highlights',
              body: 'Hands-on robotics showcase for middle school.',
            ),
          ],
        );
        expect(draft.status, NewsArticleStatus.pendingReview);

        await authApi.signIn(
          identifier: MockAuthApi.teacherIdentifier,
          password: MockAuthApi.demoPassword,
        );
        final published = await api.moderateNewsArticle(
          draft.newsId,
          decision: NewsModerationDecision.publish,
        );
        expect(published.status, NewsArticleStatus.published);

        await authApi.signIn(
          identifier: MockAuthApi.studentIdentifier,
          password: MockAuthApi.demoPassword,
        );
        final edited = await api.updateNewsArticle(
          draft.newsId,
          headline: 'Science Week Recap (Updated)',
        );
        expect(edited.status, NewsArticleStatus.pendingReview);
      },
    );

    test(
      'Guest cannot create discussions via MockSocialMessagingApi',
      () async {
        final authApi = MockAuthApi();
        await authApi.signIn(
          identifier: MockAuthApi.guestIdentifier,
          password: MockAuthApi.demoPassword,
        );
        final api = MockSocialMessagingApi(authApi: authApi);
        await expectLater(
          () => api.createDiscussion(title: 'Probe', message: 'Hello'),
          throwsA(
            isA<ApiException>().having((e) => e.statusCode, 'status', 403),
          ),
        );
        expect(authApi.currentSession?.activeContext.role, AyaRole.guest);
      },
    );
  });
}
