import 'dart:math' as math;

import 'package:flutter/material.dart';

import 'app_role_palette.dart';

/// Shared person avatar surrounded by a semantic role ring identifying *who*
/// you are interacting with across mixed-hierarchy school spaces.
///
/// [radius] is the inner circle radius (matching [CircleAvatar.radius]). The
/// outer diameter expands by `(gap + strokeWidth) * 2`.
class AppRoleAvatar extends StatelessWidget {
  const AppRoleAvatar({
    required this.name,
    this.role,
    this.roleKey,
    this.subRole,
    this.imageUrl,
    this.radius = 20,
    this.showRoleLabelTooltip = true,
    this.isOnline = false,
    this.brightness,
    super.key,
  });

  final String name;
  final AyaRoleThemeId? role;
  final String? roleKey;
  final String? subRole;
  final String? imageUrl;

  /// Inner circle radius in logical pixels.
  final double radius;

  /// Whether to wrap the avatar in a tooltip showing `<name> · <role>`.
  final bool showRoleLabelTooltip;

  /// Optional presence indicator (automatically suppressed for `null`,
  /// [AyaRoleThemeId.student], and [AyaRoleThemeId.juniorKids]).
  final bool isOnline;

  /// Optional brightness override for avatars rendered on `inverseSurface`.
  final Brightness? brightness;

  static final RegExp _honorificPrefixPattern = RegExp(
    r'^(?:dr|mr|mrs|ms|prof|shri|smt)\.?\s+',
    caseSensitive: false,
  );

  /// Extracts 1–2 uppercase grapheme-safe initials after stripping honorifics.
  static String extractInitials(String rawName) {
    var cleaned = rawName.trim();
    while (cleaned.isNotEmpty) {
      final next = cleaned.replaceFirst(_honorificPrefixPattern, '').trim();
      if (next == cleaned) break;
      cleaned = next;
    }
    if (cleaned.isEmpty) return '';

    final parts =
        cleaned.split(RegExp(r'\s+')).where((part) => part.isNotEmpty).toList();
    if (parts.isEmpty) return '';
    if (parts.length == 1) {
      return parts.first.characters.first.toUpperCase();
    }
    return (parts.first.characters.first + parts.last.characters.first)
        .toUpperCase();
  }

  static String? _validatedImageUrl(String? rawUrl) {
    final trimmed = rawUrl?.trim();
    if (trimmed == null || trimmed.isEmpty) return null;
    final uri = Uri.tryParse(trimmed);
    if (uri == null || !uri.hasScheme || uri.host.isEmpty) return null;
    final scheme = uri.scheme.toLowerCase();
    if (scheme != 'http' && scheme != 'https') return null;
    return trimmed;
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final effectiveBrightness = brightness ?? theme.brightness;
    final resolvedRole =
        role ??
        AyaRoleThemeId.tryFromRoleKey(subRole) ??
        AyaRoleThemeId.tryFromRoleKey(roleKey);

    final ext = theme.extension<AyaRoleThemeExtension>();
    final tokens =
        resolvedRole == null
            ? null
            : (brightness != null
                ? resolvedRole.ringGroup.tokensFor(brightness!)
                : (ext?.tokensForGroup(
                      resolvedRole.ringGroup,
                      brightness: effectiveBrightness,
                    ) ??
                    resolvedRole.ringGroup.tokensFor(effectiveBrightness)));

    final ringColor = tokens?.ring ?? scheme.outlineVariant;
    final fillColor = tokens?.fill ?? scheme.surfaceContainerHigh;
    final inkColor = tokens?.ink ?? scheme.onSurfaceVariant;
    final baseStroke = tokens?.strokeWidth ?? 1.5;
    final isCompact = radius <= 14;
    final gap = isCompact ? 1.5 : 2.0;
    final strokeWidth = isCompact ? math.min(baseStroke, 2.0) : baseStroke;
    final useDashed = (tokens?.dashed ?? false) && radius >= 15;

    final innerDiameter = radius * 2;
    final outerSize = (radius + gap + strokeWidth) * 2;
    final initials = extractInitials(name);
    final validUrl = _validatedImageUrl(imageUrl);
    final safeName = name.trim().isEmpty ? 'Unknown person' : name.trim();
    final semanticsLabel =
        resolvedRole == null
            ? safeName
            : '$safeName, ${resolvedRole.chipLabel}';

    final showOnlineDot =
        isOnline &&
        radius >= 14 &&
        resolvedRole != null &&
        resolvedRole != AyaRoleThemeId.juniorKids &&
        resolvedRole != AyaRoleThemeId.student;

    final haloColor =
        brightness == null
            ? scheme.surface
            : (brightness == Brightness.light
                ? const Color(0xFFFAF9F6)
                : const Color(0xFF141715));

    Widget fallbackInitials() =>
        initials.isEmpty
            ? Icon(
              Icons.person_outline,
              size: math.max(12, radius * 1.05),
              color: inkColor,
            )
            : Text(
              initials,
              maxLines: 1,
              textAlign: TextAlign.center,
              style: theme.textTheme.labelMedium?.copyWith(
                color: inkColor,
                fontWeight: FontWeight.w700,
                fontSize: math.max(10, radius * 0.68),
                height: 1.0,
              ),
            );

    Widget avatarContent = SizedBox(
      width: outerSize,
      height: outerSize,
      child: Stack(
        alignment: Alignment.center,
        clipBehavior: Clip.none,
        children: [
          CustomPaint(
            size: Size.square(outerSize),
            painter: _RoleRingPainter(
              color: ringColor,
              strokeWidth: strokeWidth,
              dashed: useDashed,
            ),
          ),
          Container(
            width: innerDiameter,
            height: innerDiameter,
            decoration: BoxDecoration(color: fillColor, shape: BoxShape.circle),
            clipBehavior: Clip.antiAlias,
            alignment: Alignment.center,
            child:
                validUrl == null
                    ? fallbackInitials()
                    : Image.network(
                      validUrl,
                      width: innerDiameter,
                      height: innerDiameter,
                      fit: BoxFit.cover,
                      errorBuilder:
                          (_, _, _) => Center(child: fallbackInitials()),
                    ),
          ),
          if (showOnlineDot)
            Positioned(
              right: 0,
              bottom: 0,
              child: Container(
                width: math.max(8, radius * 0.45),
                height: math.max(8, radius * 0.45),
                decoration: BoxDecoration(
                  color: const Color(0xFF16A34A),
                  shape: BoxShape.circle,
                  border: Border.all(color: haloColor, width: 2),
                ),
              ),
            ),
        ],
      ),
    );

    if (showRoleLabelTooltip && resolvedRole != null) {
      avatarContent = Tooltip(
        message: '$safeName · ${resolvedRole.chipLabel}',
        excludeFromSemantics: true,
        child: avatarContent,
      );
    }

    return Semantics(
      label: semanticsLabel,
      image: true,
      excludeSemantics: true,
      child: avatarContent,
    );
  }
}

