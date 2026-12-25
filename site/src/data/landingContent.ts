export const WEB_APP_URL = 'https://aya.shamik.app/app/'
export const DEMO_BASE_URL = 'https://aya.shamik.app/app/?demo='
export const DOCS_URL = 'https://docs.aya.shamik.app'
export const GITHUB_REPO_URL = 'https://github.com/Shamik07/aya-school'
export const RELEASES_URL = `${GITHUB_REPO_URL}/releases/latest`
export const SUPPORT_EMAIL = 'support@shamik.app'

export type PlatformId = 'web' | 'android' | 'windows' | 'macos' | 'linux' | 'ios'

export interface PlatformDownload {
  id: PlatformId
  name: string
  formatLabel: string
  summary: string
  ctaLabel: string
  href: string | null
  statusBadge?: string
  tipHeading: string
  tipText: string
}

// Single source of truth: stable latest GitHub Release download paths.
export const ANDROID_DOWNLOAD_URL = `${RELEASES_URL}/download/aya-android.apk`
export const WINDOWS_DOWNLOAD_URL = `${RELEASES_URL}/download/aya-windows-x64.zip`
export const MACOS_DOWNLOAD_URL = `${RELEASES_URL}/download/aya-macos.dmg`
export const LINUX_DOWNLOAD_URL = `${RELEASES_URL}/download/aya-linux-x64.tar.gz`

export const PLATFORM_DOWNLOADS: readonly PlatformDownload[] = [
  {
    id: 'web',
    name: 'Web App',
    formatLabel: 'Browser & Home Screen',
    summary: 'Open Aya right away with nothing to install. Always up to date on any screen.',
    ctaLabel: 'Open Web App',
    href: WEB_APP_URL,
    tipHeading: 'Install tip',
    tipText: 'In Chrome, Edge, or Safari, choose Install app or Add to Home Screen.',
  },
  {
    id: 'android',
    name: 'Android',
    formatLabel: 'APK installer',
    summary: 'Direct install for Android phones and tablets, including budget devices.',
    ctaLabel: 'Get Android App',
    href: ANDROID_DOWNLOAD_URL,
    tipHeading: 'Install tip',
    tipText: 'Downloaded from GitHub Releases. Allow installs from your browser once if asked.',
  },
  {
    id: 'windows',
    name: 'Windows',
    formatLabel: '.exe (.zip archive)',
    summary: 'Desktop app for school office and teacher computers running Windows.',
    ctaLabel: 'Download for Windows',
    href: WINDOWS_DOWNLOAD_URL,
    tipHeading: 'First open note',
    tipText: 'Unzip the download, open Aya, and if SmartScreen appears click More info, then Run anyway.',
  },
  {
    id: 'macos',
    name: 'macOS',
    formatLabel: '.dmg disk image',
    summary: 'Desktop app for Mac laptops and school office computers.',
    ctaLabel: 'Download for macOS',
    href: MACOS_DOWNLOAD_URL,
    tipHeading: 'First open note',
    tipText: 'Go to System Settings, then Privacy & Security, and click Open Anyway.',
  },
  {
    id: 'linux',
    name: 'Linux',
    formatLabel: '.tar.gz archive',
    summary: 'Portable archive for Linux desktops and school lab computers.',
    ctaLabel: 'Download for Linux',
    href: LINUX_DOWNLOAD_URL,
    tipHeading: 'First open note',
    tipText: 'Extract the archive, open the folder, and run the Aya app file.',
  },
  {
    id: 'ios',
    name: 'iPhone & iPad',
    formatLabel: 'App Store',
    summary: 'A dedicated App Store build is on the way. Use the Web App today.',
    ctaLabel: 'Open Web App',
    href: null,
    statusBadge: 'Coming soon',
    tipHeading: 'Safari tip',
    tipText: 'Open Aya in Safari, tap Share, and choose Add to Home Screen.',
  },
] as const

export const DEMO_LINKS = [
  {
    id: 'principal',
    label: 'Open as Principal',
    shortLabel: 'Principal',
    href: `${DEMO_BASE_URL}principal`,
  },
  {
    id: 'teacher',
    label: 'Open as Teacher',
    shortLabel: 'Teacher',
    href: `${DEMO_BASE_URL}teacher`,
  },
  {
    id: 'parent',
    label: 'Open as Parent',
    shortLabel: 'Parent',
    href: `${DEMO_BASE_URL}parent`,
  },
  {
    id: 'student',
    label: 'Open as Student',
    shortLabel: 'Student',
    href: `${DEMO_BASE_URL}student`,
  },
  {
    id: 'kids',
    label: 'Open Young Kids View',
    shortLabel: 'Young Kids',
    href: `${DEMO_BASE_URL}kids`,
  },
] as const

