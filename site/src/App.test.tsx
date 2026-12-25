import { cleanup, fireEvent, render, screen, within } from '@testing-library/react'
import { afterEach, describe, expect, it } from 'vitest'
import { App } from './App'
import { detectUserPlatform } from './components/DownloadSection'
import {
  ANDROID_DOWNLOAD_URL,
  DEMO_BASE_URL,
  DEMO_LINKS,
  DOCS_URL,
  FAQ_ITEMS,
  GITHUB_REPO_URL,
  LINUX_DOWNLOAD_URL,
  MACOS_DOWNLOAD_URL,
  PILLARS,
  PLATFORM_DOWNLOADS,
  ROLE_SPOTLIGHTS,
  SUPPORT_EMAIL,
  WEB_APP_URL,
  WINDOWS_DOWNLOAD_URL,
} from './data/landingContent'

afterEach(() => {
  cleanup()
  window.history.pushState({}, '', '/')
})

describe('Aya School landing page', () => {
  it('renders locked Chalk & Timber hero, 6 pillars, demo CTAs, and AGPL Sec 13 footer', () => {
    render(<App />)

    const heading = screen.getByRole('heading', { level: 1 })
    expect(heading.textContent).toBe('Calm software for your whole school.')

    const mobileNav = screen.getByRole('navigation', { name: /mobile sections/i })
    expect(within(mobileNav).getByRole('link', { name: 'Features' }).getAttribute('href')).toBe(
      '/#features',
    )
    expect(within(mobileNav).getByRole('link', { name: 'Roles' }).getAttribute('href')).toBe(
      '/#roles',
    )
    expect(within(mobileNav).getByRole('link', { name: 'Download' }).getAttribute('href')).toBe(
      '/#download',
    )
    expect(within(mobileNav).getByRole('link', { name: 'Pricing' }).getAttribute('href')).toBe(
      '/#pricing',
    )
    expect(within(mobileNav).getByRole('link', { name: 'FAQ' }).getAttribute('href')).toBe('/#faq')

    expect(PILLARS).toHaveLength(6)
    for (const pillar of PILLARS) {
      expect(screen.getByText(pillar.title)).toBeTruthy()
    }

    for (const demo of DEMO_LINKS) {
      const links = screen.getAllByRole('link', { name: demo.label })
      expect(links.length).toBeGreaterThanOrEqual(1)
      expect(links[0].getAttribute('href')).toBe(demo.href)
    }

    const sourceLink = screen.getByRole('link', { name: /source code \(agpl-3\.0\)/i })
    expect(sourceLink.getAttribute('href')).toBe(GITHUB_REPO_URL)
    const docsLink = screen.getByRole('link', { name: /docs & pdfs/i })
    expect(docsLink.getAttribute('href')).toBe(DOCS_URL)
    expect(screen.getByText(/AGPL Section 13 Corresponding Source/i)).toBeTruthy()
    expect(screen.getByText(/Built & maintained by Shamik Chodankar/i)).toBeTruthy()

    const allLinks = screen.getAllByRole('link')
    for (const link of allLinks) {
      const href = link.getAttribute('href') ?? ''
      expect(href).not.toBe('')
      expect(href).not.toBe('#')
      if (href.toLowerCase().includes('.apk')) {
        expect(href).toBe(ANDROID_DOWNLOAD_URL)
      }
    }
  })

  it('toggles interactive 2-tap roll call inside the hero card', () => {
    render(<App />)

    expect(screen.getByText('32/32 Present')).toBeTruthy()
    const aarav = screen.getByRole('button', { name: /aarav k\./i })
    fireEvent.click(aarav)
    expect(aarav.getAttribute('aria-pressed')).toBe('true')
    expect(screen.getByText('31/32 Present')).toBeTruthy()
    fireEvent.click(aarav)
    expect(screen.getByText('32/32 Present')).toBeTruthy()
  })

  it('updates interactive school-size cost estimator honestly', () => {
    render(<App />)

    const slider = screen.getByLabelText(/see your school’s cost/i) as HTMLInputElement
    expect(slider.value).toBe('400')
    expect(screen.getByText('400 students')).toBeTruthy()

    fireEvent.change(slider, { target: { value: '50' } })
    expect(screen.getByText('Request a free seat (limited spots)')).toBeTruthy()
  })

  it('shows D12/D13/D14 pricing, 250 MB storage, and bans jargon and stale pricing', () => {
    const { container } = render(<App />)
    const text = (container.textContent ?? '').toLowerCase()

    expect(text).toContain('₹3,000')
    expect(text).toContain('250 mb document storage')
    expect(text).toContain('15 schools until september 2027')
    expect(text).toContain('1 free school per 3 paying schools')
    expect(text).toContain(SUPPORT_EMAIL)

    for (const banned of [
      'aayaa',
      'ayaschool',
      'defaulter',
      'guardian portal',
      'first 25 students',
      '₹1 per day',
      'php',
      'rust',
      'fastapi',
      'postgres',
      'mysql',
      'flutter',
      'docker',
      'openapi',
    ]) {
      expect(text).not.toContain(banned)
    }
  })

  it('switches role spotlights with keyboard support, aria-controls, and accurate staff CTA', () => {
    render(<App />)

    const principalTab = screen.getByRole('tab', { name: 'Principal & Admin' })
    expect(principalTab.getAttribute('aria-selected')).toBe('true')
    expect(principalTab.getAttribute('aria-controls')).toBe('role-panel-principal')

    const teacherTab = screen.getByRole('tab', { name: 'Teacher' })
    fireEvent.keyDown(principalTab, { key: 'ArrowRight' })
    expect(teacherTab.getAttribute('aria-selected')).toBe('true')
    const teacherRole = ROLE_SPOTLIGHTS.find((role) => role.id === 'teacher')!
    expect(screen.getByText(teacherRole.headline)).toBeTruthy()

    const staffTab = screen.getByRole('tab', { name: 'Office & Transport Staff' })
    fireEvent.click(staffTab)
    expect(
      screen.getByRole('link', { name: 'Explore Back-Office in Demo' }).getAttribute('href'),
    ).toBe(`${DEMO_BASE_URL}principal`)

    const studentTab = screen.getByRole('tab', { name: 'Student & Young Kids' })
    fireEvent.click(studentTab)
    expect(screen.getAllByRole('link', { name: 'Open as Student' })[0].getAttribute('href')).toBe(
      `${DEMO_BASE_URL}student`,
    )
    expect(
      screen.getAllByRole('link', { name: 'Open Young Kids View' })[0].getAttribute('href'),
    ).toBe(`${DEMO_BASE_URL}kids`)
  })

  it('renders 10 FAQ items as native details disclosures', () => {
    const { container } = render(<App />)
    const details = container.querySelectorAll('#faq details')
    expect(details).toHaveLength(10)
    expect(FAQ_ITEMS).toHaveLength(10)
    expect(details[0].hasAttribute('open')).toBe(true)
    expect(details[1].hasAttribute('open')).toBe(false)
    expect(screen.getByText(FAQ_ITEMS[9].question)).toBeTruthy()
  })

  it('opens pilot dialog copy-email flow without relying only on mailto', () => {
    render(<App />)
    fireEvent.click(screen.getByRole('button', { name: 'Request a Pilot Spot' }))
    expect(screen.getByRole('heading', { name: /prepare your pilot email/i })).toBeTruthy()
    expect(screen.getByRole('button', { name: /copy draft/i })).toBeTruthy()
    expect(screen.getByRole('button', { name: /copy email/i })).toBeTruthy()
    expect(screen.queryByText(/backend form/i)).toBeNull()
    expect(screen.queryByText(/\(D13\)/)).toBeNull()
  })

  it('navigates cleanly to /privacy and /terms routes', () => {
    render(<App />)

    fireEvent.click(screen.getByRole('link', { name: 'Privacy Policy' }))
    expect(window.location.pathname).toBe('/privacy')
    expect(screen.getByRole('heading', { level: 1 }).textContent).toContain('Privacy Policy')
    expect(screen.getByText(/Cloudflare R2 \(Asia-Pacific APAC region/i)).toBeTruthy()

    const legalNav = screen.getByRole('navigation', { name: /legal documents/i })
    fireEvent.click(within(legalNav).getByRole('link', { name: 'Hosted Terms' }))
    expect(window.location.pathname).toBe('/terms')
    expect(screen.getByRole('heading', { level: 1 }).textContent).toContain(
      'Hosted Terms of Service',
    )
    expect(screen.getByText(/₹3,000 per school per year/i)).toBeTruthy()

    fireEvent.click(screen.getByRole('link', { name: /back to aya school/i }))
    expect(window.location.pathname).toBe('/')
    expect(screen.getByRole('heading', { level: 1 }).textContent).toBe(
      'Calm software for your whole school.',
    )
  })

  it('detects user platforms with safe web fallback', () => {
    expect(detectUserPlatform('Mozilla/5.0 (Linux; Android 14; Pixel 8)')).toBe('android')
    expect(detectUserPlatform('Mozilla/5.0 (iPhone; CPU iPhone OS 17_4 like Mac OS X)')).toBe('ios')
    expect(detectUserPlatform('Mozilla/5.0 (Windows NT 10.0; Win64; x64)')).toBe('windows')
    expect(detectUserPlatform('Mozilla/5.0 (Macintosh; Intel Mac OS X 14_4)')).toBe('macos')
    expect(detectUserPlatform('Mozilla/5.0 (X11; Linux x86_64)')).toBe('linux')
    expect(detectUserPlatform('UnknownBrowser/1.0', '')).toBe('web')
  })

  it('renders Get Aya download section with all platforms and unsigned install guidance', () => {
    render(<App />)

    const section = screen.getByRole('region', { name: /use aya on any phone or computer/i })
    expect(PLATFORM_DOWNLOADS).toHaveLength(6)

    expect(within(section).getByRole('heading', { name: 'Web App' })).toBeTruthy()
    expect(within(section).getByRole('heading', { name: 'Android' })).toBeTruthy()
    expect(within(section).getByRole('heading', { name: 'Windows' })).toBeTruthy()
    expect(within(section).getByRole('heading', { name: 'macOS' })).toBeTruthy()
    expect(within(section).getByRole('heading', { name: 'Linux' })).toBeTruthy()
    expect(within(section).getByRole('heading', { name: 'iPhone & iPad' })).toBeTruthy()

    expect(within(section).getAllByText(/More info, then Run anyway/i).length).toBeGreaterThanOrEqual(1)
    expect(
      within(section).getAllByText(/System Settings, then Privacy & Security, and click Open Anyway/i)
        .length,
    ).toBeGreaterThanOrEqual(1)
    expect(
      within(section).getAllByText(/Extract the archive, open the folder/i).length,
    ).toBeGreaterThanOrEqual(1)
    expect(within(section).getByText('Coming soon')).toBeTruthy()

    const androidLink = within(section).getAllByRole('link', { name: 'Get Android App' })[0]
    expect(androidLink.getAttribute('href')).toBe(ANDROID_DOWNLOAD_URL)

    const winLink = within(section).getAllByRole('link', { name: 'Download for Windows' })[0]
    expect(winLink.getAttribute('href')).toBe(WINDOWS_DOWNLOAD_URL)

    const macLink = within(section).getAllByRole('link', { name: 'Download for macOS' })[0]
    expect(macLink.getAttribute('href')).toBe(MACOS_DOWNLOAD_URL)

    const linuxLink = within(section).getAllByRole('link', { name: 'Download for Linux' })[0]
    expect(linuxLink.getAttribute('href')).toBe(LINUX_DOWNLOAD_URL)

    const iosCard = section.querySelector('[data-platform="ios"]') as HTMLElement
    expect(within(iosCard).getByRole('link', { name: 'Open Web App' }).getAttribute('href')).toBe(
      WEB_APP_URL,
    )
  })
})
