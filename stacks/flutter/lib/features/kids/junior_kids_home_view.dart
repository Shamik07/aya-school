import 'dart:async';
import 'dart:math';

import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:url_launcher/url_launcher.dart';

import '../../app/routes.dart';
import '../../core/api/api_exception.dart';
import '../../core/auth/auth_api.dart';
import '../../core/auth/session.dart';
import '../../core/diagnostics/diagnostics.dart';
import '../../core/ops/ops_api.dart';
import '../../core/ops/ops_models.dart';
import '../context/context_switcher_sheet.dart';

/// Junior Kids Visual OS (`B0-3`, `bucket-00-shells-auth-kids.md` §3.4).
///
/// - Locked to sunlit `AppTheme.kidsLight()` (`#FFFBF5` cream canvas, `Nunito`).
/// - Crisp offline `AppKidsIllustration` vector artwork + `AyaKidsPalette` pastels.
/// - Zero consumer Gemini API / zero child camera biometrics / zero background GPS.
/// - Zero `?? 1` tenant fallbacks and zero `FittedBox(fit: BoxFit.fill)`.
/// - Grown-Up Gate (math check or 4-digit Parent PIN) required before
///   `Switch`, `Exit`, or non-guardian external links.
class JuniorKidsHomeView extends StatefulWidget {
  const JuniorKidsHomeView({
    required this.authApi,
    required this.opsApi,
    this.diagnostics = const NoopDiagnostics(),
    this.onContextChanged,
    this.onOpenDemoPicker,
    this.isBlocked = false,
    this.chatActive,
    this.parentPin,
    super.key,
  });

  final AuthApi authApi;
  final OpsApi opsApi;
  final Diagnostics diagnostics;
  final VoidCallback? onContextChanged;
  final VoidCallback? onOpenDemoPicker;
  final bool isBlocked;
  final int? chatActive;
  final String? parentPin;

  @override
  State<JuniorKidsHomeView> createState() => _JuniorKidsHomeViewState();
}

class _JuniorKidsHomeViewState extends State<JuniorKidsHomeView> {
  String? _sessionParentPin;

  String? get _effectivePin {
    final pin = (widget.parentPin ?? _sessionParentPin)?.trim() ?? '';
    return RegExp(r'^\d{4}$').hasMatch(pin) ? pin : null;
  }

  @override
  Widget build(BuildContext context) {
    final kidsTheme = AppTheme.kidsLight();
    return Theme(
      data: kidsTheme,
      child: Builder(builder: (context) => _buildKidsScaffold(context)),
    );
  }

