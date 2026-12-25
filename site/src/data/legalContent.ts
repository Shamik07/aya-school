export interface LegalSection {
  id: string
  heading: string
  paragraphs?: readonly string[]
  bullets?: readonly { lead?: string; text: string }[]
}

export interface LegalDocument {
  title: string
  metaTitle: string
  lastUpdated: string
  intro: string
  sections: readonly LegalSection[]
}

export const PRIVACY_DOCUMENT: LegalDocument = {
  title: 'Privacy Policy — Aya School',
  metaTitle: 'Privacy Policy — Aya School',
  lastUpdated: 'December 2026',
  intro:
    'Aya School is an open-source school platform built for schools in Bharat. We collect as little data as possible, run zero ads, and never sell student, parent, or school data.',
  sections: [
    {
      id: 'scope',
      heading: '1. Who We Are and When This Policy Applies',
      paragraphs: [
        'This policy covers visitors to our website (aya.shamik.app) and live demo (Aya Demo Academy), as well as schools, principals, teachers, parents, and students using the hosted Aya School service (aya.shamik.app/app/).',
        'If you self-host Aya School on your own server, zero data is sent to us.',
      ],
    },
    {
      id: 'ownership',
      heading: '2. Schools Own Their Data (DPDP Act 2023)',
      paragraphs: [
        'When a school uses hosted Aya School, the school is the legal owner (Data Fiduciary) and Aya School is the service handler (Data Processor). We process student, parent, and staff records solely to provide school features under our signed School Data Processing Agreement (available on github.com/Shamik07/aya-school).',
      ],
    },
    {
      id: 'what-we-collect',
      heading: '3. What We Collect',
      bullets: [
        {
          lead: 'Website visitors:',
          text: 'No tracking cookies, no third-party analytics, and no ad pixels. Standard web server security logs (IP, route, status) are kept strictly for abuse protection.',
        },
        {
          lead: 'Live Demo users:',
          text: 'The demo uses 100% sample accounts (no real students) and resets nightly at 03:30 IST. Do not enter real student or personal details into the demo.',
        },
        {
          lead: 'Hosted school accounts:',
          text: 'Only the records your school chooses to enter (names, class/division, attendance, timetables, notices, fee receipts, uploaded school documents, and login credentials).',
        },
        {
          lead: 'Support emails:',
          text: 'If you email support@shamik.app, we keep your message to reply and resolve your request.',
        },
      ],
    },
    {
      id: 'child-safety',
      heading: '4. Strict Child-Safety Commitments (Under-18s)',
      bullets: [
        { text: 'Zero ads and zero behavioral tracking on every screen.' },
        { text: 'Zero camera biometrics (no facial recognition or eye-tracking).' },
        { text: 'Zero consumer AI APIs on under-18 student flows.' },
        {
          text: 'No self-registration for under-18s: only schools or adult parents/guardians create student accounts.',
        },
      ],
    },
    {
      id: 'residency',
      heading: '5. Where Data Lives',
      bullets: [
        {
          lead: 'Database & API:',
          text: 'Mumbai, India (Oracle Cloud Infrastructure ap-mumbai-1).',
        },
        {
          lead: 'Uploaded Documents:',
          text: 'Cloudflare R2 (Asia-Pacific APAC region — cross-border regional storage permitted under DPDP Act Section 16; schools needing 100% single-country file storage may self-host).',
        },
        {
          lead: 'Web & API Delivery:',
          text: 'Routed over HTTPS through Cloudflare’s edge network. Edge request logs are turned off.',
        },
      ],
    },
    {
      id: 'retention',
      heading: '6. Retention & Deletion',
      bullets: [
        {
          lead: 'Deleted files & erasure requests:',
          text: 'Permanently deleted within 30 days of a verified request.',
        },
        {
          lead: 'Security & access logs:',
          text: 'Minimal security, authentication, and access logs (timestamps, IP addresses, school/account IDs, and event status — excluding student academic or document content) are kept in Mumbai, India for 1 year to comply with India’s DPDP Rules 2025 (Rules 6 and 8) and CERT-In 2022 Directions (180-day server log rule).',
        },
        {
          lead: 'School exports:',
          text: 'Schools can export 100% of their data at any time.',
        },
      ],
    },
    {
      id: 'cookies',
      heading: '7. Cookies & Basic Health Checks',
      bullets: [
        {
          lead: 'Essential cookies only:',
          text: 'We use essential login tokens so you stay signed in. We do not use advertising, cross-site, or marketing cookies.',
        },
        {
          lead: 'Minimal health metrics:',
          text: 'Hosted Aya School records only 6 technical fields without personal details (school ID, role, page path, status code, response speed, error code) to keep servers healthy and count active schools. Self-hosted installs keep this turned OFF by default.',
        },
      ],
    },
    {
      id: 'grievance',
      heading: '8. Your Rights & Grievance Contact',
      paragraphs: [
        'Under India’s DPDP Act 2023, parents, students, and staff can request access, correction, or erasure of their personal data through their school (the legal owner / Data Fiduciary). For privacy questions or grievances directed to Aya School:',
      ],
      bullets: [
        { lead: 'Grievance Contact:', text: 'Shamik Chodankar (support@shamik.app)' },
        {
          lead: 'Response target:',
          text: 'Acknowledged within 72 hours; resolved within 30 days.',
        },
      ],
    },
  ],
}

