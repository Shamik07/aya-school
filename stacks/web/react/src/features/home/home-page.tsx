import { Link } from 'react-router-dom'
import { ArrowRight, BookOpen, Building2, Compass, ShieldCheck, Sparkles } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card'

export function HomePage() {
  return (
    <div className="min-h-screen bg-background text-foreground">
      <header className="border-b border-border bg-card">
        <div className="mx-auto flex h-16 max-w-6xl items-center justify-between gap-4 px-4 sm:px-6">
          <Link to="/" className="flex items-center gap-2 text-lg font-semibold tracking-tight">
            <span className="inline-flex h-8 w-8 items-center justify-center rounded-md bg-primary text-sm font-bold text-primary-foreground">
              A
            </span>
            <span>Aya</span>
          </Link>
          <nav aria-label="Primary workspaces" className="flex items-center gap-2">
            <Button variant="ghost" size="sm" asChild>
              <Link to="/learn">Aya Learn</Link>
            </Button>
            <Button variant="ghost" size="sm" asChild>
              <Link to="/campus">Aya Campus</Link>
            </Button>
            <Button size="sm" asChild>
              <Link to="/learn">Explore Mastery Graph</Link>
            </Button>
          </nav>
        </div>
      </header>

      <main id="main-content" tabIndex={-1} className="mx-auto max-w-6xl px-4 py-12 sm:px-6 sm:py-16">
        <section className="mx-auto max-w-3xl text-center">
          <p className="inline-flex items-center gap-2 rounded-full border border-border bg-secondary px-3 py-1 text-xs font-medium text-secondary-foreground">
            <Sparkles className="h-3.5 w-3.5" aria-hidden="true" />
            Anti-predatory education · Two workspaces, one mission
          </p>
          <h1 className="mt-6 text-4xl font-bold tracking-tight sm:text-5xl">
            Mastery-first learning for Bharat, without the coaching circus.
          </h1>
          <p className="mt-4 text-base text-muted-foreground sm:text-lg">
            Aya brings together a next-gen AI mastery &amp; homeschooling studio alongside a free, transparent school OS
            built on 330 proven workflows.
          </p>
          <div className="mt-8 flex flex-wrap items-center justify-center gap-3">
            <Button size="lg" asChild>
              <Link to="/learn">
                Open Aya Learn Studio
                <ArrowRight className="ml-2 h-4 w-4" aria-hidden="true" />
              </Link>
            </Button>
            <Button variant="outline" size="lg" asChild>
              <Link to="/campus">Explore Aya Campus (Free School OS)</Link>
            </Button>
          </div>
        </section>

        <section aria-label="Choose your workspace" className="mt-16 grid gap-6 md:grid-cols-2">
          <Card className="flex flex-col justify-between border-primary/30">
            <CardHeader>
              <div className="mb-3 inline-flex h-10 w-10 items-center justify-center rounded-lg bg-primary/10 text-primary">
                <Compass className="h-5 w-5" aria-hidden="true" />
              </div>
              <CardTitle className="text-xl">Workspace 1 · Aya Learn</CardTitle>
              <CardDescription>
                AI-native Mastery Graph, Learn-Your-Way textbooks, and homeschooling / certification readiness.
              </CardDescription>
            </CardHeader>
            <CardContent className="space-y-4">
              <ul className="space-y-2 text-sm text-muted-foreground">
                <li className="flex items-start gap-2">
                  <BookOpen className="mt-0.5 h-4 w-4 shrink-0 text-primary" aria-hidden="true" />
                  <span>1,810 open concepts &amp; 3,796 prerequisite links aligned with NCERT &amp; CBSE.</span>
                </li>
                <li className="flex items-start gap-2">
                  <Sparkles className="mt-0.5 h-4 w-4 shrink-0 text-primary" aria-hidden="true" />
                  <span>Personalize any chapter by reading level, personal interest, mind map, audio, and quiz.</span>
                </li>
                <li className="flex items-start gap-2">
                  <ShieldCheck className="mt-0.5 h-4 w-4 shrink-0 text-primary" aria-hidden="true" />
                  <span>Track readiness for NIOS, CBSE Private, IGCSE, and verifiable skill portfolios.</span>
                </li>
              </ul>
              <Button className="w-full" asChild>
                <Link to="/learn">
                  Launch Aya Learn
                  <ArrowRight className="ml-2 h-4 w-4" aria-hidden="true" />
                </Link>
              </Button>
            </CardContent>
          </Card>

          <Card className="flex flex-col justify-between">
            <CardHeader>
              <div className="mb-3 inline-flex h-10 w-10 items-center justify-center rounded-lg bg-secondary text-secondary-foreground">
                <Building2 className="h-5 w-5" aria-hidden="true" />
              </div>
              <CardTitle className="text-xl">Workspace 2 · Aya Campus</CardTitle>
              <CardDescription>
                Free / ultra-low-cost School &amp; Micro-School OS with zero hidden SMS, migration, or lock-in fees.
              </CardDescription>
            </CardHeader>
            <CardContent className="space-y-4">
              <ul className="space-y-2 text-sm text-muted-foreground">
                <li className="flex items-start gap-2">
                  <ShieldCheck className="mt-0.5 h-4 w-4 shrink-0 text-foreground" aria-hidden="true" />
                  <span>Backed by Aya&apos;s proven 330-table ERP core (attendance, fees, timetables, exams, HR).</span>
                </li>
                <li className="flex items-start gap-2">
                  <Building2 className="mt-0.5 h-4 w-4 shrink-0 text-foreground" aria-hidden="true" />
                  <span>10 role-based experiences for principals, teachers, parents, students, and co-ops.</span>
                </li>
                <li className="flex items-start gap-2">
                  <Compass className="mt-0.5 h-4 w-4 shrink-0 text-foreground" aria-hidden="true" />
                  <span>Self-hostable ARM64 Docker stack, incrementally migrating to Rust gRPC + Flutter.</span>
                </li>
              </ul>
              <Button variant="outline" className="w-full" asChild>
                <Link to="/campus">
                  Open Aya Campus
                  <ArrowRight className="ml-2 h-4 w-4" aria-hidden="true" />
                </Link>
              </Button>
            </CardContent>
          </Card>
        </section>
      </main>
    </div>
  )
}
