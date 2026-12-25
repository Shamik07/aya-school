import { useEffect, useRef, useState } from 'react'
import { AlertCircle, Check, Copy, Mail, X } from 'lucide-react'
import { SUPPORT_EMAIL } from '@/data/landingContent'

export type PilotRequestKind = 'pilot' | 'free-seat'

interface PilotDialogProps {
  open: boolean
  kind: PilotRequestKind
  onClose: () => void
}

type CopyFeedback = {
  target: 'email' | 'draft'
  status: 'copied' | 'failed'
} | null

/**
 * Zero-dependency native <dialog> that prepares a clean email draft so principals
 * on webmail, WhatsApp in-app browsers, or office PCs without a mail app never hit a dead end.
 */
export function PilotDialog({ open, kind, onClose }: PilotDialogProps) {
  const dialogRef = useRef<HTMLDialogElement | null>(null)
  const draftRef = useRef<HTMLPreElement | null>(null)
  const timerRef = useRef<number | null>(null)
  const [schoolName, setSchoolName] = useState('')
  const [cityState, setCityState] = useState('')
  const [students, setStudents] = useState('350')
  const [role, setRole] = useState('Principal')
  const [copyState, setCopyState] = useState<CopyFeedback>(null)

  useEffect(() => {
    const el = dialogRef.current
    if (!el) return
    if (open) {
      if (!el.open) {
        if (typeof el.showModal === 'function') el.showModal()
        else el.setAttribute('open', '')
      }
    } else if (el.open) {
      if (typeof el.close === 'function') el.close()
      else el.removeAttribute('open')
    }
  }, [open])

  useEffect(() => {
    return () => {
      if (timerRef.current !== null) window.clearTimeout(timerRef.current)
    }
  }, [])

  const isFreeSeat = kind === 'free-seat'
  const subject = isFreeSeat
    ? 'Aya School Free Hosted Seat Request'
    : 'Aya School Pilot Request'
  const draftBody = [
    `Hello Shamik,`,
    ``,
    isFreeSeat
      ? `We would like to request a ₹0 free hosted seat on Aya School.`
      : `We would like to request a free pilot spot on Aya School (free until 31 March 2027).`,
    ``,
    `School Name: ${schoolName.trim() || '[Your school name]'}`,
    `City / State: ${cityState.trim() || '[City, State]'}`,
    `Approx. Students: ${students.trim() || '[Student count]'}`,
    `Your Role: ${role.trim() || 'Principal'}`,
    isFreeSeat ? `Eligibility: [Government / NGO / Under 100 students]` : ``,
    ``,
    `Thank you!`,
  ]
    .filter((line, idx, arr) => !(line === '' && arr[idx - 1] === ''))
    .join('\n')

  const mailtoHref = `mailto:${SUPPORT_EMAIL}?subject=${encodeURIComponent(subject)}&body=${encodeURIComponent(draftBody)}`

  const copyText = async (value: string, target: 'email' | 'draft') => {
    if (timerRef.current !== null) window.clearTimeout(timerRef.current)
    try {
      await navigator.clipboard.writeText(value)
      setCopyState({ target, status: 'copied' })
    } catch {
      setCopyState({ target, status: 'failed' })
      if (target === 'draft' && draftRef.current && typeof window.getSelection === 'function') {
        const range = document.createRange()
        range.selectNodeContents(draftRef.current)
        const selection = window.getSelection()
        selection?.removeAllRanges()
        selection?.addRange(range)
      }
    }
    timerRef.current = window.setTimeout(() => setCopyState(null), 2600)
  }

  return (
    <dialog
      ref={dialogRef}
      onClose={onClose}
      onClick={(event) => {
        if (event.target === dialogRef.current) onClose()
      }}
      aria-labelledby="pilot-dialog-title"
      className="pilot-dialog m-auto w-[calc(100%-2rem)] max-w-lg rounded-xl border border-control-border bg-card p-0 text-card-foreground shadow-lg"
    >
      <div className="p-6">
        <div className="flex items-start justify-between gap-4 border-b border-border pb-4">
          <div>
            <p className="text-[13px] font-bold tracking-[0.08em] text-teak-text uppercase">
              {isFreeSeat ? 'Free Hosted Seat · On Request' : 'Free Pilot Until 31 March 2027'}
            </p>
            <h2
              id="pilot-dialog-title"
              className="mt-1 text-[1.125rem] font-bold text-card-foreground"
            >
              {isFreeSeat ? 'Request a ₹0 free seat' : 'Prepare your pilot email'}
            </h2>
          </div>
          <button
            type="button"
            onClick={onClose}
            aria-label="Close dialog"
            className="inline-flex h-10 w-10 shrink-0 items-center justify-center rounded-md border border-control-border bg-background text-foreground transition-colors hover:bg-muted"
          >
            <X className="h-4 w-4" aria-hidden="true" />
          </button>
        </div>

        <p className="mt-4 text-[13px] leading-relaxed text-muted-foreground">
          Nothing you type here is sent or saved. Fill these optional details to copy a ready email
          for Gmail, Outlook, or any mail app. We reply within 2 working days.
        </p>

        <div className="mt-4 grid gap-3 sm:grid-cols-2">
          <label className="block space-y-1 text-[13px] font-medium text-foreground">
            <span>School name</span>
            <input
              type="text"
              value={schoolName}
              onChange={(event) => setSchoolName(event.target.value)}
              placeholder="e.g. Vidya Mandir School"
              className="w-full rounded-md border border-control-border bg-background px-3 py-2 text-base text-foreground placeholder:text-subtle-ink"
            />
          </label>
          <label className="block space-y-1 text-[13px] font-medium text-foreground">
            <span>City / State</span>
            <input
              type="text"
              value={cityState}
              onChange={(event) => setCityState(event.target.value)}
              placeholder="e.g. Pune, Maharashtra"
              className="w-full rounded-md border border-control-border bg-background px-3 py-2 text-base text-foreground placeholder:text-subtle-ink"
            />
          </label>
          <label className="block space-y-1 text-[13px] font-medium text-foreground">
            <span>Approx. students</span>
            <input
              type="text"
              inputMode="numeric"
              value={students}
              onChange={(event) => setStudents(event.target.value)}
              className="tabular w-full rounded-md border border-control-border bg-background px-3 py-2 text-base text-foreground"
            />
          </label>
          <label className="block space-y-1 text-[13px] font-medium text-foreground">
            <span>Your role</span>
            <input
              type="text"
              value={role}
              onChange={(event) => setRole(event.target.value)}
              className="w-full rounded-md border border-control-border bg-background px-3 py-2 text-base text-foreground"
            />
          </label>
        </div>

        <div className="mt-4 rounded-md border border-border bg-background p-3">
          <div className="flex flex-wrap items-center justify-between gap-2 border-b border-border pb-2 text-[13px]">
            <span className="select-all font-semibold text-foreground">To: {SUPPORT_EMAIL}</span>
            <button
              type="button"
              onClick={() => copyText(SUPPORT_EMAIL, 'email')}
              className="inline-flex items-center gap-1.5 rounded-md border border-control-border bg-card px-2.5 py-1 text-[13px] font-semibold text-foreground hover:bg-muted"
            >
              {copyState?.target === 'email' && copyState.status === 'copied' ? (
                <>
                  <Check className="h-3.5 w-3.5 text-primary" aria-hidden="true" />
                  <span>Email copied</span>
                </>
              ) : copyState?.target === 'email' && copyState.status === 'failed' ? (
                <>
                  <AlertCircle className="h-3.5 w-3.5 text-teak-text" aria-hidden="true" />
                  <span>Select &amp; copy</span>
                </>
              ) : (
                <>
                  <Copy className="h-3.5 w-3.5" aria-hidden="true" />
                  <span>Copy email</span>
                </>
              )}
            </button>
          </div>
          <pre
            ref={draftRef}
            className="mt-2 max-h-64 overflow-y-auto whitespace-pre-wrap select-text font-sans text-[13px] leading-relaxed text-muted-foreground"
          >
            {draftBody}
          </pre>
        </div>

        <div className="mt-5 grid gap-3 sm:grid-cols-2">
          <button
            type="button"
            onClick={() => copyText(draftBody, 'draft')}
            className="inline-flex items-center justify-center gap-2 rounded-md border border-control-border bg-background px-4 py-2.5 text-base font-semibold text-foreground transition-colors hover:bg-muted"
          >
            {copyState?.target === 'draft' && copyState.status === 'copied' ? (
              <>
                <Check className="h-4 w-4 text-primary" aria-hidden="true" />
                <span>Draft copied</span>
              </>
            ) : copyState?.target === 'draft' && copyState.status === 'failed' ? (
              <>
                <AlertCircle className="h-4 w-4 text-teak-text" aria-hidden="true" />
                <span>Copy blocked — selected</span>
              </>
            ) : (
              <>
                <Copy className="h-4 w-4" aria-hidden="true" />
                <span>Copy Draft</span>
              </>
            )}
          </button>
          <a
            href={mailtoHref}
            className="inline-flex items-center justify-center gap-2 rounded-md bg-primary px-4 py-2.5 text-base font-semibold text-primary-foreground transition-opacity hover:opacity-90"
          >
            <Mail className="h-4 w-4" aria-hidden="true" />
            <span>Open Mail App</span>
          </a>
        </div>
      </div>
    </dialog>
  )
}
