import { useEffect, useRef, useState, type KeyboardEvent } from 'react'
import {
  AlertCircle,
  ArrowUpRight,
  Check,
  CheckCircle2,
  ChevronDown,
  Copy,
  Database,
  Lock,
  ShieldCheck,
} from 'lucide-react'
import { AyaLogo } from '@/components/AyaLogo'
import { CostBreakdown } from '@/components/CostBreakdown'
import { BrowserFrame, PhoneFrame } from '@/components/DeviceFrame'
import { DownloadSection } from '@/components/DownloadSection'
import { HeroDemoCard } from '@/components/HeroDemoCard'
import { LegalPage } from '@/components/LegalPage'
import { PilotDialog, type PilotRequestKind } from '@/components/PilotDialog'
import { ThemeToggle } from '@/components/ThemeToggle'
import {
  DEMO_BASE_URL,
  DEMO_LINKS,
  DOCS_URL,
  FAQ_ITEMS,
  GITHUB_REPO_URL,
  HERO_TRUST_FACTS,
  PILLARS,
  PILOT_STEPS,
  PRICING_PROMISES,
  PRIVACY_GUARANTEES,
  ROLE_SPOTLIGHTS,
  SUPPORT_EMAIL,
  WEB_APP_URL,
  type RoleId,
} from '@/data/landingContent'
import { PRIVACY_DOCUMENT, TERMS_DOCUMENT } from '@/data/legalContent'

const PRIVACY_ICONS = {
  ownership: Database,
  dpdp: ShieldCheck,
  'child-safe': Lock,
  residency: CheckCircle2,
} as const

const DEFAULT_TITLE = 'Aya School — Open-Source School Platform | Teach. Learn. Manage.'