  Widget _buildKidsScaffold(BuildContext context) {
    final session = widget.authApi.currentSession;
    if (widget.isBlocked) {
      final reason = session?.resolvedBlockedMessage?.trim();
      final contact = session?.resolvedSchoolContact?.trim();
      final blockedMsg = [
        if (reason != null && reason.isNotEmpty)
          reason
        else
          'Ask a parent or teacher to help unlock this account or sign in again.',
        if (contact != null && contact.isNotEmpty) 'School contact: $contact',
      ].join('\n\n');
      return Scaffold(
        body: AyaSystemGuardCard(
          kind: AyaSystemGuardKind.blocked,
          title: 'Paused for now',
          message: blockedMsg,
          primaryLabel: 'Switch Account',
          onPrimary: () => unawaited(_handleSwitch(context)),
          secondaryLabel: 'Sign Out',
          onSecondary: () => unawaited(_handleExit(context)),
        ),
      );
    }

    final kidName =
        session?.activeStudentName ?? session?.user.name ?? 'Explorer';
    final schoolName = session?.activeSchoolName ?? 'Aya';
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final surfaces = AppTheme.surfaceOf(context);

    final primaryTiles = <_KidsTileSpec>[
      _KidsTileSpec(
        title: 'Videos',
        subtitle: 'Stories & lessons',
        icon: Icons.ondemand_video_outlined,
        illustrationKind: AppKidsIllustrationKind.videos,
        assetName: 'videos',
        palette: AppKidsTilePalette.peach,
        tone: AppKidsTileTone.primary,
        onTap: () => _openMediaSheet(context, 'Videos', 'video'),
      ),
      _KidsTileSpec(
        title: 'Games',
        subtitle: 'Puzzles & counting',
        icon: Icons.videogame_asset_outlined,
        illustrationKind: AppKidsIllustrationKind.games,
        assetName: 'games',
        palette: AppKidsTilePalette.mint,
        tone: AppKidsTileTone.secondary,
        onTap: () => _openMediaSheet(context, 'Games', 'game'),
      ),
      _KidsTileSpec(
        title: 'Books',
        subtitle: 'Picture stories',
        icon: Icons.auto_stories_outlined,
        illustrationKind: AppKidsIllustrationKind.books,
        assetName: 'books',
        palette: AppKidsTilePalette.sky,
        tone: AppKidsTileTone.tertiary,
        onTap: () => _openMediaSheet(context, 'Books', 'book'),
      ),
      _KidsTileSpec(
        title: 'Apps',
        subtitle: 'Phonics boards',
        icon: Icons.apps_outlined,
        illustrationKind: AppKidsIllustrationKind.apps,
        assetName: 'apps',
        palette: AppKidsTilePalette.sun,
        tone: AppKidsTileTone.primary,
        onTap: () => _openMediaSheet(context, 'Apps', 'app'),
      ),
      _KidsTileSpec(
        title: 'Friends',
        subtitle: 'My classmates',
        icon: Icons.sentiment_satisfied_alt_outlined,
        illustrationKind: AppKidsIllustrationKind.friends,
        assetName: 'friends',
        palette: AppKidsTilePalette.berry,
        tone: AppKidsTileTone.secondary,
        onTap: () => _openFriendsSheet(context),
      ),
      _KidsTileSpec(
        title: 'Teachers',
        subtitle: 'My educators',
        icon: Icons.co_present_outlined,
        illustrationKind: AppKidsIllustrationKind.teachers,
        assetName: 'teachers',
        palette: AppKidsTilePalette.sky,
        tone: AppKidsTileTone.tertiary,
        onTap:
            () => _openPeopleSheet(
              context,
              title: 'My Teachers',
              role: 'teacher',
            ),
      ),
      _KidsTileSpec(
        title: 'Mom',
        subtitle: 'Call Mom safely',
        badge: 'Call',
        icon: Icons.favorite_border,
        illustrationKind: AppKidsIllustrationKind.mom,
        assetName: 'mom',
        palette: AppKidsTilePalette.peach,
        tone: AppKidsTileTone.primary,
        onTap:
            () => _openGuardianCallSheet(
              context,
              guardianLabel: 'Mom',
              verifiedPhone: _resolveVerifiedGuardianPhone(isPrimary: true),
            ),
      ),
      _KidsTileSpec(
        title: 'Dad',
        subtitle: 'Call Dad safely',
        badge: 'Call',
        icon: Icons.family_restroom_outlined,
        illustrationKind: AppKidsIllustrationKind.dad,
        assetName: 'dad',
        palette: AppKidsTilePalette.mint,
        tone: AppKidsTileTone.secondary,
        onTap:
            () => _openGuardianCallSheet(
              context,
              guardianLabel: 'Dad',
              verifiedPhone: _resolveVerifiedGuardianPhone(isPrimary: false),
            ),
      ),
    ];

    final allWideTiles = <_KidsTileSpec>[
      ...primaryTiles,
      _KidsTileSpec(
        title: 'Badges',
        subtitle: 'Stars & awards',
        icon: Icons.emoji_events_outlined,
        illustrationKind: AppKidsIllustrationKind.badges,
        assetName: 'badges',
        palette: AppKidsTilePalette.sun,
        tone: AppKidsTileTone.tertiary,
        onTap: () => _openAchievementsSheet(context),
      ),
      _KidsTileSpec(
        title: 'Photos',
        subtitle: 'Class gallery',
        icon: Icons.photo_library_outlined,
        illustrationKind: AppKidsIllustrationKind.photos,
        assetName: 'photos',
        palette: AppKidsTilePalette.berry,
        tone: AppKidsTileTone.primary,
        onTap: () => _openPhotosSheet(context),
      ),
    ];

    return Scaffold(
      appBar: AppBar(
        backgroundColor: scheme.surfaceContainerLow,
        surfaceTintColor: Colors.transparent,
        shape: Border(bottom: BorderSide(color: surfaces.cardBorder)),
        title: Row(
          children: [
            const AyaBrandMark(size: 28),
            const SizedBox(width: 10),
            Expanded(
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(
                    'Hi, $kidName!',
                    maxLines: 1,
                    overflow: TextOverflow.ellipsis,
                  ),
                  Text(
                    schoolName,
                    style: theme.textTheme.bodySmall?.copyWith(
                      color: scheme.onSurfaceVariant,
                    ),
                    maxLines: 1,
                    overflow: TextOverflow.ellipsis,
                  ),
                ],
              ),
            ),
          ],
        ),
        actions: [
          Padding(
            padding: const EdgeInsets.only(right: 12),
            child: OutlinedButton.icon(
              style: OutlinedButton.styleFrom(
                minimumSize: const Size(0, 48),
                padding: const EdgeInsets.symmetric(horizontal: 14),
                side: BorderSide(color: surfaces.cardBorder, width: 1.5),
                shape: RoundedRectangleBorder(
                  borderRadius: BorderRadius.circular(999),
                ),
                foregroundColor: AyaKidsPalette.primaryInk,
                backgroundColor: surfaces.card,
              ),
              onPressed: () => _openGrownUpMenu(context),
              icon: const Icon(Icons.lock_outline, size: 16),
              label: const Text(
                'Grown-Ups',
                style: TextStyle(fontWeight: FontWeight.w700, fontSize: 13),
              ),
            ),
          ),
        ],
      ),
      body: SafeArea(
        child: LayoutBuilder(
          builder: (context, constraints) {
            final tier = AyaBreakpoints.tierFor(constraints.maxWidth);
            final isCompact = tier == AyaViewportTier.compact;
            final maxW = tier == AyaViewportTier.expanded ? 1080.0 : 960.0;

            if (!isCompact) {
              final columns = constraints.maxWidth >= 1040 ? 5 : 3;
              return Align(
                alignment: Alignment.topCenter,
                child: ConstrainedBox(
                  constraints: BoxConstraints(maxWidth: maxW),
                  child: ListView(
                    padding: const EdgeInsets.all(24),
                    children: [
                      const _TodayAtSchoolStrip(),
                      const SizedBox(height: 24),
                      GridView.builder(
                        shrinkWrap: true,
                        physics: const NeverScrollableScrollPhysics(),
                        gridDelegate: SliverGridDelegateWithFixedCrossAxisCount(
                          crossAxisCount: columns,
                          mainAxisSpacing: 18,
                          crossAxisSpacing: 18,
                          mainAxisExtent: 224,
                        ),
                        itemCount: allWideTiles.length,
                        itemBuilder: (context, index) {
                          final spec = allWideTiles[index];
                          return _StorybookDealIn(
                            index: index,
                            child: _buildTileCard(spec),
                          );
                        },
                      ),
                    ],
                  ),
                ),
              );
            }

            // Mobile Compact (<600px): Today at School strip + My Stars & Albums + 2×4 primary grid
            return ListView(
              padding: const EdgeInsets.fromLTRB(16, 12, 16, 16),
              children: [
                const _TodayAtSchoolStrip(compact: true),
                const SizedBox(height: 12),
                Text(
                  'My Stars & Albums',
                  style: theme.textTheme.titleSmall?.copyWith(
                    fontWeight: FontWeight.w700,
                  ),
                ),
                const SizedBox(height: 6),
                Wrap(
                  spacing: 8,
                  runSpacing: 8,
                  children: [
                    ActionChip(
                      avatar: const Icon(Icons.emoji_events_rounded, size: 18),
                      label: const Text('Badges & Stars'),
                      onPressed: () => _openAchievementsSheet(context),
                    ),
                    ActionChip(
                      avatar: const Icon(Icons.photo_library_rounded, size: 18),
                      label: const Text('Class Photos'),
                      onPressed: () => _openPhotosSheet(context),
                    ),
                  ],
                ),
                const SizedBox(height: 12),
                GridView.builder(
                  shrinkWrap: true,
                  physics: const NeverScrollableScrollPhysics(),
                  gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(
                    crossAxisCount: 2,
                    mainAxisSpacing: 12,
                    crossAxisSpacing: 12,
                    mainAxisExtent: 184,
                  ),
                  itemCount: primaryTiles.length,
                  itemBuilder: (context, index) {
                    return _StorybookDealIn(
                      index: index,
                      child: _buildTileCard(primaryTiles[index]),
                    );
                  },
                ),
                const SizedBox(height: 16),
              ],
            );
          },
        ),
      ),
    );
  }

  Widget _buildTileCard(_KidsTileSpec spec) {
    final paletteColors = AyaKidsPalette.tokensFor(spec.palette);
    final Widget art =
        spec.assetName != null
            ? Image.asset(
              'assets/kids/${spec.assetName}.png',
              package: 'aya_ui',
              fit: BoxFit.contain,
              errorBuilder:
                  (_, _, _) => AppKidsIllustration(
                    kind: spec.illustrationKind,
                    size: 72,
                    accentColor: paletteColors.ink,
                  ),
            )
            : AppKidsIllustration(
              kind: spec.illustrationKind,
              size: 72,
              accentColor: paletteColors.ink,
            );
    return AppKidsTileCard(
      key: ValueKey<String>('kids-tile-${spec.title}'),
      title: spec.title,
      subtitle: spec.subtitle,
      badgeLabel: spec.badge,
      icon: spec.icon,
      tone: spec.tone,
      palette: spec.palette,
      illustration: art,
      minHeight: 112,
      onTap: spec.onTap,
    );
  }

  /// Resolves student-scoped verified guardian phone numbers (`B0-3`).
  ///
  /// Requires matching `schoolId` AND `studentId`, and strictly sanitizes to
  /// `^[+]?[0-9]{7,15}$` so `0`, `1`, or `2` phone slots resolve cleanly.
  String? _resolveVerifiedGuardianPhone({required bool isPrimary}) {
    final session = widget.authApi.currentSession;
    if (session == null) return null;
    final activeSchoolId = session.activeContext.schoolId;
    final activeStudentId = session.activeContext.studentId;
    if (activeSchoolId == null ||
        activeSchoolId <= 0 ||
        activeStudentId == null ||
        activeStudentId <= 0) {
      return null;
    }

    ChildSummary? matchedChild;
    for (final child in session.linkedChildren) {
      if (child.studentId == activeStudentId &&
          (child.schoolId == activeSchoolId || child.schoolId == 0)) {
        matchedChild = child;
        break;
      }
    }
    if (matchedChild == null) return null;

    final candidate =
        isPrimary
            ? matchedChild.guardianOnePhone
            : matchedChild.guardianTwoPhone;
    final compact = (candidate ?? '').trim().replaceAll(
      RegExp(r'[\s\-().]+'),
      '',
    );
    if (compact.isEmpty) return null;
    if (!RegExp(r'^\+?[0-9]{7,15}$').hasMatch(compact)) return null;
    if (RegExp(r'^\+?910{7,}$').hasMatch(compact)) return null;
    return compact;
  }

  /// Grown-Up Gate challenge (randomized multiplication or 4-digit Parent PIN)
  /// required before Switch, Exit, or external handoffs.
  Future<bool> _verifyGrownUpGate(
    BuildContext context,
    String actionLabel,
  ) async {
    final rng = Random.secure();
    final a = rng.nextInt(6) + 4; // 4..9
    final b = rng.nextInt(5) + 3; // 3..7
    final expected = a * b;

    final result = await showDialog<bool>(
      context: context,
      barrierDismissible: true,
      builder:
          (dialogCtx) => _GrownUpGateDialog(
            a: a,
            b: b,
            expected: expected,
            actionLabel: actionLabel,
            configuredPin: _effectivePin,
          ),
    );
    return result == true;
  }

  Future<void> _openGrownUpMenu(BuildContext context) async {
    final unlocked = await _verifyGrownUpGate(
      context,
      'open Grown-Up controls',
    );
    if (!unlocked || !context.mounted) return;
    await AppAdaptiveSheet.show<void>(
      context: context,
      title: 'Grown-Up Controls',
      subtitle: 'Parent or teacher actions',
      builder: (sheetCtx) {
        return Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            ListTile(
              leading: const Icon(Icons.swap_horiz),
              title: const Text('Switch Account or Role'),
              onTap: () {
                Navigator.of(sheetCtx).pop();
                unawaited(_performSwitch(context));
              },
            ),
            if (widget.onOpenDemoPicker != null)
              ListTile(
                leading: const Icon(Icons.explore_outlined),
                title: const Text('Switch Sample Account (Demo)'),
                subtitle: const Text(
                  'Jump to Principal, Teacher, or Parent demo',
                ),
                onTap: () {
                  Navigator.of(sheetCtx).pop();
                  widget.onOpenDemoPicker!();
                },
              ),
            ListTile(
              leading: const Icon(Icons.pin_outlined),
              title: Text(
                _effectivePin == null
                    ? 'Set 4-Digit Parent PIN'
                    : 'Change 4-Digit Parent PIN',
              ),
              onTap: () {
                Navigator.of(sheetCtx).pop();
                unawaited(_openPinSetupDialog(context));
              },
            ),
            ListTile(
              leading: const Icon(Icons.logout),
              title: const Text('Sign Out Safely'),
              onTap: () {
                Navigator.of(sheetCtx).pop();
                unawaited(_performExit(context));
              },
            ),
          ],
        );
      },
    );
  }

  Future<void> _openPinSetupDialog(BuildContext context) async {
    final pinCtrl = TextEditingController();
    String? error;
    final saved = await showDialog<String>(
      context: context,
      builder:
          (dialogCtx) => StatefulBuilder(
            builder:
                (ctx, setDialogState) => AlertDialog(
                  title: const Text('Set 4-Digit Parent PIN'),
                  content: TextField(
                    controller: pinCtrl,
                    keyboardType: TextInputType.number,
                    maxLength: 4,
                    obscureText: true,
                    decoration: InputDecoration(
                      labelText: '4-digit PIN',
                      errorText: error,
                    ),
                  ),
                  actions: [
                    TextButton(
                      onPressed: () => Navigator.of(dialogCtx).pop(),
                      child: const Text('Cancel'),
                    ),
                    FilledButton(
                      onPressed: () {
                        final val = pinCtrl.text.trim();
                        if (!RegExp(r'^\d{4}$').hasMatch(val)) {
                          setDialogState(() => error = 'Enter 4 digits');
                          return;
                        }
                        Navigator.of(dialogCtx).pop(val);
                      },
                      child: const Text('Save PIN'),
                    ),
                  ],
                ),
          ),
    );
    pinCtrl.dispose();
    if (saved != null && context.mounted) {
      setState(() => _sessionParentPin = saved);
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(
          content: Text('4-digit Parent PIN saved for this session.'),
        ),
      );
    }
  }

  static bool _isKidSafeLibraryItem(LibraryItem item) {
    final haystack =
        '${item.title} ${item.description} ${item.subjectTitle}'.toLowerCase();
    const upperGradeTerms = <String>[
      'fraction',
      'equivalent',
      'decimal',
      'algebra',
      'quadratic',
      'trigonometry',
      'percentage',
      'ratio',
      'grade 4',
      'grade 5',
      'grade 6',
      'grade 7',
      'grade 8',
      'grade 9',
      'grade 10',
      'grade 11',
      'grade 12',
    ];
    return !upperGradeTerms.any(haystack.contains);
  }

  Future<void> _openMediaSheet(
    BuildContext context,
    String label,
    String mediaType,
  ) async {
    List<LibraryItem> items = const [];
    String? errorMessage;
    try {
      final fetched = await widget.opsApi.listLibrary(type: mediaType);
      items = fetched.where(_isKidSafeLibraryItem).toList(growable: false);
      widget.diagnostics.record(DiagnosticEvent.opsReadSucceeded);
    } catch (error, stack) {
      widget.diagnostics.recordError(
        DiagnosticEvent.opsReadFailed,
        error,
        stack,
      );
      errorMessage = 'Could not load $label right now. Try again in a moment.';
    }
    if (!context.mounted) return;
    await AppAdaptiveSheet.show<void>(
      context: context,
      title: 'Young Kids $label',
      subtitle: 'Kid-safe school activities',
      builder: (sheetContext) {
        if (errorMessage != null) {
          return AppErrorState(
            title: '$label unavailable',
            message: errorMessage,
          );
        }
        if (items.isEmpty) {
          return AppEmptyState(
            title: 'No $label posted yet',
            message: 'Your teacher will add new $label activities soon.',
            icon: Icons.auto_awesome_outlined,
          );
        }
        return Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            for (final item in items) ...[
              Card(
                child: ListTile(
                  leading: const Icon(Icons.play_circle_outline),
                  title: Text(item.title),
                  subtitle: Text(item.description),
                  trailing: AppStatusBadge(
                    label:
                        item.subjectTitle.isNotEmpty
                            ? item.subjectTitle
                            : item.type.toUpperCase(),
                    tone: AppStatusTone.primary,
                  ),
                  onTap: () {
                    Navigator.of(sheetContext).pop();
                    ScaffoldMessenger.of(context).showSnackBar(
                      SnackBar(content: Text('Opening "${item.title}"')),
                    );
                  },
                ),
              ),
              const SizedBox(height: 8),
            ],
          ],
        );
      },
    );
  }

  Future<bool> _isFriendsChatEnabled() async {
    if (widget.chatActive != null) {
      return widget.chatActive! > 0;
    }
    try {
      final settings = await widget.opsApi.getSettings();
      for (final setting in settings) {
        final key = setting.typeId.toLowerCase();
        if (key.contains('chat_active') ||
            key.contains('friends_chat') ||
            key.contains('scrapbook')) {
          return setting.isOn;
        }
      }
    } catch (_) {
      // Settings are optional for Kids; fall through to school directory policy.
    }
    return true;
  }

  Future<void> _openFriendsSheet(BuildContext context) async {
    final enabled = await _isFriendsChatEnabled();
    if (!context.mounted) return;
    if (!enabled) {
      await AppAdaptiveSheet.show<void>(
        context: context,
        title: 'My Class Friends',
        subtitle: 'My classroom community',
        builder:
            (_) => const AppEmptyState(
              title: 'Class friends chat is paused',
              message: 'Class friends chat is paused by your school.',
              icon: Icons.chat_bubble_outline,
            ),
      );
      return;
    }
    await _openPeopleSheet(
      context,
      title: 'My Class Friends',
      role: 'student',
      isFriendsGate: true,
    );
  }

  Future<void> _openPeopleSheet(
    BuildContext context, {
    required String title,
    required String role,
    bool isFriendsGate = false,
  }) async {
    final schoolId = widget.authApi.currentSession?.activeContext.schoolId;
    if (schoolId == null || schoolId <= 0) {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(
          content: Text('No school is connected right now. Ask a grown-up.'),
        ),
      );
      return;
    }
    List<SchoolUserDirectoryItem> people = const [];
    String? errorMessage;
    var pausedByPolicy = false;
    try {
      people = await widget.opsApi.getSchoolUsers(schoolId, role: role);
      widget.diagnostics.record(DiagnosticEvent.opsReadSucceeded);
    } on ApiException catch (err) {
      if (isFriendsGate && err.statusCode == 403) {
        pausedByPolicy = true;
      } else {
        errorMessage = 'Could not load $title right now.';
      }
    } catch (error, stack) {
      widget.diagnostics.recordError(
        DiagnosticEvent.opsReadFailed,
        error,
        stack,
      );
      errorMessage = 'Could not load $title right now.';
    }
    if (!context.mounted) return;
    await AppAdaptiveSheet.show<void>(
      context: context,
      title: title,
      subtitle: 'My classroom community',
      builder: (_) {
        if (pausedByPolicy) {
          return const AppEmptyState(
            title: 'Class friends chat is paused',
            message: 'Class friends chat is paused by your school.',
            icon: Icons.chat_bubble_outline,
          );
        }
        if (errorMessage != null) {
          return AppErrorState(
            title: '$title unavailable',
            message: errorMessage,
          );
        }
        if (people.isEmpty) {
          return AppEmptyState(
            title: 'No entries yet',
            message: '$title will appear once your class roster is published.',
            icon: Icons.people_outline,
          );
        }
        return Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            for (final person in people) ...[
              Card(
                child: ListTile(
                  leading: AppRoleAvatar(
                    name: person.fullName,
                    roleKey: person.role,
                    subRole: person.subRole,
                  ),
                  title: Text(person.fullName),
                  subtitle: Text(
                    person.jobTitle ??
                        (person.rollNumber != null
                            ? 'Classmate • Roll ${person.rollNumber}'
                            : 'Class Member'),
                  ),
                ),
              ),
              const SizedBox(height: 8),
            ],
          ],
        );
      },
    );
  }

  Future<void> _openGuardianCallSheet(
    BuildContext context, {
    required String guardianLabel,
    String? verifiedPhone,
  }) async {
    final cleanDigits = (verifiedPhone ?? '').replaceAll(RegExp(r'[^0-9]'), '');
    final hasVerifiedPhone =
        verifiedPhone != null &&
        verifiedPhone.trim().isNotEmpty &&
        cleanDigits.isNotEmpty;

    await AppAdaptiveSheet.show<void>(
      context: context,
      title: 'Call $guardianLabel?',
      subtitle:
          hasVerifiedPhone
              ? 'Verified family contact'
              : 'Demo contact • +91 ••••• 43210 (masked)',
      builder: (sheetCtx) {
        final sheetTheme = Theme.of(sheetCtx);
        return Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            if (!hasVerifiedPhone) ...[
              DecoratedBox(
                decoration: BoxDecoration(
                  color: sheetTheme.colorScheme.surfaceContainerLow,
                  borderRadius: BorderRadius.circular(12),
                  border: Border.all(
                    color: sheetTheme.colorScheme.outlineVariant,
                  ),
                ),
                child: Padding(
                  padding: const EdgeInsets.all(12),
                  child: Text(
                    'Demo mode masks family phone numbers (+91 ••••• 43210). In a live school, your grown-up\'s verified number appears here for one-tap calling.',
                    style: sheetTheme.textTheme.bodySmall?.copyWith(
                      color: sheetTheme.colorScheme.onSurfaceVariant,
                    ),
                  ),
                ),
              ),
              const SizedBox(height: 12),
            ] else ...[
              AppButton(
                label: 'Call $guardianLabel',
                icon: Icons.call_outlined,
                expand: true,
                onPressed: () async {
                  Navigator.of(sheetCtx).pop();
                  await _launchSafeUri(
                    context,
                    Uri.parse('tel:$verifiedPhone'),
                    fallbackMessage: 'Calling $guardianLabel...',
                  );
                },
              ),
              const SizedBox(height: 12),
              AppButton(
                label: 'WhatsApp $guardianLabel',
                icon: Icons.chat_bubble_outline,
                variant: AppButtonVariant.outlined,
                expand: true,
                onPressed: () async {
                  Navigator.of(sheetCtx).pop();
                  final ok = await _verifyGrownUpGate(
                    context,
                    'open WhatsApp for $guardianLabel',
                  );
                  if (!ok || !context.mounted) return;
                  await _launchSafeUri(
                    context,
                    Uri.parse('https://wa.me/$cleanDigits'),
                    fallbackMessage: 'Opening WhatsApp for $guardianLabel...',
                  );
                },
              ),
            ],
          ],
        );
      },
    );
  }

  Future<void> _launchSafeUri(
    BuildContext context,
    Uri uri, {
    required String fallbackMessage,
  }) async {
    var launched = false;
    try {
      launched = await launchUrl(uri, mode: LaunchMode.externalApplication);
    } catch (_) {
      launched = false;
    }
    if (!launched && context.mounted) {
      ScaffoldMessenger.of(
        context,
      ).showSnackBar(SnackBar(content: Text(fallbackMessage)));
    }
  }

  Future<void> _openAchievementsSheet(BuildContext context) async {
    List<AchievementItem> achievements = const [];
    String? errorMessage;
    try {
      achievements = await widget.opsApi.listAchievements();
      widget.diagnostics.record(DiagnosticEvent.opsReadSucceeded);
    } catch (error, stack) {
      widget.diagnostics.recordError(
        DiagnosticEvent.opsReadFailed,
        error,
        stack,
      );
      errorMessage = 'Could not load stars right now.';
    }
    if (!context.mounted) return;
    await AppAdaptiveSheet.show<void>(
      context: context,
      title: 'My Stars & Badges',
      subtitle: 'Keep up the awesome learning!',
      builder: (_) {
        if (errorMessage != null) {
          return AppErrorState(
            title: 'Stars unavailable',
            message: errorMessage,
          );
        }
        if (achievements.isEmpty) {
          return const AppEmptyState(
            title: 'Your first star is waiting!',
            message: 'Complete class activities to earn shiny stars.',
            icon: Icons.star_border,
          );
        }
        return Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            for (final badge in achievements) ...[
              Card(
                child: ListTile(
                  leading: const Icon(Icons.stars_outlined),
                  title: Text(badge.title),
                  subtitle: Text(badge.description),
                  trailing: AppStatusBadge(
                    label: '+${badge.points} ★',
                    tone: AppStatusTone.primary,
                  ),
                ),
              ),
              const SizedBox(height: 8),
            ],
          ],
        );
      },
    );
  }

  Future<void> _openPhotosSheet(BuildContext context) async {
    final schoolId = widget.authApi.currentSession?.activeContext.schoolId;
    if (schoolId == null || schoolId <= 0) {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(
          content: Text('No school is connected right now. Ask a grown-up.'),
        ),
      );
      return;
    }
    SchoolStructure? structure;
    try {
      structure = await widget.opsApi.getSchoolStructure(schoolId);
    } catch (error, stack) {
      widget.diagnostics.recordError(
        DiagnosticEvent.opsReadFailed,
        error,
        stack,
      );
      structure = null;
    }
    if (!context.mounted) return;
    final divisions = <StructureDivision>[
      if (structure != null)
        for (final cls in structure.classes) ...cls.divisions,
    ];
    await AppAdaptiveSheet.show<void>(
      context: context,
      title: 'Class Photo Albums',
      subtitle: 'Memories from our classroom & activity days',
      builder: (_) {
        if (divisions.isEmpty) {
          return const AppEmptyState(
            title: 'No class albums yet',
            message: 'Your teacher will post class photos here.',
            icon: Icons.photo_library_outlined,
          );
        }
        return Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            for (final div in divisions) ...[
              Card(
                child: ListTile(
                  leading: const Icon(Icons.photo_album_outlined),
                  title: Text('Division ${div.divName} Memories'),
                  subtitle: Text(
                    div.classTeacherName != null
                        ? 'Curated by ${div.classTeacherName}'
                        : 'Class gallery',
                  ),
                ),
              ),
              const SizedBox(height: 8),
            ],
          ],
        );
      },
    );
  }

  Future<void> _handleSwitch(BuildContext context) async {
    final unlocked = await _verifyGrownUpGate(context, 'switch accounts');
    if (!unlocked || !context.mounted) return;
    await _performSwitch(context);
  }

  Future<void> _performSwitch(BuildContext context) async {
    final changed = await ContextSwitcherDialog.show(
      context,
      authApi: widget.authApi,
      opsApi: widget.opsApi,
      diagnostics: widget.diagnostics,
    );
    if (changed == true) {
      widget.onContextChanged?.call();
    }
  }

  Future<void> _handleExit(BuildContext context) async {
    final unlocked = await _verifyGrownUpGate(context, 'sign out');
    if (!unlocked || !context.mounted) return;
    await _performExit(context);
  }

  Future<void> _performExit(BuildContext context) async {
    try {
      try {
        await widget.authApi.signOut();
        widget.diagnostics.record(DiagnosticEvent.authSignOutSucceeded);
      } catch (error, stack) {
        widget.diagnostics.recordError(
          DiagnosticEvent.authSignOutFailed,
          error,
          stack,
        );
      }
    } finally {
      if (context.mounted) {
        unawaited(
          Navigator.of(
            context,
          ).pushNamedAndRemoveUntil(AppRoutes.signIn, (_) => false),
        );
      }
    }
  }
}

