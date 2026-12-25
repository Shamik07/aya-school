import { useEffect, useState } from 'react'
import { Moon, Sun } from 'lucide-react'

type Scheme = 'light' | 'dark'

const STORAGE_KEY = 'aya-color-scheme'

function readStoredScheme(): Scheme | null {
  try {
    const val = window.localStorage.getItem(STORAGE_KEY)
    return val === 'light' || val === 'dark' ? val : null
  } catch {
    return null
  }
}

function applyScheme(scheme: Scheme) {
  const meta = document.querySelector<HTMLMetaElement>('meta[name="color-scheme"]')
  if (meta) meta.content = scheme
  document.documentElement.dataset.scheme = scheme
}

/**
 * 2-state color-scheme toggle: defaults to light mode for new visitors,
 * persisting explicit light/dark choices in localStorage across tabs.
 */
export function ThemeToggle() {
  const [rendered, setRendered] = useState<Scheme>(() => {
    if (typeof window === 'undefined') return 'light'
    return readStoredScheme() ?? 'light'
  })

  useEffect(() => {
    const sync = () => {
      const next = readStoredScheme() ?? 'light'
      applyScheme(next)
      setRendered(next)
    }

    sync()

    const onStorage = (event: StorageEvent) => {
      if (event.key === STORAGE_KEY) sync()
    }

    window.addEventListener('storage', onStorage)
    return () => {
      window.removeEventListener('storage', onStorage)
    }
  }, [])

  const handleToggle = () => {
    const target: Scheme = rendered === 'dark' ? 'light' : 'dark'
    try {
      window.localStorage.setItem(STORAGE_KEY, target)
    } catch {
      // Storage may be blocked; still apply for this tab
    }
    applyScheme(target)
    setRendered(target)
  }

  const nextLabel = rendered === 'dark' ? 'Switch to light theme' : 'Switch to dark theme'

  return (
    <button
      type="button"
      onClick={handleToggle}
      aria-label={nextLabel}
      title={nextLabel}
      className="inline-flex h-10 w-10 shrink-0 items-center justify-center rounded-md border border-control-border bg-card text-foreground transition-colors hover:bg-muted"
    >
      {rendered === 'dark' ? (
        <Sun className="h-4 w-4 text-brass-text" aria-hidden="true" />
      ) : (
        <Moon className="h-4 w-4 text-muted-foreground" aria-hidden="true" />
      )}
    </button>
  )
}
