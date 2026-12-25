import { useMemo } from 'react'
import {
  ArrowUpRight,
  Download,
  Globe,
  Laptop,
  Monitor,
  Smartphone,
  Terminal,
} from 'lucide-react'
import {
  PLATFORM_DOWNLOADS,
  WEB_APP_URL,
  type PlatformDownload,
  type PlatformId,
} from '@/data/landingContent'

const PLATFORM_ICONS = {
  web: Globe,
  android: Smartphone,
  windows: Monitor,
  macos: Laptop,
  linux: Terminal,
  ios: Smartphone,
} as const

export function detectUserPlatform(userAgent: string, platform = ''): PlatformId {
  const ua = userAgent.toLowerCase()
  const plat = platform.toLowerCase()

  if (ua.includes('android')) return 'android'
  if (ua.includes('iphone') || ua.includes('ipad') || ua.includes('ipod')) return 'ios'
  if (ua.includes('windows') || plat.includes('win')) return 'windows'
  if (ua.includes('mac os') || ua.includes('macintosh') || plat.includes('mac')) return 'macos'
  if (ua.includes('linux') || plat.includes('linux')) return 'linux'
  return 'web'
}

function useDetectedPlatform(): PlatformId {
  return useMemo(() => {
    if (typeof navigator === 'undefined') return 'web'
    return detectUserPlatform(navigator.userAgent ?? '', navigator.platform ?? '')
  }, [])
}

function getPrimaryRecommendation(detected: PlatformId): PlatformDownload {
  if (detected === 'ios') {
    return PLATFORM_DOWNLOADS.find((item) => item.id === 'web') ?? PLATFORM_DOWNLOADS[0]
  }
  return PLATFORM_DOWNLOADS.find((item) => item.id === detected) ?? PLATFORM_DOWNLOADS[0]
}