export type RoleId = 'principal' | 'teacher' | 'parent' | 'student' | 'staff'

export interface RoleScreenshot {
  src: string
  alt: string
  width: number
  height: number
  frame: 'browser' | 'phone-pair'
  badge: string
  caption: string
  secondarySrc?: string
  secondaryAlt?: string
  secondaryWidth?: number
  secondaryHeight?: number
}

export interface RoleSpotlight {
  id: RoleId
  label: string
  ctaLabel: string
  ctaHref: string
  ctaNote?: string
  secondaryCtaLabel?: string
  secondaryCtaHref?: string
  headline: string
  summary: string
  highlights: readonly string[]
  screenshot: RoleScreenshot
}

export const HERO_TRUST_FACTS = [
  'Zero per-student fees',
  'Zero ads or student tracking',
  'Direct UPI fees (₹0 gateway cut)',
  'Export your full data any day',
] as const

export const PILLARS = [
  {
    id: 'attendance',
    title: '10-Second Morning Roll Call',
    description:
      'Mark only who is absent, save in two taps, and keep clean daily or period records. Parents see attendance right away without teachers chasing registers.',
  },
  {
    id: 'timetable',
    title: 'Timetables & Quick Substitutions',
    description:
      'Keep Monday-to-Saturday class schedules in one view. When a teacher is on leave, find a free substitute in one click so classes stay on track.',
  },
  {
    id: 'notices',
    title: 'Notices With Read Receipts',
    description:
      'Send announcements to the whole school, one grade, or one division with clear expiry dates. See which families have read each notice while keeping teachers’ personal phone numbers private.',
  },
  {
    id: 'fees',
    title: 'Direct UPI, 9 Payment Gateways & Payroll',
    description:
      'Collect fees straight into your school’s bank UPI ID with ₹0 gateway cut, or connect your own merchant account from Razorpay, Cashfree, PhonePe, PayU, Easebuzz, CCAvenue, BillDesk, Paytm, or Instamojo. Share short WhatsApp payment links, reconcile T+1 settlements with Tally CSV export, issue numbered PDF receipts, and run monthly staff payroll.',
  },
  {
    id: 'switching',
    title: 'One Login for Every Child & Role',
    description:
      'Parents with two or three children switch profiles in one tap. Teachers who are also parents move between roles without signing out.',
  },
  {
    id: 'vault',
    title: 'Exams, Reports & Document Vault',
    description:
      'Record exam marks and printable progress reports, keep admission files and TC scans organized, and get 30-day alerts before fire safety (NOC) or bus fitness (RTO) certificates expire.',
  },
] as const

