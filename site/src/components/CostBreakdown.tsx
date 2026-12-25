import { useState } from 'react'

/**
 * Calm, honest cost-recovery estimator grounded in D12 (₹3,000/yr flat:
 * ~₹2,100 server/backups/domain + ~₹900 safety reserve = 70% / 30%)
 * and D13 (free hosted seat eligible under 100 students, 1:3 ratio).
 */
export function CostBreakdown() {
  const [students, setStudents] = useState(400)
  const isFreeEligible = students < 100
  const ayaPerStudent = Math.round((3000 / students) * 10) / 10
  const exampleAnnualCost = students * 75

  const valueText = isFreeEligible
    ? `${students} students — free hosted seat eligible`
    : `${students} students — ₹${ayaPerStudent.toFixed(ayaPerStudent < 10 ? 1 : 0)} per student per year`

  return (
    <div className="mt-8 rounded-lg border border-border bg-card p-6 md:p-7">
      <div className="grid items-center gap-8 lg:grid-cols-12">
        <div className="space-y-4 lg:col-span-6">
          <div className="flex items-baseline justify-between gap-4">
            <label
              htmlFor="school-size-slider"
              className="text-[1.125rem] font-bold text-card-foreground"
            >
              See your school’s cost
            </label>
            <span className="tabular text-[1.125rem] font-bold text-primary">
              {students.toLocaleString('en-IN')} students
            </span>
          </div>

          <input
            id="school-size-slider"
            type="range"
            min={50}
            max={2000}
            step={50}
            value={students}
            aria-valuetext={valueText}
            onChange={(event) => setStudents(Number(event.target.value))}
            className="aya-range h-2 w-full cursor-pointer rounded-full bg-muted"
          />

          <div className="flex justify-between text-[13px] font-medium text-subtle-ink">
            <span>50</span>
            <span>500</span>
            <span>1,000</span>
            <span>1,500</span>
            <span>2,000</span>
          </div>

          <p className="text-[13px] leading-relaxed text-muted-foreground">
            Compare honestly: typical per-student fee in Bharat of{' '}
            <strong className="tabular text-card-foreground">₹75/student/year</strong> would cost{' '}
            <strong className="tabular text-card-foreground">
              ₹{exampleAnnualCost.toLocaleString('en-IN')}/yr
            </strong>{' '}
            at {students.toLocaleString('en-IN')} students.
          </p>
        </div>

        <div className="space-y-4 lg:col-span-6">
          <div className="grid gap-3 sm:grid-cols-2">
            <div className="rounded-md border border-border bg-background p-4">
              <p className="text-[13px] font-medium text-subtle-ink">Hosted Aya School</p>
              <p className="tabular mt-1 text-[2rem] font-bold leading-tight text-card-foreground">
                {isFreeEligible ? '₹0' : '₹3,000'}
              </p>
              <p className="mt-1 text-[13px] text-muted-foreground">
                {isFreeEligible
                  ? 'Request a free seat (limited spots)'
                  : `₹${ayaPerStudent.toFixed(ayaPerStudent < 10 ? 1 : 0)} per student / year`}
              </p>
            </div>
            <div className="rounded-md border border-border bg-background p-4">
              <p className="text-[13px] font-medium text-subtle-ink">Profit &amp; founder pay</p>
              <p className="tabular mt-1 text-[2rem] font-bold leading-tight text-primary">₹0</p>
              <p className="mt-1 text-[13px] text-muted-foreground">Time donated · Open books</p>
            </div>
          </div>

          {/* Where ₹3,000 goes (70% server / 30% safety reserve) */}
          <div>
            <div className="flex justify-between text-[13px] font-medium text-foreground">
              <span>Where every ₹3,000 goes</span>
              <span className="tabular text-muted-foreground">Server 70% · Reserve 30%</span>
            </div>
            <div
              className="mt-2 flex h-3 w-full overflow-hidden rounded-full bg-muted"
              role="img"
              aria-label="70 percent server, backups, and domain (~2,100 rupees); 30 percent safety reserve (~900 rupees); 0 percent profit"
            >
              <div className="h-full bg-primary" style={{ width: '70%' }} />
              <div className="h-full bg-brass" style={{ width: '30%' }} />
            </div>
            <p className="mt-1.5 text-[13px] text-subtle-ink">
              ~₹2,100 server, backups &amp; domain + ~₹900 safety reserve (price drops if reserve
              passes 6 months).
            </p>
          </div>
        </div>
      </div>
    </div>
  )
}
