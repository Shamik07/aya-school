import 'dart:math' as math;

import 'package:flutter/material.dart';

import 'app_breakpoints.dart';
import 'app_role_palette.dart';

/// Hand-crafted neutral surface, border, shadow, and muted ink tokens (`DESIGN.md` §4.1).
@immutable
class AyaSurfaceTokens extends ThemeExtension<AyaSurfaceTokens> {
  const AyaSurfaceTokens({
    required this.canvas,
    required this.card,
    required this.cardBorder,
    required this.hoverFill,
    required this.mutedInk,
    required this.cardShadows,
    this.kidsCanvas = const Color(0xFFFFFBF5),
  });

  static const AyaSurfaceTokens lightDefaults = AyaSurfaceTokens(
    canvas: Color(0xFFFAF9F6),
    card: Color(0xFFFFFFFF),
    cardBorder: Color(0xFFE0D6C7),
    hoverFill: Color(0xFFEDE7DC),
    mutedInk: Color(0xFF5C5248),
    cardShadows: <BoxShadow>[
      BoxShadow(color: Color(0x0A231C15), blurRadius: 2, offset: Offset(0, 1)),
    ],
  );

  static const AyaSurfaceTokens darkDefaults = AyaSurfaceTokens(
    canvas: Color(0xFF141715),
    card: Color(0xFF1B201C),
    cardBorder: Color(0xFF2E352F),
    hoverFill: Color(0xFF232925),
    mutedInk: Color(0xFFB6ADA1),
    cardShadows: <BoxShadow>[],
  );

  static const AyaSurfaceTokens kidsLightDefaults = AyaSurfaceTokens(
    canvas: Color(0xFFFFFBF5),
    card: Color(0xFFFFFFFF),
    cardBorder: Color(0xFFF3E2CE),
    hoverFill: Color(0xFFFFEAD5),
    mutedInk: Color(0xFF64748B),
    cardShadows: <BoxShadow>[
      BoxShadow(color: Color(0x0FB84A14), blurRadius: 6, offset: Offset(0, 2)),
    ],
  );

  final Color canvas;
  final Color card;
  final Color cardBorder;
  final Color hoverFill;
  final Color mutedInk;
  final List<BoxShadow> cardShadows;
  final Color kidsCanvas;

  @override
  AyaSurfaceTokens copyWith({
    Color? canvas,
    Color? card,
    Color? cardBorder,
    Color? hoverFill,
    Color? mutedInk,
    List<BoxShadow>? cardShadows,
    Color? kidsCanvas,
  }) => AyaSurfaceTokens(
    canvas: canvas ?? this.canvas,
    card: card ?? this.card,
    cardBorder: cardBorder ?? this.cardBorder,
    hoverFill: hoverFill ?? this.hoverFill,
    mutedInk: mutedInk ?? this.mutedInk,
    cardShadows: cardShadows ?? this.cardShadows,
    kidsCanvas: kidsCanvas ?? this.kidsCanvas,
  );

  @override
  AyaSurfaceTokens lerp(
    covariant ThemeExtension<AyaSurfaceTokens>? other,
    double t,
  ) {
    if (other is! AyaSurfaceTokens) return this;
    return AyaSurfaceTokens(
      canvas: Color.lerp(canvas, other.canvas, t) ?? other.canvas,
      card: Color.lerp(card, other.card, t) ?? other.card,
      cardBorder:
          Color.lerp(cardBorder, other.cardBorder, t) ?? other.cardBorder,
      hoverFill: Color.lerp(hoverFill, other.hoverFill, t) ?? other.hoverFill,
      mutedInk: Color.lerp(mutedInk, other.mutedInk, t) ?? other.mutedInk,
      cardShadows: t < 0.5 ? cardShadows : other.cardShadows,
      kidsCanvas:
          Color.lerp(kidsCanvas, other.kidsCanvas, t) ?? other.kidsCanvas,
    );
  }
}