class _TodayAtSchoolStrip extends StatelessWidget {
  const _TodayAtSchoolStrip({this.compact = false});

  final bool compact;

  static const _steps = <
    ({
      String label,
      IconData icon,
      AppKidsTilePalette palette,
      bool done,
      bool isNow,
    })
  >[
    (
      label: 'Circle Time',
      icon: Icons.wb_sunny_rounded,
      palette: AppKidsTilePalette.sun,
      done: true,
      isNow: false,
    ),
    (
      label: 'Art',
      icon: Icons.palette_rounded,
      palette: AppKidsTilePalette.berry,
      done: false,
      isNow: true,
    ),
    (
      label: 'Lunch',
      icon: Icons.lunch_dining_rounded,
      palette: AppKidsTilePalette.mint,
      done: false,
      isNow: false,
    ),
    (
      label: 'Home',
      icon: Icons.home_rounded,
      palette: AppKidsTilePalette.sky,
      done: false,
      isNow: false,
    ),
  ];

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final surfaces = AppTheme.surfaceOf(context);
    return DecoratedBox(
      decoration: BoxDecoration(
        color: theme.colorScheme.surfaceContainerLow,
        borderRadius: BorderRadius.circular(compact ? 18 : 22),
        border: Border.all(color: surfaces.cardBorder, width: 1.5),
        boxShadow: [
          BoxShadow(
            color: surfaces.cardBorder,
            offset: const Offset(0, 3),
            blurRadius: 0,
          ),
        ],
      ),
      child: Padding(
        padding: EdgeInsets.symmetric(
          horizontal: compact ? 12 : 20,
          vertical: compact ? 12 : 14,
        ),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Row(
              children: [
                Text(
                  'Today at School',
                  style: (compact
                          ? theme.textTheme.labelLarge
                          : theme.textTheme.titleSmall)
                      ?.copyWith(
                        fontWeight: FontWeight.w800,
                        color: AyaKidsPalette.primaryInk,
                      ),
                ),
                const Spacer(),
                Container(
                  padding: const EdgeInsets.symmetric(
                    horizontal: 8,
                    vertical: 2,
                  ),
                  decoration: BoxDecoration(
                    color:
                        AyaKidsPalette.tokensFor(
                          AppKidsTilePalette.berry,
                        ).wellBackground,
                    borderRadius: BorderRadius.circular(999),
                  ),
                  child: Text(
                    'Now: Art',
                    style: theme.textTheme.labelSmall?.copyWith(
                      fontFamily: 'Nunito',
                      package: 'aya_ui',
                      color:
                          AyaKidsPalette.tokensFor(
                            AppKidsTilePalette.berry,
                          ).ink,
                      fontWeight: FontWeight.w800,
                    ),
                  ),
                ),
              ],
            ),
            SizedBox(height: compact ? 10 : 12),
            if (compact)
              Row(
                children: [
                  for (var i = 0; i < _steps.length; i++) ...[
                    Expanded(
                      child: _CompactJourneyStep(
                        label: _steps[i].label,
                        icon: _steps[i].icon,
                        palette: _steps[i].palette,
                        done: _steps[i].done,
                        isNow: _steps[i].isNow,
                      ),
                    ),
                    if (i < _steps.length - 1)
                      Padding(
                        padding: const EdgeInsets.only(bottom: 18),
                        child: Icon(
                          Icons.chevron_right_rounded,
                          size: 16,
                          color: surfaces.mutedInk,
                        ),
                      ),
                  ],
                ],
              )
            else
              Row(
                children: [
                  for (var i = 0; i < _steps.length; i++) ...[
                    Expanded(
                      child: _WideJourneyStep(
                        label: _steps[i].label,
                        icon: _steps[i].icon,
                        palette: _steps[i].palette,
                        done: _steps[i].done,
                        isNow: _steps[i].isNow,
                      ),
                    ),
                    if (i < _steps.length - 1)
                      Padding(
                        padding: const EdgeInsets.symmetric(horizontal: 8),
                        child: Icon(
                          Icons.arrow_forward_rounded,
                          size: 18,
                          color: surfaces.mutedInk,
                        ),
                      ),
                  ],
                ],
              ),
          ],
        ),
      ),
    );
  }
}