export const ROLE_SPOTLIGHTS: readonly RoleSpotlight[] = [
  {
    id: 'principal',
    label: 'Principal & Admin',
    ctaLabel: 'Open as Principal',
    ctaHref: `${DEMO_BASE_URL}principal`,
    headline: 'One calm view of your school day',
    summary:
      'See today’s attendance, fee collections, pending approvals, and upcoming compliance renewals without hunting through spreadsheets.',
    highlights: [
      'Monitor daily roll call and approvals live',
      'Track direct UPI fee receipts and staff payroll',
      'Get 30-day alerts for fire safety (NOC), bus fitness, and staff records',
    ],
    screenshot: {
      src: '/screenshots/principal-desktop.webp',
      alt: 'Aya School Principal overview showing daily schedule, attendance progress, and pending school fees',
      width: 1440,
      height: 900,
      frame: 'browser',
      badge: 'Leadership · Live Campus View',
      caption: 'Live campus attendance, fees, approvals, and schedule in one view',
    },
  },
  {
    id: 'teacher',
    label: 'Teacher',
    ctaLabel: 'Open as Teacher',
    ctaHref: `${DEMO_BASE_URL}teacher`,
    headline: 'More time teaching, less paperwork',
    summary:
      'Take attendance in ten seconds, view your periods for the day, and share homework or class notices without giving out your personal phone number.',
    highlights: [
      'Mark-absentees-only roll call for daily or period classes',
      'Send targeted notices to your class or parents',
      'Manage lesson plans, assignments, and grading in one place',
    ],
    screenshot: {
      src: '/screenshots/teacher-desktop.webp',
      alt: 'Aya School Teacher Today screen showing morning roll call, action queue, and daily timetable',
      width: 1440,
      height: 900,
      frame: 'browser',
      badge: 'Teacher · Morning Workstation',
      caption: 'Morning roll call, action queue, and daily timetable in one screen',
    },
  },
  {
    id: 'parent',
    label: 'Parent',
    ctaLabel: 'Open as Parent',
    ctaHref: `${DEMO_BASE_URL}parent`,
    headline: 'Every child’s school life in one login',
    summary:
      'Switch between siblings in a tap, check morning attendance, read verified school notices, and pay fees directly via UPI with numbered receipts.',
    highlights: [
      'One family account for all linked children',
      'Direct school UPI fee payments with ₹0 gateway cut',
      'Instant attendance, timetable, and notice updates',
    ],
    screenshot: {
      src: '/screenshots/parent-desktop.webp',
      alt: 'Aya School Parent view showing sibling switcher, attendance pulse, pending fee card, and daily digest',
      width: 1440,
      height: 900,
      frame: 'browser',
      badge: 'Parent · Family Account',
      caption: 'One login with child switcher, attendance updates, and fee reminders',
    },
  },
  {
    id: 'student',
    label: 'Student & Young Kids',
    ctaLabel: 'Open as Student',
    ctaHref: `${DEMO_BASE_URL}student`,
    secondaryCtaLabel: 'Open Young Kids View',
    secondaryCtaHref: `${DEMO_BASE_URL}kids`,
    headline: 'Focused for older students, gentle for young learners',
    summary:
      'Older students check their timetable, attendance, and homework in one distraction-free view. Younger children get a warm, picture-led screen protected by a Grown-Up Gate.',
    highlights: [
      'Clear daily schedule, attendance, and class notices',
      'Storybook Kids view with a Grown-Up Gate before exiting',
      'Zero ads, zero tracking, and zero AI chatbots for under-18s',
    ],
    screenshot: {
      src: '/screenshots/kids-desktop.webp',
      alt: 'Aya School Storybook Young Kids screen with warm illustrated tiles and Grown-Ups lock',
      width: 1440,
      height: 740,
      frame: 'phone-pair',
      secondarySrc: '/screenshots/kids-mobile.webp',
      secondaryAlt: 'Aya School Young Kids mobile screen with large picture buttons',
      secondaryWidth: 540,
      secondaryHeight: 1168,
      badge: 'Young Kids · Storybook Mode',
      caption: 'Warm light-only screen with a Grown-Up Gate before exiting',
    },
  },
  {
    id: 'staff',
    label: 'Office & Transport Staff',
    ctaLabel: 'Explore Back-Office in Demo',
    ctaHref: `${DEMO_BASE_URL}principal`,
    ctaNote:
      'Opens the Principal demo account, which includes Registrar, Accounts, HR, and Transport views.',
    headline: 'Clear desks for Registrar, Accounts, HR, and Transport',
    summary:
      'Give every back-office team its own quiet workspace for admissions, fee matching, monthly payroll, and bus safety.',
    highlights: [
      'Registrar: admission checklists and transfer certificate (TC) vault',
      'Accounts & HR: UPI reference number checks and monthly payroll',
      'Transport: bus routes, driver licenses, and bus fitness (RTO) dates',
    ],
    screenshot: {
      src: '/screenshots/fees-upi-light.webp',
      alt: 'Aya School Direct UPI fee verification panel showing QR code, UPI ID, and 12-digit reference input',
      width: 1440,
      height: 810,
      frame: 'browser',
      badge: 'Accounts Desk · Direct UPI',
      caption: 'Direct-to-school UPI QR and 12-digit reference verification',
    },
  },
] as const

export const PILOT_STEPS = [
  {
    step: 'Day 1',
    title: 'Import one class',
    detail:
      'Start with a single class using a spreadsheet template. Guided setup is free for our first 10 pilot schools.',
  },
  {
    step: 'Days 2–6',
    title: 'Run daily rhythm alongside your current system',
    detail:
      'Teachers test 10-second attendance, timetables, and notices with zero disruption to the rest of the school.',
  },
  {
    step: 'Day 7',
    title: 'Principal review',
    detail:
      'Stop anytime with zero cost and full export, or continue your pilot free until 31 March 2027.',
  },
] as const

export const PRICING_PROMISES = [
  {
    id: 'why-3000',
    title: 'Why ₹3,000?',
    detail:
      'It covers the real cash cost of one school’s server (~₹2,100/year once Aya runs on its own dedicated server) plus ~₹900 safety reserve (30% of your fee). Founder time is donated, not priced. We publish our real bills every February; if the reserve passes 6 months of running costs, the price goes down.',
  },
  {
    id: 'free-seats',
    title: 'Free seats on request',
    detail:
      'Government schools, registered NGO schools, and schools under 100 students can email support@shamik.app for a ₹0 hosted seat (capped at 1 free school per 3 paying schools so hosting stays funded).',
    actionLabel: 'Request a free seat',
  },
  {
    id: 'year-1-cap',
    title: '15-school cap for Year 1',
    detail:
      'To keep hosted schools fast and support reliable for a solo maintainer, hosted onboarding is capped at 15 schools until September 2027, with a waitlist after that. Guided setup is free for the first 10 pilot schools.',
  },
] as const

