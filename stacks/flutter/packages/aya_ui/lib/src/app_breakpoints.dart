import 'package:flutter/widgets.dart';

/// Canonical viewport tiers defined in `DESIGN.md` §3.
enum AyaViewportTier { compact, medium, expanded }

/// Single source of truth for responsive layout breakpoints across Aya.
abstract final class AyaBreakpoints {
  /// Upper exclusive bound for Mobile Compact (`< 600px`).
  static const double compactMax = 600;

  /// Upper exclusive bound for Web / Tablet Medium (`600..1199px`).
  static const double mediumMax = 1200;

  /// Lower inclusive bound for Desktop Expanded (`>= 1200px`).
  static const double expandedMin = 1200;

  /// Nested 2-pane split threshold decided by parent `LayoutBuilder` constraints.
  static const double splitDetailMin = 720;

  /// Split-card auth threshold decided by parent `LayoutBuilder` constraints.
  static const double authSplitMin = 760;

  /// True 3-column desktop inspector threshold (`>= 1440px`).
  static const double wideInspectorMin = 1440;

  /// Max width cap for desktop reading/KPI strips (`null` = fluid tables/splits).
  static const double desktopReadingMax = 1600;

  /// Sidebar dimensions for Expanded Desktop (`>= 1200px`).
  static const double sidebarExpandedWidth = 248;
  static const double sidebarCollapsedWidth = 64;

  /// Compact NavigationRail width for Medium Web (`600..1199px`).
  static const double webRailWidth = 72;

  /// Max height for the Desktop Today KPI strip (`<= 84px`, `DESIGN.md` §1).
  static const double desktopKpiStripMaxHeight = 84;

  /// Minimum and target heights + leading icon/avatar well size for mobile scannable rows.
  static const double mobileRowMinHeight = 56;
  static const double mobileRowTargetHeight = 64;
  static const double mobileLeadingWellSize = 40;

  /// Resolves the canonical [AyaViewportTier] for a given logical pixel [width].
  static AyaViewportTier tierFor(double width) {
    if (width < compactMax) return AyaViewportTier.compact;
    if (width < mediumMax) return AyaViewportTier.medium;
    return AyaViewportTier.expanded;
  }

  /// Convenience helper using `LayoutBuilder` or `MediaQuery` width.
  static bool isCompact(double width) => width < compactMax;

  static bool isMedium(double width) =>
      width >= compactMax && width < mediumMax;

  static bool isExpanded(double width) => width >= expandedMin;

  /// Returns true when the given **parent constraint** width can host a 2-pane split.
  static bool canSplitDetail(double maxWidth) => maxWidth >= splitDetailMin;

  /// Returns true when a true 3-column desktop layout fits comfortably.
  static bool canShowWideInspector(double maxWidth) =>
      maxWidth >= wideInspectorMin;
}

/// 8px base spacing grid tokens (`DESIGN.md` §1).
abstract final class AyaSpacing {
  static const double xs = 4;
  static const double sm = 8;
  static const double md = 16;
  static const double lg = 24;
  static const double xl = 32;
}

/// Dual-physics motion tokens and reduced-motion gate (`DESIGN.md` §4.5).
abstract final class AyaMotion {
  /// Always-instant transitions (e.g. `⌘K` palette, top-level nav switches).
  static const Duration instant = Duration.zero;

  /// Tactile micro press / tap feedback (`90ms`).
  static const Duration micro = Duration(milliseconds: 90);

  /// Standard productivity transition (`150ms`, sidebar collapse, hover settle).
  static const Duration fast = Duration(milliseconds: 150);

  /// State / indicator transitions (`180ms`, sliding underline bar).
  static const Duration state = Duration(milliseconds: 180);

  /// Larger contextual transitions (`300ms`, role-lens chromatic morph).
  static const Duration context = Duration(milliseconds: 300);

  /// Primary ease-out curve for Paper & Ink adult surfaces.
  static const Curve easeOut = Cubic(0.22, 1.0, 0.36, 1.0);

  /// Crisp deceleration curve for entering contextual panels.
  static const Curve decelerate = Cubic(0.16, 1.0, 0.3, 1.0);

  /// Playful spring release reserved for Young Kids Toybox cards.
  static const Curve springRelease = Curves.easeOutBack;

  /// Returns true when the platform or test harness requests reduced motion.
  ///
  /// Uses `maybeDisableAnimationsOf` so it is safe even above `MaterialApp`.
  static bool isReduced(BuildContext context) =>
      MediaQuery.maybeDisableAnimationsOf(context) ?? false;

  /// Returns [Duration.zero] when reduced motion is enabled, else [normal].
  static Duration durationOf(BuildContext context, [Duration normal = fast]) =>
      isReduced(context) ? Duration.zero : normal;
}
