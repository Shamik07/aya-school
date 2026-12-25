interface BrowserFrameProps {
  src: string
  alt: string
  width: number
  height: number
  label?: string
  tone?: 'light' | 'dark'
  eager?: boolean
  className?: string
  imgClassName?: string
}

/**
 * Calm Plaster & Chalkboard browser frame (minimal 28px neutral title bar,
 * zero rainbow macOS dots, zero heavy plastic mockups).
 */
export function BrowserFrame({
  src,
  alt,
  width,
  height,
  label = 'Teacher Today',
  tone = 'light',
  eager = false,
  className = '',
  imgClassName = '',
}: BrowserFrameProps) {
  const isDark = tone === 'dark'

  return (
    <div
      className={`overflow-hidden rounded-xl border ${
        isDark
          ? 'border-brass/30 bg-[#0F1318] shadow-[0_28px_60px_-24px_rgba(0,0,0,0.6)]'
          : 'border-border bg-card shadow-[0_24px_48px_-24px_rgba(14,58,43,0.22),0_4px_12px_-4px_rgba(28,25,23,0.06)] dark:border-[#3A433C] dark:bg-[#141715] dark:ring-1 dark:ring-white/5 dark:shadow-[0_28px_56px_-24px_rgba(0,0,0,0.6)]'
      } ${className}`.trim()}
    >
      <div
        className={`flex h-8 items-center justify-between gap-3 border-b px-3.5 ${
          isDark
            ? 'border-white/10 bg-[#151A22] text-chalkbone/65'
            : 'border-border bg-surface-subtle text-subtle-ink dark:border-white/10 dark:bg-[#1E2420] dark:text-chalkbone/75'
        }`}
      >
        <div className="flex shrink-0 items-center gap-1.5" aria-hidden="true">
          <span
            className={`h-2 w-2 rounded-full ${isDark ? 'bg-brass/50' : 'bg-control-border/60'}`}
          />
          <span
            className={`h-2 w-2 rounded-full ${isDark ? 'bg-chalkbone/25' : 'bg-control-border/45'}`}
          />
          <span
            className={`h-2 w-2 rounded-full ${isDark ? 'bg-chalkbone/20' : 'bg-control-border/35'}`}
          />
        </div>
        <span className="tabular min-w-0 truncate text-[13px] font-medium leading-none opacity-80">
          {label}
        </span>
        <span className="hidden w-8 shrink-0 sm:block" aria-hidden="true" />
      </div>

      <img
        src={src}
        alt={alt}
        width={width}
        height={height}
        loading={eager ? 'eager' : 'lazy'}
        decoding={eager ? 'sync' : 'async'}
        fetchPriority={eager ? 'high' : undefined}
        className={`block h-auto w-full object-cover object-top ${
          isDark ? '' : 'screen-light-dim'
        } ${imgClassName}`.trim()}
      />
    </div>
  )
}

interface PhoneFrameProps {
  src: string
  alt: string
  width: number
  height: number
  eager?: boolean
  className?: string
}

/**
 * Slim matte-espresso CSS phone bezel — straight-on (0° tilt) so UI text stays razor-sharp.
 */
export function PhoneFrame({
  src,
  alt,
  width,
  height,
  eager = false,
  className = '',
}: PhoneFrameProps) {
  return (
    <div
      className={`overflow-hidden rounded-[2rem] border-[6px] border-[#231C15] bg-[#231C15] shadow-[0_24px_48px_-18px_rgba(31,54,43,0.30)] dark:border-[#3A332B] dark:shadow-[0_24px_48px_-18px_rgba(0,0,0,0.65)] ${className}`.trim()}
    >
      <div className="overflow-hidden rounded-[1.55rem] bg-card dark:bg-[#141715]">
        <img
          src={src}
          alt={alt}
          width={width}
          height={height}
          loading={eager ? 'eager' : 'lazy'}
          decoding={eager ? 'sync' : 'async'}
          className="screen-light-dim block h-auto w-full object-cover object-top"
        />
      </div>
    </div>
  )
}