/// Material 3 light and dark themes for Aya across all 11 role experiences.
abstract final class AppTheme {
  static const String _fontPackage = 'aya_ui';
  static const String _uiFontFamily = 'PlusJakartaSans';
  static const String _dataFontFamily = 'Inter';
  static const String _kidsFontFamily = 'Nunito';
  static const String displayFontFamily = 'SchibstedGrotesk';
  static const List<String> _dataFallback = <String>[_uiFontFamily];

  /// Unified Chalk & Timber brand primary seed for adult light chrome.
  static const Color brandPrimaryLight = Color(0xFF1F362B);

  /// Unified Chalk Sage brand primary for adult dark chrome.
  static const Color brandPrimaryDark = Color(0xFFA3C2B0);

  /// Young Kids OS sunlit coral-amber primary seed.
  static const Color kidsPrimaryLight = Color(0xFFB84A14);

  static const Color _lightCanvas = Color(0xFFFAF9F6);
  static const Color _darkCanvas = Color(0xFF141715);
  static const Color _kidsCanvas = Color(0xFFFFFBF5);

  /// Applies `Schibsted Grotesk` editorial display typography for hero headlines.
  static TextStyle? displayTextStyle(TextStyle? style) => style?.copyWith(
    fontFamily: displayFontFamily,
    package: _fontPackage,
    fontFamilyFallback: _dataFallback,
  );

  /// Applies `Inter` + tabular numerals (`FontFeature.tabularFigures()`) for dense data.
  static TextStyle? dataTextStyle(TextStyle? style, {bool tabular = true}) =>
      style?.copyWith(
        fontFamily: _dataFontFamily,
        package: _fontPackage,
        fontFamilyFallback: _dataFallback,
        fontFeatures: tabular ? const [FontFeature.tabularFigures()] : null,
      );

  /// Returns a copy of [style] with `Inter` tabular numerals enabled for KPIs/numbers.
  static TextStyle? tabular(TextStyle? style) =>
      dataTextStyle(style, tabular: true);

  /// Default motion curve/duration exposed from `AyaMotion`.
  static const Duration fastMotion = AyaMotion.fast;

  /// Default Aya light theme (Educator / Emerald Forest).
  static ThemeData get light => lightFor();

  /// Default Aya dark theme (Educator / Emerald Forest).
  static ThemeData get dark => darkFor();

  /// Sunlit Light theme locked for Young Kids OS (`#FFFBF5` cream + `Nunito`).
  static ThemeData kidsLight() => lightFor(role: AyaRoleThemeId.juniorKids);

  /// Builds a Material 3 light theme tailored for [role].
  ///
  /// Non-Kids roles share the unified Chalk & Timber brand chrome so color
  /// identifies *people* (`AppRoleAvatar` rings), not the app chrome.
  static ThemeData lightFor({AyaRoleThemeId role = AyaRoleThemeId.teacher}) =>
      _build(Brightness.light, role: role);

  /// Builds a Material 3 dark theme tailored for [role].
  static ThemeData darkFor({AyaRoleThemeId role = AyaRoleThemeId.teacher}) =>
      _build(Brightness.dark, role: role);

  /// Reads the active [AyaRoleThemeId] from [context], defaulting to [AyaRoleThemeId.teacher].
  static AyaRoleThemeId roleOf(BuildContext context) =>
      Theme.of(context).extension<AyaRoleThemeExtension>()?.role ??
      AyaRoleThemeId.teacher;

  /// Reads [AyaSurfaceTokens] from [context], falling back cleanly to brightness defaults.
  static AyaSurfaceTokens surfaceOf(BuildContext context) {
    final theme = Theme.of(context);
    return theme.extension<AyaSurfaceTokens>() ??
        (theme.brightness == Brightness.light
            ? AyaSurfaceTokens.lightDefaults
            : AyaSurfaceTokens.darkDefaults);
  }

