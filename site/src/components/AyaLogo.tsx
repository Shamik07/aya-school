export type AyaLogoVariant = 'display' | 'micro' | 'seal' | 'auto'

interface AyaLogoProps {
  size?: number
  variant?: AyaLogoVariant
  className?: string
}

/**
 * 2-tier optical clean-room Pulli Kolam Crest (D15: Chalk & Timber · 1C-Kolam C).
 * - Display (>= 44px): Slateboard Green tile with notched Antique Brass frame.
 * - Micro (16–36px): Borderless Slateboard Green tile with thickened strokes for crisp tabs/headers.
 * - Seal: Burnt Teak circular stamp motif for print/official accents.
 */
export function AyaLogo({ size = 36, variant = 'auto', className = '' }: AyaLogoProps) {
  const resolvedVariant =
    variant === 'auto' ? (size >= 44 ? 'display' : 'micro') : variant

  if (resolvedVariant === 'seal') {
    return (
      <svg
        width={size}
        height={size}
        viewBox="0 0 72 72"
        fill="none"
        aria-hidden="true"
        className={`shrink-0 ${className}`.trim()}
      >
        <circle cx="36" cy="36" r="34" stroke="var(--color-teak)" strokeWidth="2.2" />
        <circle
          cx="36"
          cy="36"
          r="28"
          stroke="var(--color-teak)"
          strokeWidth="1.2"
          strokeDasharray="2.2 2.2"
        />
        <g transform="translate(10.8 10.8) scale(0.7)">
          <g
            stroke="var(--color-teak)"
            strokeWidth="2.6"
            strokeLinecap="round"
            strokeLinejoin="round"
            fill="none"
          >
            <rect x="27" y="27" width="18" height="18" rx="3" transform="rotate(45 36 36)" />
            <path d="M36 14C39.5 14 41.5 17 39.5 20.5L26 34C22.5 37.5 22.5 34.5 26 38L39.5 51.5C41.5 55 39.5 58 36 58C32.5 58 30.5 55 32.5 51.5L46 38C49.5 34.5 49.5 37.5 46 34L32.5 20.5C30.5 17 32.5 14 36 14Z" />
            <path d="M14 36C14 32.5 17 30.5 20.5 32.5L34 46C37.5 49.5 34.5 49.5 38 46L51.5 32.5C55 30.5 58 32.5 58 36C58 39.5 55 41.5 51.5 39.5L38 26C34.5 22.5 37.5 22.5 34 26L20.5 39.5C17 41.5 14 39.5 14 36Z" />
          </g>
          <g fill="var(--color-teak)">
            <circle cx="36" cy="36" r="2.2" />
            <circle cx="36" cy="18.5" r="1.8" />
            <circle cx="36" cy="53.5" r="1.8" />
            <circle cx="18.5" cy="36" r="1.8" />
            <circle cx="53.5" cy="36" r="1.8" />
          </g>
        </g>
      </svg>
    )
  }

  const isDisplay = resolvedVariant === 'display'
  const strokeWidth = isDisplay ? 2.3 : 3.2
  const centerDot = isDisplay ? 2.1 : 2.4
  const outerDot = isDisplay ? 1.7 : 2.1

  return (
    <svg
      width={size}
      height={size}
      viewBox="0 0 72 72"
      fill="none"
      aria-hidden="true"
      className={`shrink-0 ${className}`.trim()}
    >
      <rect width="72" height="72" rx="16" fill="var(--color-slateboard)" />
      {isDisplay ? (
        <path
          d="M14 5H58C58 9.5 62.5 14 67 14V58C62.5 58 58 62.5 58 67H14C14 62.5 9.5 58 5 58V14C9.5 14 14 9.5 14 5Z"
          stroke="var(--color-brass)"
          strokeWidth="1.8"
          fill="none"
        />
      ) : null}
      <g
        stroke="var(--color-chalkbone)"
        strokeWidth={strokeWidth}
        strokeLinecap="round"
        strokeLinejoin="round"
        fill="none"
      >
        <rect x="27" y="27" width="18" height="18" rx="3" transform="rotate(45 36 36)" />
        <path d="M36 14C39.5 14 41.5 17 39.5 20.5L26 34C22.5 37.5 22.5 34.5 26 38L39.5 51.5C41.5 55 39.5 58 36 58C32.5 58 30.5 55 32.5 51.5L46 38C49.5 34.5 49.5 37.5 46 34L32.5 20.5C30.5 17 32.5 14 36 14Z" />
        <path d="M14 36C14 32.5 17 30.5 20.5 32.5L34 46C37.5 49.5 34.5 49.5 38 46L51.5 32.5C55 30.5 58 32.5 58 36C58 39.5 55 41.5 51.5 39.5L38 26C34.5 22.5 37.5 22.5 34 26L20.5 39.5C17 41.5 14 39.5 14 36Z" />
      </g>
      <g fill="var(--color-brass)">
        <circle cx="36" cy="36" r={centerDot} />
        <circle cx="36" cy="18.5" r={outerDot} />
        <circle cx="36" cy="53.5" r={outerDot} />
        <circle cx="18.5" cy="36" r={outerDot} />
        <circle cx="53.5" cy="36" r={outerDot} />
      </g>
    </svg>
  )
}