class _CompactJourneyStep extends StatelessWidget {
  const _CompactJourneyStep({
    required this.label,
    required this.icon,
    required this.palette,
    required this.done,
    required this.isNow,
  });

  final String label;
  final IconData icon;
  final AppKidsTilePalette palette;
  final bool done;
  final bool isNow;

  @override
  Widget build(BuildContext context) {
    final colors = AyaKidsPalette.tokensFor(palette);
    final statusLabel =
        isNow
            ? '$label, happening now'
            : done
            ? '$label, done'
            : '$label, upcoming';
    return Semantics(
      label: statusLabel,
      child: ExcludeSemantics(
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            _ActiveStepBeacon(
              active: isNow,
              ringColor: colors.ink,
              shape: BoxShape.circle,
              child: Container(
                width: 40,
                height: 40,
                decoration: BoxDecoration(
                  color: colors.cardBackground,
                  shape: BoxShape.circle,
                  border: Border.all(
                    color: isNow ? colors.ink : colors.border,
                    width: isNow ? 2.5 : 1.5,
                  ),
                  boxShadow:
                      isNow
                          ? [
                            BoxShadow(
                              color: colors.border,
                              blurRadius: 8,
                              spreadRadius: 1,
                            ),
                          ]
                          : null,
                ),
                child: Icon(
                  done ? Icons.check_rounded : icon,
                  size: 20,
                  color: colors.ink,
                ),
              ),
            ),
            const SizedBox(height: 5),
            Text(
              label,
              style: Theme.of(context).textTheme.labelSmall?.copyWith(
                fontFamily: 'Nunito',
                package: 'aya_ui',
                fontSize: 11,
                fontWeight: isNow ? FontWeight.w800 : FontWeight.w700,
                color: isNow ? colors.ink : AyaKidsPalette.secondaryInk,
              ),
              maxLines: 1,
              overflow: TextOverflow.ellipsis,
              textAlign: TextAlign.center,
            ),
          ],
        ),
      ),
    );
  }
}