  static ThemeData _build(
    Brightness brightness, {
    required AyaRoleThemeId role,
  }) {
    final isLight = brightness == Brightness.light;
    final isKidsLight = isLight && role == AyaRoleThemeId.juniorKids;
    final resolvedSeed =
        isKidsLight
            ? kidsPrimaryLight
            : (isLight ? brandPrimaryLight : brandPrimaryDark);

    final surfaces =
        isKidsLight
            ? AyaSurfaceTokens.kidsLightDefaults
            : (isLight
                ? AyaSurfaceTokens.lightDefaults
                : AyaSurfaceTokens.darkDefaults);

    final scheme = _buildColorScheme(
      brightness: brightness,
      isKidsLight: isKidsLight,
      seed: resolvedSeed,
    );

    final uiFont =
        role == AyaRoleThemeId.juniorKids ? _kidsFontFamily : _uiFontFamily;
    final textTheme = _buildTextTheme(scheme: scheme, uiFont: uiFont);

    final controlBorder = BorderSide(
      color: scheme.outlineVariant,
      width: isKidsLight ? 1.5 : 1,
    );
    final controlRadius = BorderRadius.circular(role.controlRadius);
    final cardRadius = BorderRadius.circular(role.cardRadius);
    final sheetRadius = BorderRadius.circular(20);
    final minButtonHeight = role.minTouchTargetHeight;
    final minSegmentHeight = role == AyaRoleThemeId.juniorKids ? 52.0 : 44.0;

    return ThemeData(
      useMaterial3: true,
      colorScheme: scheme,
      brightness: brightness,
      textTheme: textTheme,
      scaffoldBackgroundColor: scheme.surface,
      materialTapTargetSize: MaterialTapTargetSize.padded,
      extensions: <ThemeExtension<dynamic>>[
        AyaRoleThemeExtension.forRole(
          role: role,
          effectiveSeed: resolvedSeed,
          brightness: brightness,
        ),
        surfaces,
      ],
      appBarTheme: AppBarTheme(
        backgroundColor: scheme.surface,
        foregroundColor: scheme.onSurface,
        elevation: 0,
        scrolledUnderElevation: 0,
        surfaceTintColor: Colors.transparent,
        centerTitle: false,
        titleTextStyle: textTheme.titleLarge?.copyWith(
          color: scheme.onSurface,
          fontWeight: FontWeight.w700,
        ),
        iconTheme: IconThemeData(color: scheme.onSurface),
      ),
      navigationBarTheme: NavigationBarThemeData(
        backgroundColor: scheme.surfaceContainerLow,
        surfaceTintColor: Colors.transparent,
        indicatorColor: scheme.primaryContainer,
        elevation: 0,
        height: role == AyaRoleThemeId.juniorKids ? 80 : 72,
        labelTextStyle: WidgetStateProperty.resolveWith((states) {
          final selected = states.contains(WidgetState.selected);
          return textTheme.labelMedium?.copyWith(
            fontFamily: uiFont,
            package: _fontPackage,
            color: selected ? scheme.onSurface : scheme.onSurfaceVariant,
            fontWeight: selected ? FontWeight.w600 : FontWeight.w500,
          );
        }),
        iconTheme: WidgetStateProperty.resolveWith((states) {
          final selected = states.contains(WidgetState.selected);
          return IconThemeData(
            color:
                selected ? scheme.onPrimaryContainer : scheme.onSurfaceVariant,
          );
        }),
      ),
      navigationRailTheme: NavigationRailThemeData(
        backgroundColor: scheme.surfaceContainerLow,
        indicatorColor: scheme.primaryContainer,
        selectedIconTheme: IconThemeData(color: scheme.onPrimaryContainer),
        unselectedIconTheme: IconThemeData(color: scheme.onSurfaceVariant),
        selectedLabelTextStyle: textTheme.labelMedium?.copyWith(
          fontFamily: uiFont,
          package: _fontPackage,
          color: scheme.onSurface,
          fontWeight: FontWeight.w600,
        ),
        unselectedLabelTextStyle: textTheme.labelMedium?.copyWith(
          fontFamily: uiFont,
          package: _fontPackage,
          color: scheme.onSurfaceVariant,
          fontWeight: FontWeight.w500,
        ),
      ),
      navigationDrawerTheme: NavigationDrawerThemeData(
        backgroundColor: scheme.surfaceContainerLow,
        surfaceTintColor: Colors.transparent,
        indicatorColor: scheme.primaryContainer,
        iconTheme: WidgetStateProperty.resolveWith((states) {
          final selected = states.contains(WidgetState.selected);
          return IconThemeData(
            color:
                selected ? scheme.onPrimaryContainer : scheme.onSurfaceVariant,
          );
        }),
        labelTextStyle: WidgetStateProperty.resolveWith((states) {
          final selected = states.contains(WidgetState.selected);
          return textTheme.labelLarge?.copyWith(
            color:
                selected ? scheme.onPrimaryContainer : scheme.onSurfaceVariant,
            fontWeight: selected ? FontWeight.w600 : FontWeight.w500,
          );
        }),
      ),
      searchBarTheme: SearchBarThemeData(
        backgroundColor: WidgetStatePropertyAll(
          isLight ? scheme.surfaceContainerLowest : scheme.surfaceContainerHigh,
        ),
        surfaceTintColor: const WidgetStatePropertyAll(Colors.transparent),
        elevation: const WidgetStatePropertyAll(0),
        side: WidgetStatePropertyAll(controlBorder),
        shape: WidgetStatePropertyAll(
          RoundedRectangleBorder(borderRadius: controlRadius),
        ),
        padding: const WidgetStatePropertyAll(
          EdgeInsets.symmetric(horizontal: 16),
        ),
        textStyle: WidgetStatePropertyAll(
          textTheme.bodyLarge?.copyWith(color: scheme.onSurface),
        ),
        hintStyle: WidgetStatePropertyAll(
          textTheme.bodyLarge?.copyWith(color: surfaces.mutedInk),
        ),
      ),
      segmentedButtonTheme: SegmentedButtonThemeData(
        style: ButtonStyle(
          backgroundColor: WidgetStateProperty.resolveWith((states) {
            if (states.contains(WidgetState.selected)) {
              return scheme.primaryContainer;
            }
            return Colors.transparent;
          }),
          foregroundColor: WidgetStateProperty.resolveWith((states) {
            if (states.contains(WidgetState.selected)) {
              return scheme.onPrimaryContainer;
            }
            return scheme.onSurface;
          }),
          side: WidgetStatePropertyAll(controlBorder),
          shape: WidgetStatePropertyAll(
            RoundedRectangleBorder(borderRadius: controlRadius),
          ),
          minimumSize: WidgetStatePropertyAll(Size(48, minSegmentHeight)),
          textStyle: WidgetStatePropertyAll(textTheme.labelLarge),
        ),
      ),
      chipTheme: ChipThemeData(
        backgroundColor: scheme.surfaceContainer,
        selectedColor: scheme.secondaryContainer,
        disabledColor: scheme.surfaceContainerHighest,
        side: controlBorder,
        shape: RoundedRectangleBorder(borderRadius: controlRadius),
        labelStyle: textTheme.labelLarge?.copyWith(color: scheme.onSurface),
        secondaryLabelStyle: textTheme.labelLarge?.copyWith(
          color: scheme.onSecondaryContainer,
          fontWeight: FontWeight.w600,
        ),
        padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 6),
      ),
      dialogTheme: DialogThemeData(
        backgroundColor:
            isLight
                ? scheme.surfaceContainerLowest
                : scheme.surfaceContainerHigh,
        surfaceTintColor: Colors.transparent,
        elevation: 0,
        shape: RoundedRectangleBorder(
          borderRadius: sheetRadius,
          side: controlBorder,
        ),
        titleTextStyle: textTheme.headlineSmall?.copyWith(
          color: scheme.onSurface,
        ),
        contentTextStyle: textTheme.bodyMedium?.copyWith(
          color: scheme.onSurfaceVariant,
        ),
      ),
      bottomSheetTheme: BottomSheetThemeData(
        backgroundColor: scheme.surfaceContainerLow,
        surfaceTintColor: Colors.transparent,
        elevation: 0,
        showDragHandle: true,
        dragHandleColor: scheme.outline,
        shape: const RoundedRectangleBorder(
          borderRadius: BorderRadius.vertical(top: Radius.circular(20)),
        ),
      ),
      snackBarTheme: SnackBarThemeData(
        behavior: SnackBarBehavior.floating,
        backgroundColor: scheme.inverseSurface,
        contentTextStyle: textTheme.bodyMedium?.copyWith(
          color: scheme.onInverseSurface,
        ),
        actionTextColor: scheme.inversePrimary,
        shape: RoundedRectangleBorder(borderRadius: controlRadius),
      ),
      listTileTheme: ListTileThemeData(
        iconColor: scheme.onSurfaceVariant,
        textColor: scheme.onSurface,
        titleTextStyle: textTheme.titleMedium,
        subtitleTextStyle: textTheme.bodyMedium?.copyWith(
          color: scheme.onSurfaceVariant,
        ),
        shape: RoundedRectangleBorder(borderRadius: controlRadius),
        contentPadding: const EdgeInsets.symmetric(horizontal: 16, vertical: 4),
      ),
      dividerTheme: DividerThemeData(
        color: scheme.outlineVariant,
        thickness: 1,
        space: 1,
      ),
      floatingActionButtonTheme: FloatingActionButtonThemeData(
        backgroundColor: scheme.primaryContainer,
        foregroundColor: scheme.onPrimaryContainer,
        elevation: 1,
        focusElevation: 2,
        hoverElevation: 2,
        highlightElevation: 2,
        shape: RoundedRectangleBorder(borderRadius: cardRadius),
      ),
      inputDecorationTheme: InputDecorationTheme(
        filled: true,
        fillColor:
            isLight ? scheme.surfaceContainerLowest : scheme.surfaceContainer,
        hintStyle: textTheme.bodyMedium?.copyWith(color: surfaces.mutedInk),
        labelStyle: textTheme.bodyMedium?.copyWith(
          color: scheme.onSurfaceVariant,
        ),
        contentPadding: const EdgeInsets.symmetric(
          horizontal: 16,
          vertical: 14,
        ),
        border: OutlineInputBorder(
          borderRadius: controlRadius,
          borderSide: BorderSide(color: scheme.outline),
        ),
        enabledBorder: OutlineInputBorder(
          borderRadius: controlRadius,
          borderSide: BorderSide(color: scheme.outline),
        ),
        focusedBorder: OutlineInputBorder(
          borderRadius: controlRadius,
          borderSide: BorderSide(color: scheme.primary, width: 2),
        ),
        errorBorder: OutlineInputBorder(
          borderRadius: controlRadius,
          borderSide: BorderSide(color: scheme.error),
        ),
        focusedErrorBorder: OutlineInputBorder(
          borderRadius: controlRadius,
          borderSide: BorderSide(color: scheme.error, width: 2),
        ),
      ),
      filledButtonTheme: FilledButtonThemeData(
        style: FilledButton.styleFrom(
          minimumSize: Size(minButtonHeight, minButtonHeight),
          padding: const EdgeInsets.symmetric(horizontal: 20),
          shape: RoundedRectangleBorder(borderRadius: controlRadius),
          textStyle: textTheme.labelLarge?.copyWith(
            fontWeight: FontWeight.w600,
          ),
        ),
      ),
      outlinedButtonTheme: OutlinedButtonThemeData(
        style: OutlinedButton.styleFrom(
          minimumSize: Size(minButtonHeight, minButtonHeight),
          padding: const EdgeInsets.symmetric(horizontal: 20),
          shape: RoundedRectangleBorder(borderRadius: controlRadius),
          side: BorderSide(color: scheme.outline),
          textStyle: textTheme.labelLarge?.copyWith(
            fontWeight: FontWeight.w600,
          ),
        ),
      ),
      textButtonTheme: TextButtonThemeData(
        style: TextButton.styleFrom(
          textStyle: textTheme.labelLarge?.copyWith(
            fontWeight: FontWeight.w600,
          ),
        ),
      ),
      cardTheme: CardThemeData(
        color:
            isLight
                ? scheme.surfaceContainerLowest
                : scheme.surfaceContainerLow,
        surfaceTintColor: Colors.transparent,
        clipBehavior: Clip.antiAlias,
        elevation: 0,
        margin: EdgeInsets.zero,
        shape: RoundedRectangleBorder(
          side: controlBorder,
          borderRadius: cardRadius,
        ),
      ),
    );
  }

  static ColorScheme _buildColorScheme({
    required Brightness brightness,
    required bool isKidsLight,
    required Color seed,
  }) {
    if (brightness == Brightness.light) {
      final surface = isKidsLight ? _kidsCanvas : _lightCanvas;
      const card = Color(0xFFFFFFFF);
      final containerLow =
          isKidsLight ? const Color(0xFFFFFDF9) : const Color(0xFFFFFFFF);
      final container =
          isKidsLight ? const Color(0xFFFFF5E8) : const Color(0xFFF5F1EB);
      final containerHigh =
          isKidsLight ? const Color(0xFFFFEAD5) : const Color(0xFFEDE7DC);
      final containerHighest =
          isKidsLight ? const Color(0xFFFDE2C8) : const Color(0xFFE4DDD1);
      final onSurface =
          isKidsLight ? const Color(0xFF1E293B) : const Color(0xFF231C15);
      final onSurfaceVariant =
          isKidsLight ? const Color(0xFF475569) : const Color(0xFF5C5248);
      final outlineVariant =
          isKidsLight ? const Color(0xFFF3E2CE) : const Color(0xFFE0D6C7);
      final outline =
          isKidsLight ? const Color(0xFFE2C9AE) : const Color(0xFFCBBFAF);
      final inverseSurface = onSurface;
      final onInverseSurface =
          isKidsLight ? _kidsCanvas : const Color(0xFFFAF9F6);

      final primary = _ensureContrastOnLight(
        seed,
        against: card,
        minRatio: 4.8,
      );
      const onPrimary = Color(0xFFFFFFFF);
      final primaryContainer = Color.alphaBlend(
        seed.withValues(alpha: 0.12),
        card,
      );
      final onPrimaryContainer = _ensureContrastOnLight(
        _darkenSeed(seed, targetLightness: 0.22),
        against: primaryContainer,
        minRatio: 7.0,
      );
      final inversePrimary = _ensureContrastOnDark(
        _lightenSeed(seed, targetLightness: 0.74),
        against: inverseSurface,
        minRatio: 4.8,
      );

      return ColorScheme.light(
        primary: primary,
        onPrimary: onPrimary,
        primaryContainer: primaryContainer,
        onPrimaryContainer: onPrimaryContainer,
        secondary: const Color(0xFF4A4035),
        onSecondary: const Color(0xFFFFFFFF),
        secondaryContainer: const Color(0xFFEDE7DC),
        onSecondaryContainer: const Color(0xFF231C15),
        tertiary: const Color(0xFF865B39),
        onTertiary: const Color(0xFFFFFFFF),
        tertiaryContainer: const Color(0xFFF3E6D8),
        onTertiaryContainer: const Color(0xFF4A2E17),
        error: const Color(0xFFB91C1C),
        onError: const Color(0xFFFFFFFF),
        errorContainer: const Color(0xFFFEE2E2),
        onErrorContainer: const Color(0xFF7F1D1D),
        surface: surface,
        onSurface: onSurface,
        onSurfaceVariant: onSurfaceVariant,
        surfaceContainerLowest: card,
        surfaceContainerLow: containerLow,
        surfaceContainer: container,
        surfaceContainerHigh: containerHigh,
        surfaceContainerHighest: containerHighest,
        outline: outline,
        outlineVariant: outlineVariant,
        inverseSurface: inverseSurface,
        onInverseSurface: onInverseSurface,
        inversePrimary: inversePrimary,
        shadow: const Color(0x0A231C15),
        scrim: const Color(0x80231C15),
      );
    }

    const surface = _darkCanvas;
    const card = Color(0xFF1B201C);
    const onSurface = Color(0xFFF5EFE6);
    const onSurfaceVariant = Color(0xFFB6ADA1);
    const inverseSurface = Color(0xFFF5EFE6);
    const onInverseSurface = Color(0xFF141715);

    const primary = brandPrimaryDark;
    const onPrimary = Color(0xFF141715);
    const primaryContainer = Color(0xFF1A2E25);
    const onPrimaryContainer = Color(0xFFD9EBE0);
    const inversePrimary = brandPrimaryLight;

    return const ColorScheme.dark(
      primary: primary,
      onPrimary: onPrimary,
      primaryContainer: primaryContainer,
      onPrimaryContainer: onPrimaryContainer,
      secondary: Color(0xFFB6ADA1),
      onSecondary: Color(0xFF141715),
      secondaryContainer: Color(0xFF252C27),
      onSecondaryContainer: Color(0xFFF5EFE6),
      tertiary: Color(0xFFD8A575),
      onTertiary: Color(0xFF231C15),
      tertiaryContainer: Color(0xFF3E2918),
      onTertiaryContainer: Color(0xFFF5E6D3),
      error: Color(0xFFFCA5A5),
      onError: Color(0xFF450A0A),
      errorContainer: Color(0xFF7F1D1D),
      onErrorContainer: Color(0xFFFEE2E2),
      surface: surface,
      onSurface: onSurface,
      onSurfaceVariant: onSurfaceVariant,
      surfaceContainerLowest: card,
      surfaceContainerLow: Color(0xFF171B18),
      surfaceContainer: Color(0xFF1E2420),
      surfaceContainerHigh: Color(0xFF252C27),
      surfaceContainerHighest: Color(0xFF2C342E),
      outline: Color(0xFF3E473F),
      outlineVariant: Color(0xFF2E352F),
      inverseSurface: inverseSurface,
      onInverseSurface: onInverseSurface,
      inversePrimary: inversePrimary,
      shadow: Color(0xCC000000),
      scrim: Color(0xB3000000),
    );
  }

  static TextTheme _buildTextTheme({
    required ColorScheme scheme,
    required String uiFont,
  }) {
    final step1 = TextStyle(
      fontFamily: uiFont,
      package: _fontPackage,
      fontSize: 28,
      fontWeight: FontWeight.w700,
      height: 34 / 28,
      letterSpacing: -0.84,
      color: scheme.onSurface,
    );
    final step2 = TextStyle(
      fontFamily: uiFont,
      package: _fontPackage,
      fontSize: 20,
      fontWeight: FontWeight.w700,
      height: 28 / 20,
      letterSpacing: -0.40,
      color: scheme.onSurface,
    );
    final step3SemiBold = TextStyle(
      fontFamily: uiFont,
      package: _fontPackage,
      fontSize: 15,
      fontWeight: FontWeight.w600,
      height: 22 / 15,
      letterSpacing: -0.15,
      color: scheme.onSurface,
    );
    final step3Medium = step3SemiBold.copyWith(fontWeight: FontWeight.w500);
    final step4Body = TextStyle(
      fontFamily: uiFont,
      package: _fontPackage,
      fontSize: 14,
      fontWeight: FontWeight.w400,
      height: 20 / 14,
      letterSpacing: 0.0,
      color: scheme.onSurface,
    );
    final step4Label = TextStyle(
      fontFamily: uiFont,
      package: _fontPackage,
      fontSize: 13.5,
      fontWeight: FontWeight.w600,
      height: 20 / 13.5,
      letterSpacing: 0.0,
      color: scheme.onSurface,
    );
    final step5Body = TextStyle(
      fontFamily: _dataFontFamily,
      package: _fontPackage,
      fontFamilyFallback: _dataFallback,
      fontSize: 12,
      fontWeight: FontWeight.w500,
      height: 16 / 12,
      letterSpacing: 0.12,
      color: scheme.onSurfaceVariant,
    );
    final step5LabelMedium = step5Body.copyWith(fontWeight: FontWeight.w600);
    final step5LabelSmall = TextStyle(
      fontFamily: _dataFontFamily,
      package: _fontPackage,
      fontFamilyFallback: _dataFallback,
      fontSize: 11,
      fontWeight: FontWeight.w600,
      height: 16 / 11,
      letterSpacing: 0.12,
      color: scheme.onSurfaceVariant,
    );

    return TextTheme(
      displayLarge: step1,
      displayMedium: step1,
      displaySmall: step1,
      headlineLarge: step1,
      headlineMedium: step1,
      headlineSmall: step2,
      titleLarge: step2,
      titleMedium: step3SemiBold,
      titleSmall: step3SemiBold,
      bodyLarge: step3Medium,
      bodyMedium: step4Body,
      labelLarge: step4Label,
      bodySmall: step5Body,
      labelMedium: step5LabelMedium,
      labelSmall: step5LabelSmall,
    );
  }

  static Color _darkenSeed(Color seed, {required double targetLightness}) {
    final hsl = HSLColor.fromColor(seed);
    return hsl
        .withLightness(math.min(hsl.lightness, targetLightness))
        .toColor();
  }

  static Color _lightenSeed(
    Color seed, {
    required double targetLightness,
    double maxSaturation = 0.85,
  }) {
    final hsl = HSLColor.fromColor(seed);
    return hsl
        .withLightness(math.max(hsl.lightness, targetLightness))
        .withSaturation(math.min(hsl.saturation, maxSaturation))
        .toColor();
  }

  static Color _ensureContrastOnLight(
    Color fg, {
    required Color against,
    required double minRatio,
  }) {
    if (_contrastRatio(fg, against) >= minRatio) return fg;
    var hsl = HSLColor.fromColor(fg);
    for (var i = 0; i < 24; i++) {
      final nextL = math.max(0.0, hsl.lightness - 0.03);
      hsl = hsl.withLightness(nextL);
      final candidate = hsl.toColor();
      if (_contrastRatio(candidate, against) >= minRatio || nextL <= 0.0) {
        return candidate;
      }
    }
    return hsl.toColor();
  }

  static Color _ensureContrastOnDark(
    Color fg, {
    required Color against,
    required double minRatio,
  }) {
    if (_contrastRatio(fg, against) >= minRatio) return fg;
    var hsl = HSLColor.fromColor(fg);
    for (var i = 0; i < 24; i++) {
      final nextL = math.min(0.96, hsl.lightness + 0.03);
      hsl = hsl.withLightness(nextL);
      final candidate = hsl.toColor();
      if (_contrastRatio(candidate, against) >= minRatio || nextL >= 0.96) {
        return candidate;
      }
    }
    return hsl.toColor();
  }

  static double _contrastRatio(Color a, Color b) {
    final l1 = _relativeLuminance(a);
    final l2 = _relativeLuminance(b);
    final lighter = math.max(l1, l2);
    final darker = math.min(l1, l2);
    return (lighter + 0.05) / (darker + 0.05);
  }

  static double _relativeLuminance(Color c) {
    double linearize(double channel) =>
        channel <= 0.03928
            ? channel / 12.92
            : math.pow((channel + 0.055) / 1.055, 2.4).toDouble();

    return 0.2126 * linearize(c.r) +
        0.7152 * linearize(c.g) +
        0.0722 * linearize(c.b);
  }
}