export const TERMS_DOCUMENT: LegalDocument = {
  title: 'Hosted Terms of Service — Aya School',
  metaTitle: 'Hosted Terms of Service — Aya School',
  lastUpdated: 'December 2026',
  intro:
    'These terms govern hosted school accounts on aya.shamik.app, operated by Shamik Chodankar. If you run Aya School on your own server from GitHub, only the free open-source license (AGPL-3.0-only) applies.',
  sections: [
    {
      id: 'pricing',
      heading: '1. Pilot Period & At-Cost Pricing',
      bullets: [
        {
          lead: 'Free Pilots:',
          text: 'All hosted pilot schools use aya.shamik.app free of charge until 31 March 2027. There is no automatic billing; schools choose whether to continue for FY 2027–28 starting 1 April 2027.',
        },
        {
          lead: 'At-Cost Hosting Fee:',
          text: 'From 1 April 2027, hosted access is ₹3,000 per school per year (all-in while below India’s GST registration threshold; if GST becomes applicable, we will notify schools 30 days in advance). This covers all modules, unlimited logins, up to 2,000 students, and 250 MB of document storage (expandable at exact cloud cost).',
        },
        {
          lead: 'Open-Books Repricing:',
          text: 'Every February, we publish our annual running-cost ledger. If our reserve exceeds 6 months of running costs, the price goes down or more free seats open. We only raise the price if underlying cloud costs rise, and never by more than the actual cost increase.',
        },
        {
          lead: 'Free Hosted Seats:',
          text: 'Government schools, registered NGO schools, and schools with fewer than 100 students may request a ₹0 hosted seat by emailing support@shamik.app (subject to a 1-free-per-3-paying capacity cap, renewed annually by email).',
        },
        {
          lead: 'Year-1 Capacity Cap:',
          text: 'Hosted onboarding is capped at 15 schools until September 2027, with a waitlist thereafter.',
        },
      ],
    },
    {
      id: 'grace',
      heading: '2. Non-Payment Grace & Export-Always Guarantee',
      paragraphs: [
        'Annual hosting is paid once a year by UPI or bank transfer. If a renewal remains unpaid 30 days past its due date, your school’s account switches to read-only mode. We never delete your data as a penalty for late or missed payment, and 1-click full export (records and documents) remains available. If a read-only account stays inactive for 12+ months, we may—after 60 days’ written email notice and export reminders—purge tenant personal data to comply with DPDP storage-limitation rules.',
      ],
    },
    {
      id: 'ownership',
      heading: '3. Data Ownership & Continuity Guarantee',
      paragraphs: [
        'Your school owns 100% of its data. You may export your complete database and uploaded files and move to a self-hosted open-source (AGPL-3.0-only) installation at any time with zero exit fee. If hosted Aya School ever winds down, you receive at least 60 days’ written email notice plus full export and setup instructions. Before uploading real student data, your school must sign our School Data Processing Agreement.',
      ],
    },
    {
      id: 'support',
      heading: '4. Support & Best-Effort Availability',
      paragraphs: [
        'Hosted Aya School is a low-cost, public-interest service operated on a best-effort basis without a financial uptime SLA.',
      ],
      bullets: [
        {
          lead: 'Support channels:',
          text: 'Email (support@shamik.app) and community discussions.',
        },
        {
          lead: 'Response target:',
          text: 'Within 2 working days. There is no phone support.',
        },
        {
          lead: 'Third-party messaging:',
          text: 'Push and email alerts are included. Optional WhatsApp or SMS messaging uses your school’s own provider account and keys.',
        },
      ],
    },
    {
      id: 'acceptable-use',
      heading: '5. Acceptable Use',
      paragraphs: [
        'Schools and users agree not to: (a) upload unlawful, abusive, or infringing content; (b) enter real student personal details into the public demo school; (c) attempt unauthorized access to another school’s account; or (d) permit individuals under 18 to self-register directly (student accounts may only be created by an authorized School Admin or an adult 18+ parent/guardian).',
      ],
    },
    {
      id: 'liability',
      heading: '6. Limitation of Liability & Governing Law',
      paragraphs: [
        'To the maximum extent permitted by Indian law, Aya School is provided “as is” without warranties of uninterrupted availability, and aggregate liability for any hosted-service claim is limited to the greater of the hosting fee paid by the school in the preceding 12 months or ₹3,000. These terms are governed by the laws of India, with jurisdiction in the courts of Mumbai, Maharashtra.',
      ],
    },
  ],
}