export function DownloadSection() {
  const detected = useDetectedPlatform()
  const recommended = getPrimaryRecommendation(detected)
  const RecommendedIcon = PLATFORM_ICONS[recommended.id]
  const isIosDetected = detected === 'ios'

  return (
    <section
      id="download"
      aria-labelledby="download-heading"
      className="scroll-mt-28 border-t border-border py-16 md:scroll-mt-14 md:py-24"
    >
      <div className="mx-auto max-w-6xl px-5 md:px-6">
        <div className="max-w-2xl space-y-3">
          <p className="text-[13px] font-bold tracking-[0.1em] text-teak-text uppercase">
            Get Aya
          </p>
          <h2
            id="download-heading"
            className="font-editorial text-balance text-[2rem] font-semibold leading-[1.15] tracking-tight text-foreground sm:text-[2.25rem]"
          >
            Use Aya on any phone or computer.
          </h2>
          <p className="text-pretty text-base leading-relaxed text-muted-foreground">
            Open it right in your browser, or install the app for your device. Every option stays
            free and connects to the same school account.
          </p>
        </div>

        {/* Highlighted Recommended Option (one primary CTA for the current device) */}
        <div className="mt-8 flex flex-col gap-5 rounded-xl border border-primary/35 bg-surface-subtle p-6 sm:flex-row sm:items-center sm:justify-between md:p-7">
          <div className="flex items-start gap-4">
            <span className="inline-flex h-11 w-11 shrink-0 items-center justify-center rounded-lg bg-primary text-primary-foreground">
              <RecommendedIcon className="h-5 w-5" aria-hidden="true" />
            </span>
            <div className="space-y-1">
              <p className="text-[13px] font-bold tracking-[0.06em] text-brass-text uppercase">
                {isIosDetected
                  ? 'Best for iPhone & iPad today'
                  : `Recommended for your device: ${recommended.name}`}
              </p>
              <p className="text-base font-semibold text-foreground">
                {isIosDetected
                  ? 'Use the Web App in Safari while the iPhone app is on the way.'
                  : `${recommended.name} (${recommended.formatLabel})`}
              </p>
              <p className="text-[13px] leading-relaxed text-muted-foreground">
                {isIosDetected
                  ? 'Tap Share in Safari, then choose Add to Home Screen for quick access.'
                  : recommended.tipText}
              </p>
            </div>
          </div>

          <a
            href={recommended.href ?? WEB_APP_URL}
            className="inline-flex shrink-0 items-center justify-center gap-2 rounded-md bg-[var(--cta-bg)] px-5 py-3 text-[13px] font-semibold whitespace-nowrap text-[var(--cta-fg)] transition-opacity hover:opacity-90"
          >
            {recommended.id === 'web' ? (
              <ArrowUpRight className="h-4 w-4" aria-hidden="true" />
            ) : (
              <Download className="h-4 w-4" aria-hidden="true" />
            )}
            <span>{recommended.ctaLabel}</span>
          </a>
        </div>

        {/* All Platforms Grid */}
        <div className="mt-6 grid gap-3.5 sm:mt-8 sm:grid-cols-2 sm:gap-5 lg:grid-cols-3">
          {PLATFORM_DOWNLOADS.map((item) => {
            const Icon = PLATFORM_ICONS[item.id]
            const isHighlighted = item.id === detected
            const isComingSoon = item.href === null

            return (
              <article
                key={item.id}
                data-platform={item.id}
                className={`flex flex-col rounded-xl border bg-card p-4 transition-colors sm:p-6 ${
                  isHighlighted ? 'border-primary ring-1 ring-primary/20' : 'border-border'
                }`}
              >
                <div className="flex items-start justify-between gap-3">
                  <div className="flex items-center gap-3">
                    <span className="inline-flex h-10 w-10 shrink-0 items-center justify-center rounded-lg bg-secondary text-secondary-foreground">
                      <Icon className="h-5 w-5" aria-hidden="true" />
                    </span>
                    <div>
                      <h3 className="text-[1.125rem] font-bold leading-snug text-card-foreground">
                        {item.name}
                      </h3>
                      <p className="text-[13px] font-medium text-subtle-ink">{item.formatLabel}</p>
                    </div>
                  </div>
                  {item.statusBadge ? (
                    <span className="shrink-0 rounded-full bg-accent px-2.5 py-1 text-[13px] font-semibold text-accent-foreground">
                      {item.statusBadge}
                    </span>
                  ) : isHighlighted ? (
                    <span className="shrink-0 rounded-full bg-secondary px-2.5 py-1 text-[13px] font-semibold text-secondary-foreground">
                      This device
                    </span>
                  ) : null}
                </div>

                <p className="mt-4 flex-1 text-base leading-relaxed text-muted-foreground">
                  {item.summary}
                </p>

                <div className="mt-4 rounded-lg border border-border/80 bg-surface-subtle/70 p-3 text-[13px] leading-relaxed text-muted-foreground">
                  <span className="font-semibold text-foreground">{item.tipHeading}: </span>
                  {item.tipText}
                </div>

                <div className="mt-5">
                  {isComingSoon ? (
                    <a
                      href={WEB_APP_URL}
                      className="inline-flex w-full items-center justify-center gap-2 rounded-md border border-control-border bg-background px-4 py-2.5 text-[13px] font-semibold text-foreground transition-colors hover:bg-muted"
                    >
                      <span>{item.ctaLabel}</span>
                      <ArrowUpRight className="h-4 w-4" aria-hidden="true" />
                    </a>
                  ) : (
                    <a
                      href={item.href ?? WEB_APP_URL}
                      className={`inline-flex w-full items-center justify-center gap-2 rounded-md px-4 py-2.5 text-[13px] font-semibold transition-colors ${
                        isHighlighted
                          ? 'bg-[var(--cta-bg)] text-[var(--cta-fg)] hover:opacity-90'
                          : 'border border-control-border bg-background text-foreground hover:bg-muted'
                      }`}
                    >
                      <span>{item.ctaLabel}</span>
                      {item.id === 'web' ? (
                        <ArrowUpRight className="h-4 w-4" aria-hidden="true" />
                      ) : (
                        <Download className="h-4 w-4" aria-hidden="true" />
                      )}
                    </a>
                  )}
                </div>
              </article>
            )
          })}
        </div>
      </div>
    </section>
  )
}
