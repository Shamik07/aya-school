import { useState } from 'react'
import { Check, X } from 'lucide-react'
import { AyaLogo } from '@/components/AyaLogo'

const SAMPLE_STUDENTS = [
  { id: 'aarav', roll: '01', name: 'Aarav K.' },
  { id: 'meera', roll: '02', name: 'Meera P.' },
  { id: 'rohan', roll: '03', name: 'Rohan S.' },
  { id: 'diya', roll: '04', name: 'Diya N.' },
] as const

/**
 * Calm Chalkbone stationery card with a Slateboard Green masthead and flat
 * hairline-divided register rows — zero nested frosted boxes.
 */
export function HeroDemoCard() {
  const [absentIds, setAbsentIds] = useState<string[]>([])

  const toggleStudent = (id: string) => {
    setAbsentIds((prev) =>
      prev.includes(id) ? prev.filter((item) => item !== id) : [...prev, id],
    )
  }

  const totalSample = 32
  const presentCount = totalSample - absentIds.length
  const attendancePct = ((presentCount / totalSample) * 100).toFixed(1)

  return (
    <aside aria-label="Interactive Aya Demo Academy snapshot">
      <div className="overflow-hidden rounded-xl border border-border bg-card shadow-[0_14px_34px_-16px_rgba(14,58,43,0.16)] dark:shadow-none">
        {/* Slim Slateboard Green masthead */}
        <div className="flex items-center justify-between gap-3 bg-slateboard px-5 py-5 text-chalkbone sm:px-6">
          <div className="flex items-center gap-3">
            <AyaLogo size={44} variant="display" />
            <div className="min-w-0">
              <p className="text-[13px] font-bold tracking-[0.06em] text-brass uppercase whitespace-nowrap">
                Demo Academy
              </p>
              <p className="mt-0.5 text-[1.125rem] font-bold tracking-tight text-chalkbone whitespace-nowrap">
                Grade 5 · 5-A
              </p>
            </div>
          </div>

          <div className="shrink-0 text-right">
            <p className="tabular text-[2rem] font-bold leading-none text-chalkbone">
              {attendancePct}%
            </p>
            <p className="mt-1 text-[13px] font-medium text-chalkbone/80">Today</p>
          </div>
        </div>

        {/* Section strip */}
        <div className="flex items-center justify-between gap-3 border-b border-border px-6 py-3.5">
          <span className="text-[13px] font-semibold text-muted-foreground">
            Tap a row to mark absent
          </span>
          <span className="tabular rounded-full bg-secondary px-2.5 py-0.5 text-[13px] font-semibold text-secondary-foreground">
            {presentCount}/{totalSample} Present
          </span>
        </div>

        {/* Flat hairline-divided register rows */}
        <div className="divide-y divide-border">
          {SAMPLE_STUDENTS.map((student) => {
            const isAbsent = absentIds.includes(student.id)
            return (
              <button
                key={student.id}
                type="button"
                aria-pressed={isAbsent}
                onClick={() => toggleStudent(student.id)}
                className="flex w-full items-center justify-between gap-3 px-6 py-3.5 text-left transition-colors hover:bg-surface-subtle/60"
              >
                <span className="flex items-center gap-3.5">
                  <span className="tabular text-[13px] font-semibold text-subtle-ink">
                    {student.roll}
                  </span>
                  <span className="text-base font-semibold text-card-foreground">
                    {student.name}
                  </span>
                </span>

                {isAbsent ? (
                  <span className="inline-flex min-w-[5.5rem] items-center justify-center gap-1.5 rounded-full bg-teak-fill px-3 py-1 text-[13px] font-semibold text-chalkbone">
                    <X className="h-3.5 w-3.5" aria-hidden="true" />
                    <span>Absent</span>
                  </span>
                ) : (
                  <span className="inline-flex min-w-[5.5rem] items-center justify-center gap-1.5 rounded-full bg-secondary px-3 py-1 text-[13px] font-semibold text-secondary-foreground">
                    <Check className="h-3.5 w-3.5" aria-hidden="true" />
                    <span>Present</span>
                  </span>
                )}
              </button>
            )
          })}
        </div>

        {/* Quiet paper footer */}
        <div className="flex flex-wrap items-center justify-between gap-2 border-t border-border bg-surface-subtle/60 px-6 py-3 text-[13px] font-medium text-muted-foreground">
          <span>2-tap register · Instant parent alert</span>
          <span className="tabular text-subtle-ink">Sample resets 03:30 IST</span>
        </div>
      </div>
    </aside>
  )
}