class _WideJourneyStep extends StatelessWidget {
  const _WideJourneyStep({
    required this.label,
    required this.icon,
    required this.palette,
    required this.done,
    required this.isNow,
  });

  final String label;
  final IconData icon;
  final AppKidsTilePalette palette;
  final bool done;
  final bool isNow;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final colors = AyaKidsPalette.tokensFor(palette);
    return DecoratedBox(
      decoration: BoxDecoration(
        color: colors.cardBackground,
        borderRadius: BorderRadius.circular(16),
        border: Border.all(
          color: isNow ? colors.ink : colors.border,
          width: isNow ? 2.5 : 1.5,
        ),
        boxShadow:
            isNow
                ? [
                  BoxShadow(
                    color: colors.border,
                    offset: const Offset(0, 3),
                    blurRadius: 0,
                  ),
                ]
                : null,
      ),
      child: Padding(
        padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 10),
        child: Row(
          mainAxisAlignment: MainAxisAlignment.center,
          children: [
            _ActiveStepBeacon(
              active: isNow,
              ringColor: colors.ink,
              shape: BoxShape.circle,
              child: Container(
                width: 32,
                height: 32,
                decoration: BoxDecoration(
                  color: colors.wellBackground,
                  shape: BoxShape.circle,
                ),
                child: Icon(
                  done ? Icons.check_rounded : icon,
                  size: 18,
                  color: colors.ink,
                ),
              ),
            ),
            const SizedBox(width: 8),
            Flexible(
              child: Text(
                label,
                style: theme.textTheme.labelLarge?.copyWith(
                  fontFamily: 'Nunito',
                  package: 'aya_ui',
                  fontWeight: FontWeight.w800,
                  color: AyaKidsPalette.primaryInk,
                ),
                maxLines: 1,
                overflow: TextOverflow.ellipsis,
              ),
            ),
          ],
        ),
      ),
    );
  }
}

