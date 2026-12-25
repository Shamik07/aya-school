import { ArrowLeft, Mail } from 'lucide-react'
import { GITHUB_REPO_URL, SUPPORT_EMAIL } from '@/data/landingContent'
import type { LegalDocument } from '@/data/legalContent'

interface LegalPageProps {
  doc: LegalDocument
  activeRoute: '/privacy' | '/terms'
  onNavigate: (path: string) => void
}

export function LegalPage({ doc, activeRoute, onNavigate }: LegalPageProps) {
  return (
    <main id="top" className="mx-auto max-w-3xl px-6 py-12 md:py-16">
      <div className="mb-8 flex flex-wrap items-center justify-between gap-4">
        <a
          href="/"
          onClick={(event) => {
            event.preventDefault()
            onNavigate('/')
          }}
          className="inline-flex items-center gap-2 rounded-md border border-control-border bg-card px-3.5 py-2 text-[13px] font-semibold text-foreground transition-colors hover:bg-muted"
        >
          <ArrowLeft className="h-4 w-4" aria-hidden="true" />
          Back to Aya School
        </a>

        <nav aria-label="Legal documents" className="flex items-center gap-2 text-sm">
          <a
            href="/privacy"
            onClick={(event) => {
              event.preventDefault()
              onNavigate('/privacy')
            }}
            aria-current={activeRoute === '/privacy' ? 'page' : undefined}
            className={`rounded-md px-3 py-1.5 font-medium transition-colors ${
              activeRoute === '/privacy'
                ? 'bg-primary text-primary-foreground'
                : 'text-muted-foreground hover:bg-muted hover:text-foreground'
            }`}
          >
            Privacy Policy
          </a>
          <a
            href="/terms"
            onClick={(event) => {
              event.preventDefault()
              onNavigate('/terms')
            }}
            aria-current={activeRoute === '/terms' ? 'page' : undefined}
            className={`rounded-md px-3 py-1.5 font-medium transition-colors ${
              activeRoute === '/terms'
                ? 'bg-primary text-primary-foreground'
                : 'text-muted-foreground hover:bg-muted hover:text-foreground'
            }`}
          >
            Hosted Terms
          </a>
        </nav>
      </div>

      <article className="rounded-lg border border-control-border/40 bg-card p-6 md:p-10">
        <p className="tabular text-[13px] font-bold tracking-[0.08em] text-teak-text uppercase">
          Last updated: {doc.lastUpdated} · {SUPPORT_EMAIL}
        </p>
        <h1 className="mt-3 text-[2rem] font-bold tracking-tight text-card-foreground md:text-[2.25rem]">
          {doc.title}
        </h1>
        <p className="mt-4 text-base leading-relaxed text-muted-foreground">{doc.intro}</p>

        <div className="mt-8 space-y-8 border-t border-border pt-8">
          {doc.sections.map((section) => (
            <section key={section.id} id={section.id} className="scroll-mt-24 space-y-3">
              <h2 className="text-xl font-bold tracking-tight text-card-foreground">
                {section.heading}
              </h2>
              {section.paragraphs?.map((paragraph) => (
                <p
                  key={paragraph}
                  className="text-sm leading-relaxed text-muted-foreground md:text-base"
                >
                  {paragraph}
                </p>
              ))}
              {section.bullets ? (
                <ul className="space-y-2.5 pl-5 text-sm leading-relaxed text-muted-foreground list-disc md:text-base">
                  {section.bullets.map((bullet) => (
                    <li key={`${bullet.lead ?? ''}-${bullet.text}`}>
                      {bullet.lead ? (
                        <strong className="font-semibold text-card-foreground">
                          {bullet.lead}{' '}
                        </strong>
                      ) : null}
                      <span>{bullet.text}</span>
                    </li>
                  ))}
                </ul>
              ) : null}
            </section>
          ))}
        </div>

        <div className="mt-10 flex flex-wrap items-center justify-between gap-4 border-t border-border pt-6 text-sm">
          <a
            href={`mailto:${SUPPORT_EMAIL}`}
            className="inline-flex items-center gap-2 font-semibold text-primary hover:underline"
          >
            <Mail className="h-4 w-4" aria-hidden="true" />
            {SUPPORT_EMAIL}
          </a>
          <a
            href={`${GITHUB_REPO_URL}/blob/main/docs/legal/SCHOOL_DPA_AND_PRIVACY.md`}
            className="font-medium text-muted-foreground underline-offset-4 hover:text-foreground hover:underline"
          >
            View School Data Processing Agreement (DPA)
          </a>
        </div>
      </article>
    </main>
  )
}