function normalizeRoute(pathname: string): '/' | '/privacy' | '/terms' {
  const pathOnly = pathname.split(/[?#]/)[0]
  const cleaned = pathOnly.replace(/\/+$/, '') || '/'
  if (cleaned === '/privacy') return '/privacy'
  if (cleaned === '/terms') return '/terms'
  return '/'
}

export function App() {
  const [route, setRoute] = useState<'/' | '/privacy' | '/terms'>(() =>
    typeof window === 'undefined' ? '/' : normalizeRoute(window.location.pathname),
  )
  const [selectedRole, setSelectedRole] = useState<RoleId>('principal')
  const [dialogState, setDialogState] = useState<{ open: boolean; kind: PilotRequestKind }>({
    open: false,
    kind: 'pilot',
  })
  const [emailCopyStatus, setEmailCopyStatus] = useState<'idle' | 'copied' | 'failed'>('idle')
  const emailTimerRef = useRef<number | null>(null)
  const tabRefs = useRef<Array<HTMLButtonElement | null>>([])

  const activeSpotlight =
    ROLE_SPOTLIGHTS.find((role) => role.id === selectedRole) ?? ROLE_SPOTLIGHTS[0]

  const secondaryPillars = PILLARS.filter(
    (p) => p.id === 'timetable' || p.id === 'notices' || p.id === 'switching' || p.id === 'vault',
  )

  useEffect(() => {
    const onPopState = () => {
      setRoute(normalizeRoute(window.location.pathname))
      const hash = window.location.hash.slice(1)
      if (hash) {
        requestAnimationFrame(() => {
          const target = document.getElementById(hash)
          if (target && typeof target.scrollIntoView === 'function') target.scrollIntoView()
        })
      } else {
        window.scrollTo?.({ top: 0 })
      }
    }
    window.addEventListener('popstate', onPopState)
    return () => window.removeEventListener('popstate', onPopState)
  }, [])

  useEffect(() => {
    if (route === '/privacy') {
      document.title = PRIVACY_DOCUMENT.metaTitle
    } else if (route === '/terms') {
      document.title = TERMS_DOCUMENT.metaTitle
    } else {
      document.title = DEFAULT_TITLE
    }
  }, [route])

  const scrollToId = (id: string) => {
    const target = document.getElementById(id)
    if (target && typeof target.scrollIntoView === 'function') {
      target.scrollIntoView()
    }
  }

  const navigate = (path: string) => {
    const [rawPath, hash] = path.split('#')
    if (!rawPath && hash) {
      if (route !== '/') {
        window.history.pushState({}, '', `/#${hash}`)
        setRoute('/')
        requestAnimationFrame(() => scrollToId(hash))
      } else {
        window.history.pushState({}, '', `/#${hash}`)
        scrollToId(hash)
      }
      return
    }
    const targetRoute = normalizeRoute(rawPath || '/')
    const nextUrl = hash ? `${targetRoute}#${hash}` : targetRoute
    if (`${window.location.pathname}${window.location.hash}` !== nextUrl) {
      window.history.pushState({}, '', nextUrl)
    }
    setRoute(targetRoute)
    if (hash) {
      requestAnimationFrame(() => scrollToId(hash))
    } else {
      window.scrollTo?.({ top: 0 })
    }
  }

  const handleTabKeyDown = (event: KeyboardEvent<HTMLButtonElement>, index: number) => {
    const count = ROLE_SPOTLIGHTS.length
    let nextIndex: number | null = null
    if (event.key === 'ArrowRight') nextIndex = (index + 1) % count
    else if (event.key === 'ArrowLeft') nextIndex = (index - 1 + count) % count
    else if (event.key === 'Home') nextIndex = 0
    else if (event.key === 'End') nextIndex = count - 1
    if (nextIndex === null) return
    event.preventDefault()
    const nextRole = ROLE_SPOTLIGHTS[nextIndex]
    setSelectedRole(nextRole.id)
    const nextTab = tabRefs.current[nextIndex]
    nextTab?.focus()
    if (typeof nextTab?.scrollIntoView === 'function') {
      nextTab.scrollIntoView({ block: 'nearest', inline: 'nearest' })
    }
  }

  const handleCopyEmail = async () => {
    if (emailTimerRef.current !== null) window.clearTimeout(emailTimerRef.current)
    try {
      await navigator.clipboard.writeText(SUPPORT_EMAIL)
      setEmailCopyStatus('copied')
    } catch {
      setEmailCopyStatus('failed')
    }
    emailTimerRef.current = window.setTimeout(() => setEmailCopyStatus('idle'), 2400)
  }

  const openPilotDialog = (kind: PilotRequestKind) => {
    setDialogState({ open: true, kind })
  }

  return (
    <div className="paper-grain min-h-screen bg-background text-foreground">
      <a
        href="#top"
        className="sr-only focus:not-sr-only focus:fixed focus:top-3 focus:left-3 focus:z-50 focus:rounded-md focus:bg-primary focus:px-4 focus:py-2 focus:text-[13px] focus:font-semibold focus:text-primary-foreground"
      >
        Skip to content
      </a>

      {/* Sticky Masthead */}
      <header className="sticky top-0 z-30 border-b border-border bg-background/95 backdrop-blur">
        <div className="mx-auto flex max-w-6xl items-center justify-between gap-4 px-5 py-3 md:px-6">
          <a
            href="/"
            onClick={(event) => {
              event.preventDefault()
              navigate('/')
            }}
            className="flex items-center gap-2.5 tracking-tight text-foreground"
          >
            <span className="crest-ring inline-flex">
              <AyaLogo size={32} variant="micro" />
            </span>
            <span className="font-editorial text-[1.125rem] leading-none tracking-[-0.02em]">
              <strong className="font-bold text-[#141715] dark:text-[#F5EFE6]">Aya</strong>{' '}
              <span className="font-medium text-[#1F362B]/90 dark:text-[#A3C2B0]/90">School</span>
            </span>
          </a>

          <nav
            aria-label="Primary"
            className="hidden items-center gap-7 text-[13px] font-semibold text-muted-foreground md:flex"
          >
            <a
              href="/#features"
              onClick={(event) => {
                event.preventDefault()
                navigate('#features')
              }}
              className="transition-colors hover:text-foreground"
            >
              Features
            </a>
            <a
              href="/#roles"
              onClick={(event) => {
                event.preventDefault()
                navigate('#roles')
              }}
              className="transition-colors hover:text-foreground"
            >
              Roles
            </a>
            <a
              href="/#download"
              onClick={(event) => {
                event.preventDefault()
                navigate('#download')
              }}
              className="transition-colors hover:text-foreground"
            >
              Download
            </a>
            <a
              href="/#pricing"
              onClick={(event) => {
                event.preventDefault()
                navigate('#pricing')
              }}
              className="transition-colors hover:text-foreground"
            >
              Pricing
            </a>
            <a
              href="/#faq"
              onClick={(event) => {
                event.preventDefault()
                navigate('#faq')
              }}
              className="transition-colors hover:text-foreground"
            >
              FAQ
            </a>
          </nav>

          <div className="flex items-center gap-2.5">
            <ThemeToggle />
            <a
              href={`${DEMO_BASE_URL}principal`}
              className="inline-flex items-center gap-1.5 rounded-md bg-[var(--cta-bg)] px-3 py-2 text-[13px] font-semibold text-[var(--cta-fg)] transition-opacity hover:opacity-90 sm:px-4"
            >
              <span className="sm:hidden">Demo</span>
              <span className="hidden sm:inline">Try Live Demo</span>
              <ArrowUpRight className="h-4 w-4" aria-hidden="true" />
            </a>
          </div>
        </div>

        {route === '/' ? (
          <nav
            aria-label="Mobile sections"
            className="border-t border-border/70 bg-background/95 md:hidden"
          >
            <div className="mx-auto flex max-w-6xl items-center justify-between gap-2 px-5 text-[13px] font-semibold text-muted-foreground">
              <a
                href="/#features"
                onClick={(event) => {
                  event.preventDefault()
                  navigate('#features')
                }}
                className="py-3 whitespace-nowrap transition-colors hover:text-foreground"
              >
                Features
              </a>
              <a
                href="/#roles"
                onClick={(event) => {
                  event.preventDefault()
                  navigate('#roles')
                }}
                className="py-3 whitespace-nowrap transition-colors hover:text-foreground"
              >
                Roles
              </a>
              <a
                href="/#download"
                onClick={(event) => {
                  event.preventDefault()
                  navigate('#download')
                }}
                className="py-3 whitespace-nowrap transition-colors hover:text-foreground"
              >
                Download
              </a>
              <a
                href="/#pricing"
                onClick={(event) => {
                  event.preventDefault()
                  navigate('#pricing')
                }}
                className="py-3 whitespace-nowrap transition-colors hover:text-foreground"
              >
                Pricing
              </a>
              <a
                href="/#faq"
                onClick={(event) => {
                  event.preventDefault()
                  navigate('#faq')
                }}
                className="py-3 whitespace-nowrap transition-colors hover:text-foreground"
              >
                FAQ
              </a>
            </div>
          </nav>
        ) : null}
      </header>

      {route === '/privacy' ? (
        <LegalPage doc={PRIVACY_DOCUMENT} activeRoute="/privacy" onNavigate={navigate} />
      ) : route === '/terms' ? (
        <LegalPage doc={TERMS_DOCUMENT} activeRoute="/terms" onNavigate={navigate} />
      ) : (
        <main id="top">
          {/* 1. Editorial Hero + Real Product Stage (Zero Dead Air) */}
          <section className="relative overflow-hidden px-5 pt-10 pb-14 md:px-6 md:pt-14 md:pb-20">
            <div className="mx-auto max-w-6xl">
              <div className="mx-auto max-w-3xl text-center">
                <p className="inline-flex items-center justify-center gap-2 text-[13px] font-bold tracking-[0.12em] text-teak-text uppercase">
                  <span className="hidden h-1.5 w-1.5 shrink-0 rounded-full bg-teak sm:inline-block" aria-hidden="true" />
                  <span>Open-Source School Platform · Built for Schools in Bharat</span>
                </p>

                <h1 className="font-editorial text-balance mt-5 text-[2.5rem] font-semibold leading-[1.05] tracking-[-0.03em] text-foreground sm:text-[3.75rem]">
                  Calm software for your whole school.
                </h1>

                <p className="text-balance mx-auto mt-5 max-w-2xl text-base leading-relaxed text-muted-foreground sm:text-[1.125rem]">
                  Attendance, timetables, notices, direct UPI fees, exams, and parent updates in one
                  place. Free to host yourself, or ₹3,000 a year if we run it for you.
                </p>

                <div className="mt-7 grid w-full gap-3 sm:inline-flex sm:w-auto sm:items-center sm:justify-center">
                  <a
                    href={`${DEMO_BASE_URL}principal`}
                    className="inline-flex items-center justify-center gap-2 rounded-md bg-[var(--cta-bg)] px-6 py-3.5 text-base font-semibold text-[var(--cta-fg)] transition-opacity hover:opacity-90"
                  >
                    Try Live Demo
                    <ArrowUpRight className="h-4 w-4" aria-hidden="true" />
                  </a>
                  <button
                    type="button"
                    onClick={() => openPilotDialog('pilot')}
                    className="inline-flex items-center justify-center gap-2 rounded-md border border-control-border bg-card px-6 py-3.5 text-base font-semibold text-foreground transition-colors hover:bg-muted"
                  >
                    Start a Free Pilot
                  </button>
                </div>
              </div>

              <ul className="mx-auto mt-6 flex w-fit flex-col gap-2 text-left text-[13px] font-semibold text-muted-foreground sm:w-full sm:max-w-5xl sm:flex-row sm:flex-wrap sm:items-center sm:justify-center sm:gap-x-6 sm:gap-y-2 sm:text-center lg:flex-nowrap">
                {HERO_TRUST_FACTS.map((fact) => (
                  <li key={fact} className="inline-flex items-center gap-2 whitespace-nowrap">
                    <CheckCircle2 className="h-4 w-4 shrink-0 text-primary" aria-hidden="true" />
                    <span>{fact}</span>
                  </li>
                ))}
              </ul>

              {/* Real App Screenshot Stage: crisp PhoneFrame on <640px, Desktop + side Phone on md+ */}
              <div className="relative mx-auto mt-9 max-w-5xl rounded-2xl border border-border bg-surface-subtle p-4 sm:p-5 md:mt-11 md:p-6">
                <div className="mx-auto max-w-[280px] sm:hidden">
                  <PhoneFrame
                    src="/screenshots/teacher-mobile.webp"
                    alt="Real Aya School Teacher mobile view on Android phone"
                    width={540}
                    height={1168}
                    eager
                  />
                </div>
                <div className="relative hidden sm:block">
                  <div className="md:pr-24 lg:pr-28">
                    <BrowserFrame
                      src="/screenshots/teacher-desktop.webp"
                      alt="Real Aya School Teacher Morning Workstation showing today’s schedule, action queue, and roll call"
                      width={1440}
                      height={900}
                      label="Teacher Today"
                      eager
                    />
                  </div>
                  <div className="hidden w-[188px] md:absolute md:-right-2 md:-bottom-7 md:block lg:w-[210px]">
                    <PhoneFrame
                      src="/screenshots/teacher-mobile.webp"
                      alt="Real Aya School Teacher mobile view on Android phone"
                      width={540}
                      height={1168}
                      eager
                    />
                  </div>
                </div>
              </div>
            </div>
          </section>

          {/* 2. Full-Bleed Linen Editorial Breath Strip + Sunlit Still-Life Photo */}
          <section className="border-t border-border bg-surface-subtle py-16 md:py-24">
            <div className="mx-auto grid max-w-6xl items-center gap-10 px-5 md:px-6 lg:grid-cols-12 lg:gap-14">
              <div className="space-y-6 lg:col-span-5">
                <p className="text-[13px] font-bold tracking-[0.1em] text-brass-text uppercase">
                  Teach. Learn. Manage.
                </p>
                <h2 className="font-editorial text-balance text-[2rem] font-semibold leading-[1.15] tracking-tight text-foreground sm:text-[2.25rem]">
                  Built for real school mornings in Bharat, not sales decks.
                </h2>
                <p className="text-pretty text-base leading-relaxed text-muted-foreground">
                  Quiet software shaped like a well-kept register: fast on budget phones, honest
                  about costs, and owned completely by your school.
                </p>

                <dl className="grid grid-cols-3 gap-4 border-t border-control-border/40 pt-6">
                  <div>
                    <dt className="text-[13px] font-medium text-subtle-ink">Hosted flat fee</dt>
                    <dd className="font-editorial tabular mt-1 text-[1.5rem] font-semibold text-foreground sm:text-[1.75rem]">
                      ₹3,000
                    </dd>
                  </div>
                  <div>
                    <dt className="text-[13px] font-medium text-subtle-ink">UPI gateway cut</dt>
                    <dd className="font-editorial tabular mt-1 text-[1.5rem] font-semibold text-foreground sm:text-[1.75rem]">
                      ₹0
                    </dd>
                  </div>
                  <div>
                    <dt className="text-[13px] font-medium text-subtle-ink">Exit notice</dt>
                    <dd className="font-editorial tabular mt-1 text-[1.5rem] font-semibold text-foreground sm:text-[1.75rem]">
                      60 days
                    </dd>
                  </div>
                </dl>
              </div>

              <div className="lg:col-span-7">
                <figure className="overflow-hidden rounded-2xl border border-border bg-card shadow-[0_24px_48px_-24px_rgba(28,25,23,0.18)]">
                  <picture>
                    <source
                      media="(max-width: 640px)"
                      srcSet="/images/classroom-still-life-sm.webp"
                    />
                    <img
                      src="/images/classroom-still-life.webp"
                      alt="Morning sunlight across a quiet classroom teak desk in Bharat with a forest-green register, chalk sticks, brass handbell, and chalkboard"
                      width={1200}
                      height={675}
                      loading="lazy"
                      decoding="async"
                      className="block aspect-video w-full object-cover contrast-[1.03] saturate-[0.94]"
                    />
                  </picture>
                </figure>
              </div>
            </div>
          </section>

          {/* 3. Alternating Visual Feature Stories (Breaks White-Card Monotony) */}
          <section
            id="features"
            className="scroll-mt-28 border-t border-border py-16 md:scroll-mt-14 md:py-24"
          >
            <div className="mx-auto max-w-6xl space-y-20 px-5 md:space-y-24 md:px-6">
              <div className="max-w-2xl space-y-3">
                <p className="text-[13px] font-bold tracking-[0.1em] text-teak-text uppercase">
                  Core Workflows
                </p>
                <h2 className="font-editorial text-balance text-[2rem] font-semibold leading-[1.15] tracking-tight text-foreground sm:text-[2.25rem]">
                  Everything a school day needs, without clutter
                </h2>
              </div>

              {/* Story 01 — Interactive 2-Tap Morning Roll Call */}
              <div className="grid items-center gap-10 lg:grid-cols-12 lg:gap-12">
                <div className="space-y-4 lg:col-span-6">
                  <p className="font-editorial tabular text-[2rem] font-semibold leading-none text-teak-text">
                    01
                  </p>
                  <h3 className="font-editorial text-[1.75rem] font-semibold leading-tight text-foreground">
                    10-Second Morning Roll Call
                  </h3>
                  <p className="max-w-lg text-base leading-relaxed text-muted-foreground">
                    Mark only who is absent, save in two taps, and keep clean daily or period
                    records. Parents see attendance right away without teachers chasing registers.
                  </p>
                  <p className="text-[13px] font-semibold text-primary">
                    Try tapping any student row on the right to see the live count update →
                  </p>
                </div>
                <div className="lg:col-span-6">
                  <HeroDemoCard />
                </div>
              </div>

              {/* Story 02 — Storybook Young Kids Mode (Real 2x Desktop + Mobile) */}
              <div className="grid items-center gap-10 border-t border-border pt-16 lg:grid-cols-12 lg:gap-12 md:pt-20">
                <div className="relative order-2 lg:order-1 lg:col-span-7">
                  <div className="rounded-2xl border border-border bg-surface-subtle p-3 sm:p-5">
                    <BrowserFrame
                      src="/screenshots/kids-desktop.webp"
                      alt="Aya School Storybook Young Kids desktop interface with warm illustrated tiles and Grown-Ups lock"
                      width={1440}
                      height={740}
                      label="Young Kids · Storybook Mode"
                    />
                  </div>
                  <div className="hidden w-[160px] sm:block md:absolute md:-right-4 md:-bottom-6">
                    <PhoneFrame
                      src="/screenshots/kids-mobile.webp"
                      alt="Aya School Young Kids mobile screen with large warm tap tiles"
                      width={540}
                      height={1168}
                    />
                  </div>
                </div>
                <div className="order-1 space-y-4 lg:order-2 lg:col-span-5 lg:pl-4">
                  <p className="font-editorial tabular text-[2rem] font-semibold leading-none text-brass-text">
                    02
                  </p>
                  <h3 className="font-editorial text-[1.75rem] font-semibold leading-tight text-foreground">
                    Gentle for Young Learners, Calm for Parents
                  </h3>
                  <p className="text-base leading-relaxed text-muted-foreground">
                    Younger children get a warm, picture-led day strip protected by a Grown-Up Gate
                    before exiting. Zero ads, zero tracking, and zero AI chatbots on student
                    screens.
                  </p>
                  <a
                    href={`${DEMO_BASE_URL}kids`}
                    className="inline-flex items-center gap-1.5 text-[13px] font-semibold text-primary underline-offset-4 hover:underline"
                  >
                    Open Young Kids View
                    <ArrowUpRight className="h-4 w-4" aria-hidden="true" />
                  </a>
                </div>
              </div>

              {/* Quiet Hairline Index for Remaining 4 Workflows (NO floating card walls) */}
              <div className="grid gap-x-10 gap-y-8 border-t border-border pt-14 sm:grid-cols-2 lg:grid-cols-4">
                {secondaryPillars.map((pillar, idx) => (
                  <article key={pillar.id} className="space-y-2.5 border-t border-control-border/35 pt-5">
                    <p className="font-editorial tabular text-[1.125rem] font-semibold text-brass-text">
                      0{idx + 3}
                    </p>
                    <h3 className="text-[1.125rem] font-bold tracking-tight text-foreground">
                      {pillar.title}
                    </h3>
                    <p className="text-[13px] leading-relaxed text-muted-foreground">
                      {pillar.description}
                    </p>
                  </article>
                ))}
              </div>
            </div>
          </section>

          {/* 4. Full-Bleed Slateboard Feature Band — Direct School UPI Fees (Matches Dark Capture) */}
          <section className="kolam-watermark border-y border-brass/25 bg-slateboard py-16 text-chalkbone md:py-24">
            <div className="mx-auto grid max-w-6xl items-center gap-10 px-5 md:px-6 lg:grid-cols-12 lg:gap-12">
              <div className="space-y-5 lg:col-span-5">
                <p className="text-[13px] font-bold tracking-[0.12em] text-brass uppercase">
                  Direct School UPI · ₹0 Gateway Cut
                </p>
                <h2 className="font-editorial text-[2rem] font-semibold leading-[1.12] tracking-tight text-chalkbone sm:text-[2.25rem]">
                  Direct School UPI Fees &amp; Payroll
                </h2>
                <p className="text-base leading-relaxed text-chalkbone/85">
                  Parents pay straight into your school’s own bank UPI ID with ₹0 gateway cut.
                  Confirm 12-digit UPI reference numbers (UTRs) in one click, issue numbered PDF
                  receipts, and run monthly staff payroll cleanly.
                </p>
                <ul className="space-y-2.5 pt-2 text-[13px] font-semibold text-chalkbone/90">
                  <li className="flex items-center gap-2.5">
                    <CheckCircle2 className="h-4 w-4 shrink-0 text-brass" aria-hidden="true" />
                    <span>Zero middleman holding your school fees</span>
                  </li>
                  <li className="flex items-center gap-2.5">
                    <CheckCircle2 className="h-4 w-4 shrink-0 text-brass" aria-hidden="true" />
                    <span>Numbered sequential receipts &amp; calm fee ledger</span>
                  </li>
                </ul>
              </div>

              <div className="lg:col-span-7">
                <BrowserFrame
                  src="/screenshots/fees-upi-light.webp"
                  alt="Aya School Direct UPI fee verification screen showing QR code, UPI ID, and 12-digit reference input"
                  width={1440}
                  height={810}
                  label="Accounts Desk · Direct UPI & UTR"
                />
              </div>
            </div>
          </section>

          {/* 5. Real Role Screenshot Stage (Full-Bleed Linen) */}
          <section
            id="roles"
            className="scroll-mt-28 border-b border-border bg-surface-subtle py-16 md:scroll-mt-14 md:py-24"
          >
            <div className="mx-auto max-w-6xl px-5 md:px-6">
              <div className="max-w-2xl space-y-3">
                <p className="text-[13px] font-bold tracking-[0.1em] text-brass-text uppercase">
                  Built for Every Desk
                </p>
                <h2 className="font-editorial text-balance text-[2rem] font-semibold leading-[1.15] tracking-tight text-foreground sm:text-[2.25rem]">
                  One app that adapts to every role in your school
                </h2>
                <p className="text-pretty text-base leading-relaxed text-muted-foreground">
                  Pick a role to inspect the real screen and jump straight into the matching sample
                  account in Aya Demo Academy.
                </p>
              </div>

              <div
                role="tablist"
                aria-label="School roles"
                className="mt-8 flex gap-2 overflow-x-auto pb-2"
              >
                {ROLE_SPOTLIGHTS.map((role, index) => {
                  const isSelected = role.id === selectedRole
                  return (
                    <button
                      key={role.id}
                      ref={(el) => {
                        tabRefs.current[index] = el
                      }}
                      type="button"
                      role="tab"
                      id={`role-tab-${role.id}`}
                      aria-selected={isSelected}
                      aria-controls={`role-panel-${role.id}`}
                      tabIndex={isSelected ? 0 : -1}
                      onClick={() => setSelectedRole(role.id)}
                      onKeyDown={(event) => handleTabKeyDown(event, index)}
                      className={`role-tab shrink-0 rounded-md border px-4 py-2.5 text-[13px] font-semibold whitespace-nowrap transition-colors ${
                        isSelected
                          ? role.id === 'parent'
                            ? 'border-teak-fill bg-teak-fill text-chalkbone'
                            : 'border-[var(--cta-bg)] bg-[var(--cta-bg)] text-[var(--cta-fg)]'
                          : 'border-control-border bg-card text-foreground hover:bg-muted'
                      }`}
                    >
                      {role.label}
                    </button>
                  )
                })}
              </div>
              <p className="mt-1 text-[13px] text-subtle-ink md:hidden">
                Swipe tabs to see all 5 roles →
              </p>

              <div
                role="tabpanel"
                id={`role-panel-${activeSpotlight.id}`}
                aria-labelledby={`role-tab-${activeSpotlight.id}`}
                className="mt-6 grid items-center gap-8 lg:grid-cols-12"
              >
                <div className="space-y-4 lg:col-span-5">
                  <span className="inline-flex rounded-full border border-control-border/40 bg-card px-3 py-1 text-[13px] font-semibold text-foreground">
                    {activeSpotlight.screenshot.badge}
                  </span>
                  <h3 className="font-editorial text-[1.75rem] font-semibold leading-tight text-foreground">
                    {activeSpotlight.headline}
                  </h3>
                  <p className="text-base leading-relaxed text-muted-foreground">
                    {activeSpotlight.summary}
                  </p>
                  <ul className="space-y-2.5 pt-1">
                    {activeSpotlight.highlights.map((point) => (
                      <li
                        key={point}
                        className="flex items-start gap-2.5 text-base font-medium text-foreground"
                      >
                        <CheckCircle2
                          className="mt-1 h-4 w-4 shrink-0 text-primary"
                          aria-hidden="true"
                        />
                        <span>{point}</span>
                      </li>
                    ))}
                  </ul>
                  <div className="flex flex-wrap items-center gap-3 pt-2">
                    <a
                      href={activeSpotlight.ctaHref}
                      className={`inline-flex items-center gap-2 rounded-md px-5 py-2.5 text-base font-semibold transition-opacity hover:opacity-90 ${
                        activeSpotlight.id === 'parent'
                          ? 'bg-teak-fill text-chalkbone'
                          : 'bg-[var(--cta-bg)] text-[var(--cta-fg)]'
                      }`}
                    >
                      {activeSpotlight.ctaLabel}
                      <ArrowUpRight className="h-4 w-4" aria-hidden="true" />
                    </a>
                    {activeSpotlight.secondaryCtaHref && activeSpotlight.secondaryCtaLabel ? (
                      <a
                        href={activeSpotlight.secondaryCtaHref}
                        className="inline-flex items-center gap-2 rounded-md border border-control-border bg-card px-5 py-2.5 text-base font-semibold text-foreground transition-colors hover:bg-muted"
                      >
                        {activeSpotlight.secondaryCtaLabel}
                        <ArrowUpRight className="h-4 w-4" aria-hidden="true" />
                      </a>
                    ) : null}
                  </div>
                  {activeSpotlight.ctaNote ? (
                    <p className="text-[13px] text-subtle-ink">{activeSpotlight.ctaNote}</p>
                  ) : null}
                </div>

                <div className="lg:col-span-7">
                  <div className="relative">
                    <BrowserFrame
                      src={activeSpotlight.screenshot.src}
                      alt={activeSpotlight.screenshot.alt}
                      width={activeSpotlight.screenshot.width}
                      height={activeSpotlight.screenshot.height}
                      label={activeSpotlight.screenshot.badge}
                      eager
                    />
                    {activeSpotlight.screenshot.frame === 'phone-pair' &&
                    activeSpotlight.screenshot.secondarySrc ? (
                      <div className="hidden w-[150px] sm:block md:absolute md:-right-3 md:-bottom-5">
                        <PhoneFrame
                          src={activeSpotlight.screenshot.secondarySrc}
                          alt={activeSpotlight.screenshot.secondaryAlt ?? ''}
                          width={activeSpotlight.screenshot.secondaryWidth ?? 540}
                          height={activeSpotlight.screenshot.secondaryHeight ?? 1168}
                        />
                      </div>
                    ) : null}
                  </div>
                  <p className="mt-3 text-[13px] font-medium text-subtle-ink">
                    {activeSpotlight.screenshot.caption}
                  </p>
                </div>
              </div>
            </div>
          </section>

          {/* 6. Aya Demo Academy Banner (Balanced 5-Button Grid) */}
          <section className="py-14 md:py-20">
            <div className="mx-auto max-w-6xl px-5 md:px-6">
              <div className="slateboard-grid rounded-2xl border border-brass/40 bg-slateboard p-7 text-chalkbone md:p-12">
                <div className="grid items-center gap-8 lg:grid-cols-12">
                  <div className="space-y-4 lg:col-span-7">
                    <div className="flex items-center gap-3">
                      <AyaLogo size={48} variant="display" />
                      <p className="text-[13px] font-bold tracking-[0.09em] text-brass uppercase">
                        Live Sample School · Zero Sign-Up
                      </p>
                    </div>
                    <h2 className="font-editorial text-[2rem] font-semibold leading-[1.12] tracking-tight text-chalkbone">
                      See Aya Demo Academy right now.
                    </h2>
                    <p className="max-w-xl text-base leading-relaxed text-chalkbone/85">
                      Explore a sample K-12 school with fake sample data (no real students). Switch
                      between Principal, Teacher, Parent, Student, and Young Kids views in one
                      click. Resets nightly at 3:30 AM IST.
                    </p>
                  </div>

                  <div className="grid grid-cols-1 gap-2.5 sm:grid-cols-2 lg:col-span-5">
                    {DEMO_LINKS.map((link, index) => (
                      <a
                        key={link.id}
                        href={link.href}
                        className={`inline-flex items-center justify-center gap-1.5 rounded-md px-4 py-3 text-[13px] font-semibold transition-colors ${
                          index === DEMO_LINKS.length - 1 ? 'sm:col-span-2' : ''
                        } ${
                          index === 0
                            ? 'bg-chalkbone text-slateboard hover:bg-chalkbone/90'
                            : 'border border-brass/45 bg-chalkbone/10 text-chalkbone hover:bg-chalkbone/20'
                        }`}
                      >
                        {link.label}
                        <ArrowUpRight className="h-3.5 w-3.5" aria-hidden="true" />
                      </a>
                    ))}
                  </div>
                </div>
              </div>
            </div>
          </section>

          {/* 7. Download / Get Aya (Web, Android, Windows, macOS, Linux, iOS) */}
          <DownloadSection />

          {/* 8. Pricing Ledger + Burnt Teak Seal + Open-Books Estimator + 7-Day Pilot */}
          <section
            id="pricing"
            className="scroll-mt-28 border-t border-border bg-surface-subtle py-16 md:scroll-mt-14 md:py-24"
          >
            <div className="mx-auto max-w-6xl px-5 md:px-6">
              <div className="max-w-2xl space-y-3">
                <p className="text-[13px] font-bold tracking-[0.1em] text-teak-text uppercase">
                  Honest At-Cost Pricing
                </p>
                <h2 className="font-editorial text-balance text-[2rem] font-semibold leading-[1.15] tracking-tight text-foreground sm:text-[2.25rem]">
                  Free to run yourself. ₹3,000 a year if we run it for you.
                </h2>
                <p className="text-pretty text-base leading-relaxed text-muted-foreground">
                  No per-student fees. No hidden modules. No sales calls. Pilots are free until 31
                  March 2027.
                </p>
              </div>

              <div className="mt-10 grid gap-6 lg:grid-cols-2">
                {/* Run It Yourself */}
                <div className="flex flex-col rounded-xl border border-border bg-card p-7">
                  <div className="flex items-start justify-between gap-4">
                    <div>
                      <h3 className="text-[1.125rem] font-bold text-card-foreground">
                        Run It Yourself
                      </h3>
                      <p className="mt-1 text-[13px] text-muted-foreground">Any school size</p>
                    </div>
                    <span className="rounded-full bg-secondary px-3 py-1 text-[13px] font-semibold text-secondary-foreground">
                      Open Source
                    </span>
                  </div>

                  <p className="font-editorial tabular mt-6 text-[2.25rem] font-semibold tracking-tight text-card-foreground">
                    Free forever
                  </p>
                  <p className="mt-1 text-[13px] font-medium text-subtle-ink">
                    Free open-source license (AGPL-3.0)
                  </p>

                  <ul className="mt-6 flex-1 space-y-3 border-t border-border pt-6 text-base text-foreground">
                    <li className="flex items-start gap-2.5">
                      <Check className="mt-1 h-4 w-4 shrink-0 text-primary" aria-hidden="true" />
                      <span>Complete open-source code and step-by-step setup guide</span>
                    </li>
                    <li className="flex items-start gap-2.5">
                      <Check className="mt-1 h-4 w-4 shrink-0 text-primary" aria-hidden="true" />
                      <span>All school modules, unlimited roles and student records</span>
                    </li>
                    <li className="flex items-start gap-2.5">
                      <Check className="mt-1 h-4 w-4 shrink-0 text-primary" aria-hidden="true" />
                      <span>100% control on your own server with no hidden usage tracking</span>
                    </li>
                    <li className="flex items-start gap-2.5">
                      <Check className="mt-1 h-4 w-4 shrink-0 text-primary" aria-hidden="true" />
                      <span>Docs &amp; community forum help</span>
                    </li>
                  </ul>

                  <a
                    href={`${GITHUB_REPO_URL}#self-host`}
                    className="mt-7 inline-flex w-full items-center justify-center gap-2 rounded-md border border-control-border bg-background px-5 py-3 text-base font-semibold text-foreground transition-colors hover:bg-muted"
                  >
                    Self-Host Guide
                    <ArrowUpRight className="h-4 w-4" aria-hidden="true" />
                  </a>
                  <p className="mt-2.5 text-center text-[13px] text-subtle-ink">
                    Includes setup guide, updates, and full source code on GitHub.
                  </p>
                </div>

                {/* We Run It for You — Stamped cleanly with unclipped Pulli Kolam Official Seal */}
                <div className="relative flex flex-col rounded-xl border-2 border-primary bg-card p-7">
                  <div className="flex items-start justify-between gap-4">
                    <div>
                      <h3 className="text-[1.125rem] font-bold text-card-foreground">
                        We Run It for You
                      </h3>
                      <p className="mt-1 text-[13px] text-muted-foreground">
                        Up to 2,000 students · aya.shamik.app
                      </p>
                    </div>
                    <span className="shrink-0 rounded-full bg-accent px-3 py-1 text-[13px] font-semibold text-accent-foreground">
                      Pilot Free to 31 Mar
                    </span>
                  </div>

                  <div className="mt-5 flex items-center justify-between gap-4">
                    <div>
                      <p className="font-editorial tabular text-[2.25rem] font-semibold leading-tight tracking-tight text-card-foreground">
                        ₹3,000
                        <span className="ml-1.5 font-sans text-base font-medium text-muted-foreground">
                          / school / year
                        </span>
                      </p>
                      <p className="tabular mt-1 text-[13px] font-medium text-subtle-ink">
                        ₹250/month flat · Zero per-student rent
                      </p>
                    </div>
                    <img
                      src="/brand/aya-kolam-seal.svg"
                      alt=""
                      width={72}
                      height={72}
                      aria-hidden="true"
                      className="pointer-events-none hidden h-[72px] w-[72px] shrink-0 rotate-6 opacity-85 select-none sm:block"
                    />
                  </div>

                  <ul className="relative mt-6 flex-1 space-y-3 border-t border-border pt-6 text-base text-foreground">
                    <li className="flex items-start gap-2.5">
                      <Check className="mt-1 h-4 w-4 shrink-0 text-primary" aria-hidden="true" />
                      <span>All modules, unlimited teacher, parent, and student logins</span>
                    </li>
                    <li className="flex items-start gap-2.5">
                      <Check className="mt-1 h-4 w-4 shrink-0 text-primary" aria-hidden="true" />
                      <span>
                        250 MB document storage (hundreds of PDFs; expandable at exact cloud cost)
                      </span>
                    </li>
                    <li className="flex items-start gap-2.5">
                      <Check className="mt-1 h-4 w-4 shrink-0 text-primary" aria-hidden="true" />
                      <span>Free guided setup for our first 10 pilot schools + daily backups</span>
                    </li>
                    <li className="flex items-start gap-2.5">
                      <Check className="mt-1 h-4 w-4 shrink-0 text-primary" aria-hidden="true" />
                      <span>
                        Email ({SUPPORT_EMAIL}) &amp; forum support, 2-working-day reply target
                      </span>
                    </li>
                  </ul>

                  <button
                    type="button"
                    onClick={() => openPilotDialog('pilot')}
                    className="relative mt-7 inline-flex w-full items-center justify-center gap-2 rounded-md bg-[var(--cta-bg)] px-5 py-3 text-base font-semibold text-[var(--cta-fg)] transition-opacity hover:opacity-90"
                  >
                    Request a Pilot Spot
                    <ArrowUpRight className="h-4 w-4" aria-hidden="true" />
                  </button>
                  <p className="relative mt-2.5 text-center text-[13px] text-subtle-ink">
                    Opens a copyable email draft for Gmail, Outlook, or your mail app.
                  </p>
                </div>
              </div>

              <CostBreakdown />

              {/* Open Hairline Ledger: 3 Plain Promises (No Box Soup) */}
              <div className="mt-10 grid gap-8 border-t border-control-border/35 pt-8 md:grid-cols-3">
                {PRICING_PROMISES.map((promise) => (
                  <div key={promise.id}>
                    <h3 className="text-[1.125rem] font-bold text-foreground">{promise.title}</h3>
                    <p className="mt-2 text-base leading-relaxed text-muted-foreground">
                      {promise.detail}
                    </p>
                    {'actionLabel' in promise && promise.actionLabel ? (
                      <button
                        type="button"
                        onClick={() => openPilotDialog('free-seat')}
                        className="mt-3 inline-flex items-center gap-1 text-[13px] font-semibold text-primary underline-offset-4 hover:underline"
                      >
                        {promise.actionLabel}
                        <ArrowUpRight className="h-3.5 w-3.5" aria-hidden="true" />
                      </button>
                    ) : null}
                  </div>
                ))}
              </div>

              {/* 7-Day Pilot Rail */}
              <div id="pilot" className="mt-10 scroll-mt-28 border-t border-control-border/35 pt-8 md:scroll-mt-14">
                <p className="text-[13px] font-bold tracking-[0.09em] text-brass-text uppercase">
                  7-Day Single-Class Pilot
                </p>
                <div className="mt-4 grid gap-8 md:grid-cols-3">
                  {PILOT_STEPS.map((item) => (
                    <div key={item.step} className="space-y-1.5">
                      <p className="font-editorial tabular text-[1.125rem] font-semibold text-teak-text">
                        {item.step}
                      </p>
                      <h3 className="text-[1.125rem] font-bold text-foreground">{item.title}</h3>
                      <p className="text-[13px] leading-relaxed text-muted-foreground">
                        {item.detail}
                      </p>
                    </div>
                  ))}
                </div>
              </div>

              <p className="mt-8 text-[13px] leading-relaxed text-subtle-ink">
                Paid once a year by UPI or bank transfer with a plain receipt (currently below
                India’s GST threshold; 30 days’ notice if GST ever applies). WhatsApp and SMS alerts
                use your school’s own provider account at their direct rate (₹0 markup). If a
                renewal is unpaid after 30 days, your school switches to read-only mode — your data
                is never deleted, and full export always works.
              </p>
            </div>
          </section>

          {/* 8. Child Privacy & Founder Colophon (Asymmetric Open Bento) */}
          <section className="border-t border-border py-16 md:py-24">
            <div className="mx-auto max-w-6xl px-5 md:px-6">
              <div className="grid gap-12 lg:grid-cols-12">
                <div className="lg:col-span-7">
                  <p className="text-[13px] font-bold tracking-[0.1em] text-brass-text uppercase">
                    Child Safety &amp; DPDP Act 2023
                  </p>
                  <h2 className="font-editorial mt-2.5 text-[2rem] font-semibold leading-[1.15] tracking-tight text-foreground">
                    Built for children’s privacy and school ownership.
                  </h2>

                  <div className="mt-8 grid gap-x-8 gap-y-7 sm:grid-cols-2">
                    {PRIVACY_GUARANTEES.map((item) => {
                      const Icon = PRIVACY_ICONS[item.id]
                      return (
                        <article
                          key={item.id}
                          className="border-t border-control-border/35 pt-4"
                        >
                          <Icon className="h-5 w-5 text-primary" aria-hidden="true" />
                          <h3 className="mt-2.5 text-[1.125rem] font-bold text-foreground">
                            {item.title}
                          </h3>
                          <p className="mt-1.5 text-[13px] leading-relaxed text-muted-foreground">
                            {item.detail}
                          </p>
                        </article>
                      )
                    })}
                  </div>

                  <a
                    href="/privacy"
                    onClick={(event) => {
                      event.preventDefault()
                      navigate('/privacy')
                    }}
                    className="mt-8 inline-flex items-center gap-1.5 text-[13px] font-semibold text-primary underline-offset-4 hover:underline"
                  >
                    Read Privacy Policy
                    <ArrowUpRight className="h-4 w-4" aria-hidden="true" />
                  </a>
                </div>

                {/* Founder Colophon with Burnt Teak Pulli Kolam Stamp */}
                <div className="lg:col-span-5">
                  <div className="relative flex h-full flex-col justify-between overflow-hidden rounded-2xl border border-border bg-surface-subtle p-7">
                    <div className="space-y-4">
                      <img
                        src="/brand/aya-kolam-seal.svg"
                        alt="Aya School official Pulli Kolam seal"
                        width={76}
                        height={76}
                        className="h-[76px] w-[76px] opacity-90"
                      />
                      <h3 className="font-editorial text-[1.75rem] font-semibold leading-tight text-foreground">
                        Built &amp; maintained by Shamik Chodankar
                      </h3>
                      <p className="text-base leading-relaxed text-muted-foreground">
                        Independent software builder in Bharat. Every February we publish our real
                        hosting bills. If hosted service ever ends, your school gets at least 60
                        days’ written notice, a 1-click export of all records and documents, and a
                        plain guide so any local IT helper can run Aya for you.
                      </p>
                    </div>

                    <div className="mt-6 pt-4 border-t border-control-border/35">
                      <button
                        type="button"
                        onClick={handleCopyEmail}
                        className="inline-flex items-center gap-2 rounded-md border border-control-border bg-card px-4 py-2.5 text-[13px] font-semibold text-foreground transition-colors hover:bg-muted"
                      >
                        {emailCopyStatus === 'copied' ? (
                          <>
                            <Check className="h-4 w-4 text-primary" aria-hidden="true" />
                            <span>Copied {SUPPORT_EMAIL}</span>
                          </>
                        ) : emailCopyStatus === 'failed' ? (
                          <>
                            <AlertCircle className="h-4 w-4 text-teak-text" aria-hidden="true" />
                            <span className="select-all">Select: {SUPPORT_EMAIL}</span>
                          </>
                        ) : (
                          <>
                            <Copy className="h-4 w-4" aria-hidden="true" />
                            <span>{SUPPORT_EMAIL}</span>
                          </>
                        )}
                      </button>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </section>

          {/* 9. Ten-Item Hairline FAQ (No 10 Box Pills) */}
          <section
            id="faq"
            aria-labelledby="faq-heading"
            className="scroll-mt-28 border-t border-border bg-surface-subtle py-16 md:scroll-mt-14 md:py-24"
          >
            <div className="mx-auto max-w-3xl px-5 md:px-6">
              <div className="space-y-2.5">
                <p className="text-[13px] font-bold tracking-[0.1em] text-teak-text uppercase">
                  Common Questions
                </p>
                <h2
                  id="faq-heading"
                  className="font-editorial text-[2rem] font-semibold leading-[1.15] tracking-tight text-foreground"
                >
                  Frequently asked questions
                </h2>
              </div>

              <div className="mt-10 divide-y divide-control-border/40 border-y border-control-border/40">
                {FAQ_ITEMS.map((item, index) => (
                  <details key={item.id} open={index === 0}>
                    <summary className="faq-summary flex cursor-pointer items-center justify-between gap-4 py-5 text-left text-base font-semibold text-foreground hover:text-primary">
                      <span>{item.question}</span>
                      <ChevronDown
                        className="faq-chevron h-4 w-4 shrink-0 text-primary"
                        aria-hidden="true"
                      />
                    </summary>
                    <div className="pb-5 pr-8 text-base leading-relaxed text-muted-foreground">
                      {item.answer}
                    </div>
                  </details>
                ))}
              </div>
            </div>
          </section>
        </main>
      )}

      {/* 10. Grounded Full-Bleed Slateboard Green Footer (AGPL Section 13) */}
      <footer className="border-t border-brass/30 bg-slateboard text-chalkbone">
        <div className="mx-auto max-w-6xl px-5 py-14 md:px-6">
          <div className="grid gap-10 sm:grid-cols-2 lg:grid-cols-4">
            <div className="space-y-3">
              <a
                href="/"
                onClick={(event) => {
                  event.preventDefault()
                  navigate('/')
                }}
                className="inline-flex items-center gap-2.5 text-chalkbone"
              >
                <AyaLogo size={36} variant="display" />
                <span className="font-editorial text-[1.125rem] leading-none tracking-[-0.02em]">
                  <strong className="font-bold text-[#F5EFE6]">Aya</strong>{' '}
                  <span className="font-medium text-[#A3C2B0]/90">School</span>
                </span>
              </a>
              <p className="text-[13px] font-semibold tracking-[0.06em] text-brass uppercase">
                Teach. Learn. Manage.
              </p>
              <p className="text-[13px] leading-relaxed text-chalkbone/75">
                Open-source school platform licensed under AGPL-3.0-only.
              </p>
            </div>

            <div className="space-y-3">
              <h2 className="text-[13px] font-bold tracking-[0.08em] text-brass uppercase">
                Product
              </h2>
              <ul className="space-y-2 text-[13px] text-chalkbone/80">
                <li>
                  <a href={`${DEMO_BASE_URL}principal`} className="hover:text-chalkbone">
                    Try Live Demo
                  </a>
                </li>
                <li>
                  <a href={WEB_APP_URL} className="hover:text-chalkbone">
                    Open Web App
                  </a>
                </li>
                <li>
                  <a
                    href="/#download"
                    onClick={(event) => {
                      event.preventDefault()
                      navigate('#download')
                    }}
                    className="hover:text-chalkbone"
                  >
                    Download Apps
                  </a>
                </li>
                <li>
                  <a
                    href="/#pricing"
                    onClick={(event) => {
                      event.preventDefault()
                      navigate('#pricing')
                    }}
                    className="hover:text-chalkbone"
                  >
                    Pricing
                  </a>
                </li>
                <li>
                  <a
                    href="/#pilot"
                    onClick={(event) => {
                      event.preventDefault()
                      navigate('#pilot')
                    }}
                    className="hover:text-chalkbone"
                  >
                    7-Day Pilot Guide
                  </a>
                </li>
              </ul>
            </div>

            <div className="space-y-3">
              <h2 className="text-[13px] font-bold tracking-[0.08em] text-brass uppercase">
                Open Source
              </h2>
              <ul className="space-y-2 text-[13px] text-chalkbone/80">
                <li>
                  <a href={GITHUB_REPO_URL} className="font-semibold text-chalkbone hover:text-brass">
                    Source Code (AGPL-3.0)
                  </a>
                </li>
                <li>
                  <a href={DOCS_URL} className="hover:text-chalkbone">
                    Docs &amp; PDFs
                  </a>
                </li>
                <li>
                  <a
                    href={`${GITHUB_REPO_URL}/tree/main/deploy/self-host`}
                    className="hover:text-chalkbone"
                  >
                    Self-Host Kit
                  </a>
                </li>
                <li>
                  <a
                    href={`${GITHUB_REPO_URL}/blob/main/docs/project/SERVICES.md`}
                    className="hover:text-chalkbone"
                  >
                    Open-Books Ledger
                  </a>
                </li>
                <li>
                  <a href={`${GITHUB_REPO_URL}/discussions`} className="hover:text-chalkbone">
                    Community Discussions
                  </a>
                </li>
              </ul>
            </div>

            <div className="space-y-3">
              <h2 className="text-[13px] font-bold tracking-[0.08em] text-brass uppercase">
                Legal &amp; Contact
              </h2>
              <ul className="space-y-2 text-[13px] text-chalkbone/80">
                <li>
                  <a
                    href="/privacy"
                    onClick={(event) => {
                      event.preventDefault()
                      navigate('/privacy')
                    }}
                    className="hover:text-chalkbone"
                  >
                    Privacy Policy
                  </a>
                </li>
                <li>
                  <a
                    href="/terms"
                    onClick={(event) => {
                      event.preventDefault()
                      navigate('/terms')
                    }}
                    className="hover:text-chalkbone"
                  >
                    Hosted Terms
                  </a>
                </li>
                <li>
                  <a
                    href={`${GITHUB_REPO_URL}/blob/main/docs/legal/SCHOOL_DPA_AND_PRIVACY.md`}
                    className="hover:text-chalkbone"
                  >
                    School DPA
                  </a>
                </li>
                <li>
                  <a
                    href={`mailto:${SUPPORT_EMAIL}`}
                    className="font-semibold text-brass hover:underline"
                  >
                    {SUPPORT_EMAIL}
                  </a>
                </li>
              </ul>
            </div>
          </div>

          <div className="mt-10 border-t border-brass/25 pt-6 text-[13px] leading-relaxed text-chalkbone/75">
            © 2026 Shamik Chodankar · Aya School. Source code available under AGPL-3.0-only at{' '}
            <a
              href={GITHUB_REPO_URL}
              className="font-semibold text-chalkbone underline underline-offset-2 hover:text-brass"
            >
              github.com/Shamik07/aya-school
            </a>{' '}
            (AGPL Section 13 Corresponding Source).
          </div>
        </div>
      </footer>

      <PilotDialog
        open={dialogState.open}
        kind={dialogState.kind}
        onClose={() => setDialogState((prev) => ({ ...prev, open: false }))}
      />
    </div>
  )
}