class _ActiveStepBeacon extends StatefulWidget {
  const _ActiveStepBeacon({
    required this.active,
    required this.ringColor,
    required this.shape,
    required this.child,
  });

  final bool active;
  final Color ringColor;
  final BoxShape shape;
  final Widget child;

  @override
  State<_ActiveStepBeacon> createState() => _ActiveStepBeaconState();
}

class _ActiveStepBeaconState extends State<_ActiveStepBeacon>
    with SingleTickerProviderStateMixin {
  late final AnimationController _controller;
  bool _started = false;
  int _completedCycles = 0;

  @override
  void initState() {
    super.initState();
    _controller = AnimationController(
      vsync: this,
      duration: const Duration(milliseconds: 1400),
    )..addStatusListener(_handleStatus);
  }

  void _handleStatus(AnimationStatus status) {
    if (!mounted || !widget.active || AyaMotion.isReduced(context)) return;
    if (status == AnimationStatus.completed) {
      _controller.reverse();
    } else if (status == AnimationStatus.dismissed) {
      _completedCycles++;
      if (_completedCycles < 2) {
        _controller.forward();
      }
    }
  }

  @override
  void didChangeDependencies() {
    super.didChangeDependencies();
    _syncAnimation();
  }

  @override
  void didUpdateWidget(covariant _ActiveStepBeacon oldWidget) {
    super.didUpdateWidget(oldWidget);
    _syncAnimation();
  }

  void _syncAnimation() {
    final shouldAnimate = widget.active && !AyaMotion.isReduced(context);
    if (shouldAnimate && !_started) {
      _started = true;
      _completedCycles = 0;
      _controller.forward(from: 0);
    } else if (!shouldAnimate && _started) {
      _started = false;
      _controller.stop();
      _controller.value = 0;
    }
  }

  @override
  void dispose() {
    _controller.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    if (!widget.active || AyaMotion.isReduced(context)) {
      return widget.child;
    }
    return RepaintBoundary(
      child: AnimatedBuilder(
        animation: _controller,
        builder: (context, child) {
          final wave = sin(_controller.value * pi);
          final scale = 1.0 + (0.05 * wave);
          final ringOpacity = 0.28 * (1.0 - _controller.value);
          return Stack(
            alignment: Alignment.center,
            clipBehavior: Clip.none,
            children: [
              Positioned.fill(
                child: IgnorePointer(
                  child: Transform.scale(
                    scale: 1.0 + (0.28 * _controller.value),
                    child: DecoratedBox(
                      decoration: BoxDecoration(
                        shape: widget.shape,
                        border: Border.all(
                          color: widget.ringColor.withValues(
                            alpha: ringOpacity,
                          ),
                          width: 2,
                        ),
                      ),
                    ),
                  ),
                ),
              ),
              Transform.scale(scale: scale, child: child),
            ],
          );
        },
        child: widget.child,
      ),
    );
  }
}