class _RoleRingPainter extends CustomPainter {
  const _RoleRingPainter({
    required this.color,
    required this.strokeWidth,
    required this.dashed,
  });

  final Color color;
  final double strokeWidth;
  final bool dashed;

  @override
  void paint(Canvas canvas, Size size) {
    final center = Offset(size.width / 2, size.height / 2);
    final ringRadius = (math.min(size.width, size.height) - strokeWidth) / 2;
    final paint =
        Paint()
          ..color = color
          ..style = PaintingStyle.stroke
          ..strokeWidth = strokeWidth
          ..strokeCap = StrokeCap.round;

    if (!dashed) {
      canvas.drawCircle(center, ringRadius, paint);
      return;
    }

    final circumference = 2 * math.pi * ringRadius;
    const dashLen = 4.5;
    const gapLen = 3.2;
    final dashCount = math.max(8, (circumference / (dashLen + gapLen)).floor());
    final stepAngle = (2 * math.pi) / dashCount;
    final dashAngle = stepAngle * (dashLen / (dashLen + gapLen));
    final rect = Rect.fromCircle(center: center, radius: ringRadius);

    for (var i = 0; i < dashCount; i++) {
      final startAngle = -math.pi / 2 + (i * stepAngle);
      canvas.drawArc(rect, startAngle, dashAngle, false, paint);
    }
  }

  @override
  bool shouldRepaint(covariant _RoleRingPainter oldDelegate) =>
      oldDelegate.color != color ||
      oldDelegate.strokeWidth != strokeWidth ||
      oldDelegate.dashed != dashed;
}

/// Compact pill displaying a person's role ring dot and plain-English sub-role.
///
/// Fails closed to [SizedBox.shrink] when the role cannot be resolved and no
/// [labelOverride] is supplied.
class AppRoleChip extends StatelessWidget {
  const AppRoleChip({
    this.role,
    this.roleKey,
    this.subRole,
    this.labelOverride,
    this.compact = true,
    super.key,
  });

  final AyaRoleThemeId? role;
  final String? roleKey;
  final String? subRole;
  final String? labelOverride;
  final bool compact;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final resolvedRole =
        role ??
        AyaRoleThemeId.tryFromRoleKey(subRole) ??
        AyaRoleThemeId.tryFromRoleKey(roleKey);
    final trimmedOverride = labelOverride?.trim();
    final effectiveLabel =
        (trimmedOverride != null && trimmedOverride.isNotEmpty)
            ? trimmedOverride
            : resolvedRole?.chipLabel;

    if (effectiveLabel == null || effectiveLabel.isEmpty) {
      return const SizedBox.shrink();
    }

    final ext = theme.extension<AyaRoleThemeExtension>();
    final tokens =
        resolvedRole == null
            ? null
            : (ext?.tokensForGroup(
                  resolvedRole.ringGroup,
                  brightness: theme.brightness,
                ) ??
                resolvedRole.ringGroup.tokensFor(theme.brightness));

    final bgColor = tokens?.fill ?? scheme.surfaceContainerHighest;
    final fgColor = tokens?.ink ?? scheme.onSurfaceVariant;
    final dotColor = tokens?.ring ?? scheme.outline;

    return DecoratedBox(
      decoration: BoxDecoration(
        color: bgColor,
        borderRadius: BorderRadius.circular(999),
      ),
      child: Padding(
        padding: EdgeInsets.symmetric(
          horizontal: compact ? 8 : 10,
          vertical: compact ? 2 : 4,
        ),
        child: Row(
          mainAxisSize: MainAxisSize.min,
          children: [
            Container(
              width: compact ? 6 : 7,
              height: compact ? 6 : 7,
              decoration: BoxDecoration(
                color: dotColor,
                shape: BoxShape.circle,
              ),
            ),
            SizedBox(width: compact ? 5 : 6),
            Flexible(
              child: Text(
                effectiveLabel,
                maxLines: 1,
                overflow: TextOverflow.ellipsis,
                style: (compact
                        ? theme.textTheme.labelSmall
                        : theme.textTheme.labelMedium)
                    ?.copyWith(color: fgColor, fontWeight: FontWeight.w600),
              ),
            ),
          ],
        ),
      ),
    );
  }
}
