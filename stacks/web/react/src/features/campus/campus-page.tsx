import { Link } from 'react-router-dom'
import { ArrowLeft, Building2, CheckCircle2, Database, Layers, Server, ShieldCheck } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card'

const CAMPUS_MODULES = [
  { name: 'Attendance & Daily Roll', detail: 'Hourly, period-wise, and staff attendance with defaulter reports.' },
  { name: 'Fees & Transparent Ledger', detail: 'Zero hidden gateway or migration markups; clean receipt tracking.' },
  { name: 'Exams, Quizzes & Report Cards', detail: 'NEP-ready marksheets, question banks, and progress tracking.' },
  { name: 'Timetable & Substitutions', detail: 'Division schedules, teacher load balancing, and leave coverage.' },
  { name: 'Safe School Community', detail: 'Role-scoped announcements, clubs, events, and parent updates.' },
  { name: 'HR, Payroll & Transport', detail: 'Employee salary packages, workflows, library, and bus GPS.' },
]

export function CampusPage() {
  return (
    <div className="min-h-screen bg-background text-foreground">
      <header className="border-b border-border bg-card">
        <div className="mx-auto flex h-16 max-w-6xl items-center justify-between gap-4 px-4 sm:px-6">
          <div className="flex items-center gap-3">
            <Link to="/" className="flex items-center gap-2 text-base font-semibold tracking-tight">
              <span className="inline-flex h-8 w-8 items-center justify-center rounded-md bg-primary text-sm font-bold text-primary-foreground">
                A
              </span>
              <span>Aya Campus</span>
            </Link>
            <span className="hidden rounded-full border border-border bg-secondary px-2.5 py-0.5 text-xs font-medium text-secondary-foreground sm:inline">
              Free / Anti-Predatory School OS
            </span>
          </div>
          <div className="flex items-center gap-2">
            <Button variant="ghost" size="sm" asChild>
              <Link to="/learn">Switch to Aya Learn</Link>
            </Button>
            <Button variant="outline" size="sm" asChild>
              <Link to="/">
                <ArrowLeft className="mr-1.5 h-3.5 w-3.5" aria-hidden="true" />
                Home
              </Link>
            </Button>
          </div>
        </div>
      </header>

      <main id="main-content" tabIndex={-1} className="mx-auto max-w-6xl space-y-8 px-4 py-10 sm:px-6">
        <section className="max-w-3xl">
          <h1 className="text-3xl font-bold tracking-tight sm:text-4xl">
            Honest school infrastructure — free for small schools &amp; co-ops.
          </h1>
          <p className="mt-3 text-base text-muted-foreground">
            Built to replace predatory EdTech lock-in. Aya Campus revives Aya&apos;s battle-tested 330-table school ERP
            in a self-hostable ARM64 Docker stack, with incremental migration to Rust gRPC and Flutter.
          </p>
        </section>

        <section aria-label="Legacy core readiness" className="grid gap-4 sm:grid-cols-3">
          <Card>
            <CardHeader className="pb-2">
              <CardDescription className="flex items-center gap-2">
                <Database className="h-4 w-4 text-primary" aria-hidden="true" />
                Verified Schema
              </CardDescription>
              <CardTitle className="text-2xl">330 Tables</CardTitle>
            </CardHeader>
            <CardContent className="text-xs text-muted-foreground">
              760 foreign keys imported cleanly into ARM64 MySQL 8.0.
            </CardContent>
          </Card>

          <Card>
            <CardHeader className="pb-2">
              <CardDescription className="flex items-center gap-2">
                <Layers className="h-4 w-4 text-primary" aria-hidden="true" />
                API Surface
              </CardDescription>
              <CardTitle className="text-2xl">788 Routes</CardTitle>
            </CardHeader>
            <CardContent className="text-xs text-muted-foreground">
              60 Slim 3 modules serving 10 school roles; smoke tests green.
            </CardContent>
          </Card>

          <Card>
            <CardHeader className="pb-2">
              <CardDescription className="flex items-center gap-2">
                <Server className="h-4 w-4 text-primary" aria-hidden="true" />
                Deployment Target
              </CardDescription>
              <CardTitle className="text-2xl">Oracle ARM64</CardTitle>
            </CardHeader>
            <CardContent className="text-xs text-muted-foreground">
              Docker Compose + Caddy automatic HTTPS for aya.shamik.app.
            </CardContent>
          </Card>
        </section>

        <section aria-label="Core school modules">
          <h2 className="text-xl font-semibold tracking-tight">Core Institutional Modules</h2>
          <div className="mt-4 grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
            {CAMPUS_MODULES.map((mod) => (
              <Card key={mod.name}>
                <CardHeader className="pb-2">
                  <CardTitle className="flex items-center gap-2 text-base">
                    <CheckCircle2 className="h-4 w-4 shrink-0 text-primary" aria-hidden="true" />
                    {mod.name}
                  </CardTitle>
                </CardHeader>
                <CardContent className="text-sm text-muted-foreground">{mod.detail}</CardContent>
              </Card>
            ))}
          </div>
        </section>

        <Card className="border-primary/25 bg-card">
          <CardContent className="flex flex-col items-start justify-between gap-4 p-6 sm:flex-row sm:items-center">
            <div className="space-y-1">
              <p className="flex items-center gap-2 text-sm font-semibold">
                <ShieldCheck className="h-4 w-4 text-primary" aria-hidden="true" />
                Zero-Surprise Promise
              </p>
              <p className="text-sm text-muted-foreground">
                No per-SMS markups, no surprise data-migration fees, and full CSV/SQL data ownership from day one.
              </p>
            </div>
            <Button asChild>
              <Link to="/learn">
                <Building2 className="mr-2 h-4 w-4" aria-hidden="true" />
                Try Aya Learn Studio
              </Link>
            </Button>
          </CardContent>
        </Card>
      </main>
    </div>
  )
}