class _StorybookDealIn extends StatefulWidget {
  const _StorybookDealIn({required this.index, required this.child});

  final int index;
  final Widget child;

  @override
  State<_StorybookDealIn> createState() => _StorybookDealInState();
}

class _StorybookDealInState extends State<_StorybookDealIn>
    with SingleTickerProviderStateMixin {
  late final AnimationController _controller;
  Timer? _delayTimer;
  bool _scheduled = false;

  @override
  void initState() {
    super.initState();
    _controller = AnimationController(
      vsync: this,
      duration: const Duration(milliseconds: 260),
    );
  }

  @override
  void didChangeDependencies() {
    super.didChangeDependencies();
    if (AyaMotion.isReduced(context)) {
      _delayTimer?.cancel();
      _delayTimer = null;
      _controller.stop();
      _controller.value = 1;
      _scheduled = true;
      return;
    }
    if (_scheduled) return;
    _scheduled = true;
    final delayMs = (widget.index * 35).clamp(0, 320);
    if (delayMs == 0) {
      _controller.forward();
    } else {
      _delayTimer = Timer(Duration(milliseconds: delayMs), () {
        if (!mounted || AyaMotion.isReduced(context)) return;
        _controller.forward();
      });
    }
  }

  @override
  void dispose() {
    _delayTimer?.cancel();
    _controller.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    if (AyaMotion.isReduced(context)) {
      return widget.child;
    }
    return AnimatedBuilder(
      animation: _controller,
      builder: (context, child) {
        final t = AyaMotion.decelerate.transform(_controller.value);
        return Opacity(
          opacity: t.clamp(0.0, 1.0),
          child: Transform.translate(
            offset: Offset(0, (1.0 - t) * 12),
            child: child,
          ),
        );
      },
      child: widget.child,
    );
  }
}