export const PRIVACY_GUARANTEES = [
  {
    id: 'ownership',
    title: 'Your school owns every record',
    detail:
      'Export your complete database and uploaded documents in one click, any day. Zero exit fees.',
  },
  {
    id: 'dpdp',
    title: 'Designed for Bharat’s DPDP Act',
    detail:
      'Your school stays the legal owner (Data Fiduciary). We sign a plain data safety agreement (DPA) before any real student data is uploaded.',
  },
  {
    id: 'child-safe',
    title: 'Zero ads, tracking, or child AI',
    detail:
      'No ad networks, no behavioral profiling, no camera biometrics, and no consumer AI chatbots on student screens.',
  },
  {
    id: 'residency',
    title: 'Honest infrastructure',
    detail:
      'School databases run on servers in Mumbai, Bharat. Uploaded documents live in encrypted Asia-Pacific cloud storage. All traffic uses HTTPS.',
  },
] as const

export const FAQ_ITEMS = [
  {
    id: 'why-3000',
    question: '₹3,000 a year sounds too low. What is the catch?',
    answer:
      'There is no catch and no profit target. Aya School is open-source software built as a public-interest project. ₹3,000 per school per year covers ~₹2,100 in server, backup, and domain costs plus ~₹900 in safety reserve (30% of your fee). We publish our cost ledger every year, and you can inspect the code or leave with your data at any time.',
  },
  {
    id: 'solo-maintainer',
    question: 'What happens if the solo maintainer gets busy or stops running Aya?',
    answer:
      'If hosted service ever ends, your school receives at least 60 days’ written email notice, a 1-click export of every student record and uploaded file, and a plain guide so any local IT helper can run the exact same open-source software on your own server.',
  },
  {
    id: 'excel-migration',
    question: 'Do we have to re-type 650 students from Excel or our current system?',
    answer:
      'No. Start a 7-day pilot with just one class using a spreadsheet template. For our first 10 pilot schools, we help with initial setup for free. You can keep your existing software running alongside Aya while your teachers test it.',
  },
  {
    id: 'free-seats',
    question: 'Who qualifies for free hosted access?',
    answer:
      'Government schools, registered NGO schools, and schools with under 100 students can email support@shamik.app to request a ₹0 hosted seat. We keep a ratio of 1 free school for every 3 paying schools so hosting stays funded.',
  },
  {
    id: 'free-roles',
    question: 'Is Aya really free for teachers, parents, and students?',
    answer:
      'Yes. Teachers, parents, students, principals, and office staff never pay per-seat fees. Whether you have 80 students or 1,800, hosted pricing stays one flat ₹3,000/year per school.',
  },
  {
    id: 'multiple-children',
    question: 'Do parents with multiple children need separate logins?',
    answer:
      'No. Parents sign in once and switch between each linked child’s attendance, timetable, notices, and fee receipts in one tap.',
  },
  {
    id: 'data-export',
    question: 'Can we export our data if we ever leave?',
    answer:
      'Yes, at any time. One click exports your school’s records and uploaded documents. Even if a hosted renewal is overdue past 30 days, your account switches to read-only mode so your records stay safe and exportable.',
  },
  {
    id: 'payment-gateways',
    question: 'Can parents pay by card or netbanking using our own payment gateway?',
    answer:
      'Yes. Direct-to-school UPI stays ₹0 extra fee forever. Whenever you want cards, netbanking, or instant receipts, connect your own merchant account from Razorpay, Cashfree, PhonePe, PayU, Easebuzz, CCAvenue, BillDesk, Paytm, or Instamojo right in Settings. Aya encrypts your keys, supports short WhatsApp payment links, and exports T+1 settlements for Tally with zero markup.',
  },
  {
    id: 'dpdp-protection',
    question: 'How is student data protected under Bharat’s DPDP Act?',
    answer:
      'Your school stays the legal owner (Data Fiduciary) and controls parent consent. Aya acts strictly as your service handler (Data Processor) under a signed data safety agreement (DPA). We run zero ads, zero student tracking, zero child camera biometrics, and zero consumer AI on under-18 screens.',
  },
  {
    id: 'language-support',
    question: 'Is Aya available in Hindi, Marathi, or other regional languages?',
    answer:
      'Today the interface is in English and designed for fast, simple tapping on budget Android phones and slow connections. Tell us at support@shamik.app if your school needs Marathi, Hindi, or another language first.',
  },
  {
    id: 'no-phone-support',
    question: 'Why is there no phone support?',
    answer:
      'Skipping a sales team and phone desk is how hosted Aya stays at ₹3,000/year. Support runs by email (support@shamik.app) and community discussions with a 2-working-day reply target. For our first 10 pilot schools, guided setup is included for free.',
  },
] as const
