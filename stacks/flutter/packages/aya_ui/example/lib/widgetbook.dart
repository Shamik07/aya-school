import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';
import 'package:widgetbook/widgetbook.dart';

void main() => runApp(const AyaWidgetbook());

class AyaWidgetbook extends StatelessWidget {
  const AyaWidgetbook({super.key});

  @override
  Widget build(BuildContext context) => Widgetbook.material(
    home: const Center(child: Text('Select a component state to preview.')),
    addons: [
      MaterialThemeAddon(
        themes: [
          WidgetbookTheme(name: 'Light', data: AppTheme.light),
          WidgetbookTheme(name: 'Dark', data: AppTheme.dark),
        ],
      ),
      ViewportAddon([
        Viewports.none,
        IosViewports.iPhoneSE,
        AndroidViewports.samsungGalaxyA50,
        AndroidViewports.mediumTablet,
      ]),
      TextScaleAddon(),
    ],
    directories: [
      WidgetbookComponent(
        name: 'Page scaffold',
        useCases: [
          WidgetbookUseCase.child(
            name: 'Default with header',
            child: AppPageScaffold(
              title: 'Attendance',
              subtitle: 'Daily & period class register',
              actions: [
                AppButton(
                  label: 'Save Attendance',
                  icon: Icons.check,
                  onPressed: _noop,
                ),
              ],
              body: const AppSkeletonList(itemCount: 2),
            ),
          ),
        ],
      ),
      WidgetbookComponent(
        name: 'Section header',
        useCases: [
          WidgetbookUseCase.child(
            name: 'With subtitle and trailing action',
            child: _Frame(
              child: AppSectionHeader(
                title: 'Recent documents',
                subtitle: 'Updated by school staff',
                trailing: TextButton(
                  onPressed: _noop,
                  child: const Text('See all'),
                ),
              ),
            ),
          ),
        ],
      ),
      WidgetbookComponent(
        name: 'Search filter bar',
        useCases: [
          WidgetbookUseCase.child(
            name: 'With filter chips',
            child: _Frame(
              child: AppSearchFilterBar(
                hintText: 'Search documents',
                filters: [
                  FilterChip(
                    label: const Text('All'),
                    selected: true,
                    onSelected: (_) {},
                  ),
                  FilterChip(
                    label: const Text('PDF'),
                    selected: false,
                    onSelected: (_) {},
                  ),
                  FilterChip(
                    label: const Text('Circulars'),
                    selected: false,
                    onSelected: (_) {},
                  ),
                ],
              ),
            ),
          ),
        ],
      ),
      WidgetbookComponent(
        name: 'Metric card',
        useCases: [
          WidgetbookUseCase.child(
            name: 'KPI with status badge',
            child: const _Frame(
              child: AppMetricCard(
                label: 'Attendance rate',
                value: '96.4%',
                icon: Icons.fact_check_outlined,
                subtitle: '28 of 29 present',
                badge: AppStatusBadge(
                  label: 'Present',
                  tone: AppStatusTone.primary,
                ),
              ),
            ),
          ),
        ],
      ),
      WidgetbookComponent(
        name: 'File tile',
        useCases: [
          WidgetbookUseCase.child(
            name: 'PDF document',
            child: _Frame(
              child: AppFileTile(
                title: 'Term 2 Syllabus.pdf',
                subtitle: 'Grade 8 Science',
                mimeType: 'application/pdf',
                versionLabel: 'v3',
                sizeLabel: '2.1 MB',
                dateLabel: 'Dec 20, 2026',
                badge: const AppStatusBadge(
                  label: 'Class',
                  tone: AppStatusTone.primary,
                ),
                actions: [
                  IconButton(
                    tooltip: 'Download',
                    onPressed: _noop,
                    icon: const Icon(Icons.download_outlined),
                  ),
                ],
                onTap: _noop,
              ),
            ),
          ),
        ],
      ),
      WidgetbookComponent(
        name: 'Adaptive sheet',
        useCases: [
          WidgetbookUseCase(
            name: 'Responsive trigger',
            builder:
                (context) => _Frame(
                  child: AppButton(
                    label: 'Open adaptive sheet',
                    onPressed:
                        () => AppAdaptiveSheet.show<void>(
                          context: context,
                          title: 'Switch context',
                          subtitle: 'Select school or linked child',
                          actions: [
                            TextButton(
                              onPressed: () => Navigator.of(context).pop(),
                              child: const Text('Done'),
                            ),
                          ],
                          builder:
                              (_) => const Text(
                                'Uses a modal bottom sheet under 720px '
                                'and a Material 3 dialog at 720px or wider.',
                              ),
                        ),
                  ),
                ),
          ),
        ],
      ),
      WidgetbookComponent(
        name: 'Status badge',
        useCases: [
          WidgetbookUseCase.child(
            name: 'All tones',
            child: const _Frame(
              child: Wrap(
                spacing: 8,
                runSpacing: 8,
                children: [
                  AppStatusBadge(label: 'Draft'),
                  AppStatusBadge(
                    label: 'Present',
                    tone: AppStatusTone.primary,
                    icon: Icons.check_circle_outline,
                  ),
                  AppStatusBadge(label: 'Late', tone: AppStatusTone.warning),
                  AppStatusBadge(label: 'Absent', tone: AppStatusTone.error),
                ],
              ),
            ),
          ),
        ],
      ),
      WidgetbookComponent(
        name: 'Button',
        useCases: [
          WidgetbookUseCase.child(
            name: 'Filled',
            child: const _Frame(
              child: AppButton(label: 'Continue', onPressed: _noop),
            ),
          ),
          WidgetbookUseCase.child(
            name: 'Outlined',
            child: const _Frame(
              child: AppButton(
                label: 'Secondary action',
                variant: AppButtonVariant.outlined,
                onPressed: _noop,
              ),
            ),
          ),
          WidgetbookUseCase.child(
            name: 'Busy',
            child: const _Frame(
              child: AppButton(label: 'Saving', isBusy: true, onPressed: _noop),
            ),
          ),
          WidgetbookUseCase.child(
            name: 'Disabled',
            child: const _Frame(
              child: AppButton(label: 'Continue', onPressed: null),
            ),
          ),
        ],
      ),
      WidgetbookComponent(
        name: 'Text field',
        useCases: [
          WidgetbookUseCase.child(
            name: 'Default',
            child: const _Frame(
              child: AppTextField(
                label: 'School name',
                hintText: 'Aya Demo Academy',
              ),
            ),
          ),
          WidgetbookUseCase.child(
            name: 'Validation error',
            child: _Frame(
              child: Form(
                autovalidateMode: AutovalidateMode.always,
                child: AppTextField(
                  label: 'School name',
                  validator: _requiredName,
                ),
              ),
            ),
          ),
          WidgetbookUseCase.child(
            name: 'Disabled',
            child: const _Frame(
              child: AppTextField(label: 'School name', enabled: false),
            ),
          ),
        ],
      ),
      WidgetbookComponent(
        name: 'Content states',
        useCases: [
          WidgetbookUseCase.child(
            name: 'Loading',
            child: const _Frame(
              child: AppLoadingIndicator(label: 'Loading items'),
            ),
          ),
          WidgetbookUseCase.child(
            name: 'Empty',
            child: const _Frame(
              child: AppEmptyState(
                title: 'Nothing here yet',
                message: 'Create your first item to get started.',
                action: AppButton(label: 'Create item', onPressed: _noop),
              ),
            ),
          ),
          WidgetbookUseCase.child(
            name: 'Error',
            child: const _Frame(
              child: AppErrorState(
                title: 'Could not load items',
                message: 'Check your connection, then try again.',
                onRetry: _noop,
              ),
            ),
          ),
        ],
      ),
      WidgetbookComponent(
        name: 'Confirmation dialog',
        useCases: [
          WidgetbookUseCase(
            name: 'Destructive',
            builder:
                (context) => _Frame(
                  child: AppButton(
                    label: 'Open confirmation',
                    onPressed:
                        () => showDialog<void>(
                          context: context,
                          builder:
                              (dialogContext) => AppConfirmationDialog(
                                title: 'Delete this item?',
                                message:
                                    'This is a preview. No item will be deleted.',
                                cancelLabel: 'Keep item',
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
          ),
        ],
      ),
      WidgetbookComponent(
        name: 'Stage 2 interactive primitives',
        useCases: [
          WidgetbookUseCase.child(
            name: 'Red-pen annotation canvas',
            child: const Padding(
              padding: EdgeInsets.all(16),
              child: SizedBox(height: 440, child: AppAnnotationCanvas()),
            ),
          ),
          WidgetbookUseCase.child(
            name: '3D perspective flip card',
            child: _Frame(
              child: AppFlipCard3D(
                subjectLabel: 'Biology',
                chapterLabel: 'Cell Division',
                cardIndexLabel: '1 / 12',
                onFavoriteChanged: (_) {},
                front: const Text('What is the powerhouse of the cell?'),
                back: const Text(
                  'The mitochondrion generates most of the cell ATP supply.',
                ),
              ),
            ),
          ),
          WidgetbookUseCase.child(
            name: '5-level smile rating bar',
            child: _Frame(
              child: Column(
                mainAxisSize: MainAxisSize.min,
                children: [
                  AppSmileRatingBar(selectedRating: 4, onRatingChanged: (_) {}),
                  const SizedBox(height: 16),
                  const AppSmileRatingBar.distribution(
                    counts: <int, int>{5: 14, 4: 9, 3: 3, 2: 1, 1: 0},
                  ),
                ],
              ),
            ),
          ),
          WidgetbookUseCase.child(
            name: 'Radial score & 360 gauge',
            child: const _Frame(
              child: AppRadialScoreGauge(
                centerLabel: '88%',
                subtitle: '360° Index',
                segments: <AppGaugeSegment>[
                  AppGaugeSegment(label: 'Concepts', value: 0.92),
                  AppGaugeSegment(label: 'Practice', value: 0.85),
                  AppGaugeSegment(label: 'Teamwork', value: 0.90),
                  AppGaugeSegment(label: 'Punctuality', value: 0.88),
                  AppGaugeSegment(label: 'Curiosity', value: 0.85),
                ],
              ),
            ),
          ),
          WidgetbookUseCase.child(
            name: 'Countdown timer pill',
            child: const _Frame(
              child: Wrap(
                spacing: 12,
                runSpacing: 12,
                children: [
                  AppCountdownTimerPill(
                    remainingSeconds: 185,
                    totalSeconds: 300,
                  ),
                  AppCountdownTimerPill(remainingSeconds: 8, totalSeconds: 300),
                ],
              ),
            ),
          ),
        ],
      ),
      WidgetbookComponent(
        name: 'Stage 3 finance & workflow primitives',
        useCases: [
          WidgetbookUseCase.child(
            name: 'Direct UPI & UTR checkout card',
            child: _Frame(
              child: AppUpiCheckoutCard(
                payeeName: 'Aya Demo Academy',
                receiverUpiId: 'aya.fees@axisbank',
                title: 'Term 2 Tuition & Science Lab Fee',
                gstin: '27AABCA1234F1Z5',
                totalPayableLabel: '₹14,680.00',
                lineItems: const [
                  AppFeeLineItem(
                    label: 'Base Tuition Fee',
                    amountLabel: '₹12,500.00',
                  ),
                  AppFeeLineItem(
                    label: 'GST (18%)',
                    amountLabel: '₹2,250.00',
                    isTax: true,
                  ),
                  AppFeeLineItem(
                    label: 'Late Payment Penalty',
                    amountLabel: '₹430.00',
                    isPenalty: true,
                  ),
                  AppFeeLineItem(
                    label: 'Merit Scholarship',
                    amountLabel: '-₹500.00',
                    isDiscount: true,
                  ),
                ],
                qrCodeWidget: const SizedBox.square(
                  dimension: 128,
                  child: Icon(Icons.qr_code_2_rounded, size: 112),
                ),
                onLaunchUpiApp: _noop,
                onSubmitUtr: (_) {},
              ),
            ),
          ),
          WidgetbookUseCase.child(
            name: 'Multi-step workflow checklist card',
            child: _Frame(
              child: AppStepChecklistCard(
                title: 'Annual Science Fair Setup',
                subtitle: 'Auditorium & Lab Readiness',
                priorityLabel: 'High',
                statusLabel: 'In Progress',
                dueDateLabel: 'Due 28 Dec 2026',
                assignees: const ['Meera Nair', 'Rohan Kulkarni'],
                steps: const [
                  AppWorkflowStepItem(
                    id: 'step-1',
                    title: 'Confirm exhibitor table layout',
                    isCompleted: true,
                    assigneeLabel: 'Meera',
                  ),
                  AppWorkflowStepItem(
                    id: 'step-2',
                    title: 'Inspect fire extinguisher & electrical load',
                    subtitle: 'Lab Wing B',
                    assigneeLabel: 'Rohan',
                  ),
                ],
                onToggleStep: (_, _) {},
                onAddStep: _noop,
              ),
            ),
          ),
          WidgetbookUseCase.child(
            name: 'Financial ledger summary strip',
            child: const Padding(
              padding: EdgeInsets.all(16),
              child: AppFinancialSummaryStrip(
                items: [
                  AppFinancialKpiItem(
                    label: 'Total Invoiced',
                    value: '₹18,40,000',
                    deltaLabel: 'Term 2',
                    icon: Icons.receipt_long_outlined,
                  ),
                  AppFinancialKpiItem(
                    label: 'Collected',
                    value: '₹15,20,000',
                    deltaLabel: '82.6%',
                    icon: Icons.savings_outlined,
                    tone: AppGaugeTone.secondary,
                  ),
                  AppFinancialKpiItem(
                    label: 'Pending UTR Verification',
                    value: '₹1,85,000',
                    deltaLabel: '6 claims',
                    icon: Icons.hourglass_top_rounded,
                    tone: AppGaugeTone.tertiary,
                  ),
                  AppFinancialKpiItem(
                    label: 'Overdue Balance',
                    value: '₹1,35,000',
                    deltaLabel: '9 accounts',
                    icon: Icons.warning_amber_rounded,
                    tone: AppGaugeTone.error,
                  ),
                ],
              ),
            ),
          ),
        ],
      ),
      WidgetbookComponent(
        name: 'Stage 4 social & messaging primitives',
        useCases: [
          WidgetbookUseCase.child(
            name: '12-context thread panel',
            child: _Frame(
              child: AppContextThreadPanel(
                contextType: AppThreadContextType.lectureDoubt,
                title: 'Optics & Refraction Doubts',
                subtitle: 'Grade 10 Physics · Ch. 4',
                canModerate: true,
                onToggleChatActive: (_) {},
                onRefresh: _noop,
                onAttachFile: _noop,
                onSendMessage: (_) {},
                messages: const [
                  AppThreadMessageItem(
                    messageId: 101,
                    senderName: 'Aarav Sharma',
                    senderRoleLabel: 'Student',
                    body: 'Why does light bend toward the normal in glass?',
                    timestampLabel: '10:14 AM',
                  ),
                  AppThreadMessageItem(
                    messageId: 102,
                    senderName: 'Dr. Kavita Iyer',
                    senderRoleLabel: 'Teacher',
                    body:
                        'Glass has a higher refractive index, slowing phase velocity.',
                    timestampLabel: '10:17 AM',
                    isMe: true,
                    attachmentLabel: 'Snells_Law_Diagram.pdf',
                  ),
                ],
              ),
            ),
          ),
          WidgetbookUseCase.child(
            name: '3D flip-newspaper magazine reader',
            child: _Frame(
              child: AppFlipNewspaperReader(
                editionTitle: 'CAMPUS BUZZ',
                issueSubtitle: 'Issue #14 · December 2026',
                likeCount: 42,
                isLiked: true,
                onToggleLike: (_) {},
                onToggleFavorite: (_) {},
                pages: const [
                  AppNewspaperPageData(
                    pageNumber: 1,
                    kicker: 'Science & Innovation',
                    headline:
                        'Robotics Club Wins Regional Autonomous Rover Cup',
                    authorByline: 'By Diya Menon · Grade 11',
                    body:
                        'Student engineers built an obstacle-aware solar rover '
                        'that completed all three terrain trials without manual override.',
                  ),
                  AppNewspaperPageData(
                    pageNumber: 2,
                    kicker: 'Arts & Culture',
                    headline: 'Winter Symphony Fills Campus Amphitheatre',
                    authorByline: 'By Kabir Bose · Grade 9',
                    body:
                        'Forty student musicians performed original ensembles '
                        'for parents, alumni, and faculty.',
                  ),
                ],
              ),
            ),
          ),
          WidgetbookUseCase.child(
            name: 'Multi-option forum poll card',
            child: _Frame(
              child: AppPollCard(
                categoryLabel: 'Campus Life',
                authorLabel: 'Student Council',
                dateLabel: '2h ago',
                questionTitle: 'Which workshop should open the Annual Fest?',
                body: 'Vote closes Friday at 5:00 PM.',
                selectedOptionId: 'opt-1',
                commentCount: 18,
                showModerationActions: true,
                onVote: (_) {},
                onOpenComments: _noop,
                onToggleFavorite: (_) {},
                onFlag: _noop,
                onApproveModeration: _noop,
                onHideModeration: _noop,
                options: const [
                  AppPollOptionItem(
                    id: 'opt-1',
                    label: 'Solar Robotics Sprint',
                    voteCount: 64,
                    percentage: 53.3,
                  ),
                  AppPollOptionItem(
                    id: 'opt-2',
                    label: ' Theatre & Improv Lab',
                    voteCount: 36,
                    percentage: 30,
                  ),
                  AppPollOptionItem(
                    id: 'opt-3',
                    label: ' Botanical Sketch Walk',
                    voteCount: 20,
                    percentage: 16.7,
                  ),
                ],
              ),
            ),
          ),
        ],
      ),
    ],
  );
}

class _Frame extends StatelessWidget {
  const _Frame({required this.child});

  final Widget child;

  @override
  Widget build(BuildContext context) => Center(
    child: ConstrainedBox(
      constraints: const BoxConstraints(maxWidth: 420),
      child: Padding(padding: const EdgeInsets.all(16), child: child),
    ),
  );
}

void _noop() {}

String? _requiredName(String? value) =>
    value == null || value.trim().isEmpty ? 'Enter a school name.' : null;