class _GrownUpGateDialog extends StatefulWidget {
  const _GrownUpGateDialog({
    required this.a,
    required this.b,
    required this.expected,
    required this.actionLabel,
    this.configuredPin,
  });

  final int a;
  final int b;
  final int expected;
  final String actionLabel;
  final String? configuredPin;

  @override
  State<_GrownUpGateDialog> createState() => _GrownUpGateDialogState();
}

class _GrownUpGateDialogState extends State<_GrownUpGateDialog>
    with SingleTickerProviderStateMixin {
  final TextEditingController _controller = TextEditingController();
  late final AnimationController _shakeController;
  String? _errorText;

  bool get _requirePin => widget.configuredPin != null;

  @override
  void initState() {
    super.initState();
    _shakeController = AnimationController(
      vsync: this,
      duration: const Duration(milliseconds: 340),
    );
  }

  @override
  void dispose() {
    _shakeController.dispose();
    _controller.dispose();
    super.dispose();
  }

  void _triggerErrorShake() {
    HapticFeedback.mediumImpact();
    if (!AyaMotion.isReduced(context)) {
      _shakeController.forward(from: 0);
    }
  }

  void _submit() {
    final text = _controller.text.trim();
    if (_requirePin) {
      if (text == widget.configuredPin) {
        Navigator.of(context).pop(true);
      } else {
        setState(() => _errorText = 'Incorrect 4-digit PIN');
        _triggerErrorShake();
      }
      return;
    }
    final entered = int.tryParse(text);
    if (entered == widget.expected) {
      Navigator.of(context).pop(true);
    } else {
      setState(() => _errorText = 'Try again');
      _triggerErrorShake();
    }
  }

  @override
  Widget build(BuildContext context) {
    final dialog = AlertDialog(
      title: const Row(
        children: [
          Icon(Icons.lock_outline),
          SizedBox(width: 8),
          Flexible(child: Text('Grown-Up Check')),
        ],
      ),
      content: SingleChildScrollView(
        child: Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            Text(
              _requirePin
                  ? 'Enter the 4-digit Parent PIN to ${widget.actionLabel}.'
                  : 'Ask a parent or teacher to answer this to ${widget.actionLabel}.',
              style: Theme.of(context).textTheme.bodyMedium,
            ),
            const SizedBox(height: 16),
            if (!_requirePin) ...[
              Text(
                'What is ${widget.a} × ${widget.b}?',
                style: AppTheme.dataTextStyle(
                  Theme.of(context).textTheme.titleMedium?.copyWith(
                    fontWeight: FontWeight.w700,
                  ),
                ),
              ),
              const SizedBox(height: 8),
            ],
            TextField(
              controller: _controller,
              keyboardType: TextInputType.number,
              obscureText: _requirePin,
              maxLength: _requirePin ? 4 : null,
              autofocus: true,
              decoration: InputDecoration(
                labelText: _requirePin ? '4-Digit PIN' : 'Answer',
              ),
              onSubmitted: (_) => _submit(),
            ),
            if (_errorText != null) ...[
              const SizedBox(height: 6),
              Semantics(
                liveRegion: true,
                child: Text(
                  _errorText!,
                  style: Theme.of(context).textTheme.bodySmall?.copyWith(
                    color: Theme.of(context).colorScheme.error,
                    fontWeight: FontWeight.w600,
                  ),
                ),
              ),
            ],
          ],
        ),
      ),
      actions: [
        TextButton(
          onPressed: () => Navigator.of(context).pop(false),
          child: const Text('Cancel'),
        ),
        FilledButton(onPressed: _submit, child: const Text('Unlock')),
      ],
    );
    return AnimatedBuilder(
      animation: _shakeController,
      builder: (context, child) {
        final t = _shakeController.value;
        final dx =
            (t == 0 || t == 1 || AyaMotion.isReduced(context))
                ? 0.0
                : sin(t * pi * 3) * (1.0 - t) * 8.0;
        return Transform.translate(offset: Offset(dx, 0), child: child);
      },
      child: dialog,
    );
  }
}

class _KidsTileSpec {
  const _KidsTileSpec({
    required this.title,
    required this.subtitle,
    required this.icon,
    required this.illustrationKind,
    required this.palette,
    required this.tone,
    required this.onTap,
    this.assetName,
    this.badge,
  });

  final String title;
  final String subtitle;
  final String? badge;
  final String? assetName;
  final IconData icon;
  final AppKidsIllustrationKind illustrationKind;
  final AppKidsTilePalette palette;
  final AppKidsTileTone tone;
  final VoidCallback onTap;
}
