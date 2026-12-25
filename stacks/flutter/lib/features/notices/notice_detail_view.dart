import 'dart:async';

import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';
import 'package:stacked/stacked.dart';

import '../../core/diagnostics/diagnostics.dart';
import '../../core/school/school_api.dart';
import 'notice_detail_view_model.dart';

class NoticeDetailView extends StatelessWidget {
  const NoticeDetailView({
    required this.schoolApi,
    required this.noticeId,
    this.diagnostics = const NoopDiagnostics(),
    super.key,
  });

  final SchoolApi schoolApi;
  final int noticeId;
  final Diagnostics diagnostics;

  @override
  Widget build(BuildContext context) {
    return ViewModelBuilder<NoticeDetailViewModel>.reactive(
      viewModelBuilder:
          () =>
              NoticeDetailViewModel(schoolApi, diagnostics, noticeId: noticeId),
      onViewModelReady: (model) => unawaited(model.load()),
      builder: (context, model, _) {
        final theme = Theme.of(context);
        final item = model.notice;
        return Scaffold(
          appBar: AppBar(title: const Text('Notice')),
          body: Center(
            child: ConstrainedBox(
              constraints: const BoxConstraints(maxWidth: 760),
              child: Padding(
                padding: const EdgeInsets.all(24),
                child:
                    model.isBusy
                        ? const AppSkeletonList(
                          label: 'Loading notice details',
                          itemCount: 1,
                        )
                        : model.errorMessage != null || item == null
                        ? AppErrorState(
                          title: 'Notice unavailable',
                          message:
                              model.errorMessage ??
                              'This notice could not be found.',
                          onRetry: model.load,
                        )
                        : Card(
                          child: Padding(
                            padding: const EdgeInsets.all(24),
                            child: Column(
                              mainAxisSize: MainAxisSize.min,
                              crossAxisAlignment: CrossAxisAlignment.stretch,
                              children: [
                                Wrap(
                                  spacing: 8,
                                  runSpacing: 8,
                                  children: [
                                    AppStatusBadge(
                                      label: item.targetType.label,
                                      tone: AppStatusTone.primary,
                                    ),
                                    if (item.isExpired)
                                      const AppStatusBadge(
                                        label: 'Expired',
                                        tone: AppStatusTone.neutral,
                                      ),
                                  ],
                                ),
                                const SizedBox(height: 16),
                                Text(
                                  item.title,
                                  style: theme.textTheme.headlineSmall,
                                ),
                                const SizedBox(height: 8),
                                if (item.expiresAt.isNotEmpty)
                                  Text(
                                    'Expires ${item.expiresAt.split('T').first}',
                                    style: theme.textTheme.bodySmall?.copyWith(
                                      color: theme.colorScheme.onSurfaceVariant,
                                    ),
                                  ),
                                const SizedBox(height: 16),
                                Text(
                                  item.description,
                                  style: theme.textTheme.bodyLarge,
                                ),
                              ],
                            ),
                          ),
                        ),
              ),
            ),
          ),
        );
      },
    );
  }
}
