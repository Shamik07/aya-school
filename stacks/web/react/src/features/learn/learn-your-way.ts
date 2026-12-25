import type { InterestLens, LearnerLevel, MarbleTopic } from './types'

export interface TransformedChapter {
  headline: string
  readingTone: string
  analogyTitle: string
  immersiveParagraphs: string[]
  mindMapBranches: { label: string; detail: string }[]
  audioScript: string
  checkQuestion: string
  masteryRubric: string
  hint: string
}

const LEVEL_LABELS: Record<LearnerLevel, { name: string; age: string; pace: string }> = {
  explorer: { name: 'Explorer', age: 'Ages 6–8', pace: 'short sentences, concrete everyday examples' },
  builder: { name: 'Builder', age: 'Ages 9–11', pace: 'clear step-by-step reasoning and hands-on patterns' },
  scholar: { name: 'Scholar', age: 'Ages 12+', pace: 'first-principles structure and exam-ready precision' },
}

const LENS_HOOKS: Record<InterestLens, { label: string; hook: (topic: string) => string; example: (topic: string) => string }> = {
  cricket: {
    label: 'Cricket',
    hook: (topic) => `Think of ${topic} like reading a match in the final over: every small signal tells you what happens next.`,
    example: (topic) => `On the pitch, a captain uses ${topic.toLowerCase()} to plan field placements, track run-rate patterns, and spot what changed between overs.`,
  },
  space: {
    label: 'Space & Rockets',
    hook: (topic) => `Mission controllers at ISRO rely on ${topic} before launching a satellite into orbit.`,
    example: (topic) => `Picture planning a Chandrayaan trajectory: breaking ${topic.toLowerCase()} into exact steps keeps the spacecraft on course.`,
  },
  gaming: {
    label: 'Gaming & Worlds',
    hook: (topic) => `Every game level is built on hidden rules — ${topic} is one of the core mechanics behind the screen.`,
    example: (topic) => `Before unlocking the next boss level, your character practices ${topic.toLowerCase()} in small quests until the pattern becomes automatic.`,
  },
  nature: {
    label: 'Nature & Animals',
    hook: (topic) => `Nature has been using ${topic} for millions of years — from monsoon clouds to how ants map a trail.`,
    example: (topic) => `Watch closely in a garden or park and you can see ${topic.toLowerCase()} working in real time without memorizing a single line.`,
  },
  bharat: {
    label: 'Everyday Bharat',
    hook: (topic) => `You already meet ${topic} at the local kirana store, railway timetable, and festival calendar.`,
    example: (topic) => `Whether calculating change at a market stall or planning a train journey across states, ${topic.toLowerCase()} shows up in daily life across Bharat.`,
  },
}

function cleanMarbleText(text: string): string {
  return text.replace(/\{\{\s*name\s*\}\}/gi, 'the learner').trim()
}

export function buildLearnYourWayChapter(
  topic: MarbleTopic,
  level: LearnerLevel,
  lens: InterestLens,
  prerequisites: MarbleTopic[],
  unlocks: MarbleTopic[],
): TransformedChapter {
  const levelMeta = LEVEL_LABELS[level]
  const lensMeta = LENS_HOOKS[lens]
  const prereqNames = prerequisites.map((p) => p.name)
  const nextNames = unlocks.slice(0, 3).map((u) => u.name)

  const coreDescription = topic.description || `Understand the core principles and real-world applications of ${topic.name}.`

  const immersiveParagraphs = [
    lensMeta.hook(topic.name),
    `Core idea (${levelMeta.name} · ${levelMeta.age}): ${coreDescription}`,
    lensMeta.example(topic.name),
    prereqNames.length > 0
      ? `Builds directly on what you already know: ${prereqNames.join(', ')}.`
      : `This is a foundational concept — no prior prerequisites are required to start mastering it today.`,
  ]

  const mindMapBranches = [
    { label: 'Core Concept', detail: topic.name },
    { label: 'Subject & Domain', detail: `${topic.subject} -> ${topic.domain}` },
    {
      label: 'Prerequisites First',
      detail: prereqNames.length > 0 ? prereqNames.join(' · ') : 'Entry-level foundation (ready now)',
    },
    {
      label: `${lensMeta.label} Lens`,
      detail: lensMeta.example(topic.name),
    },
    {
      label: 'Unlocks Next',
      detail: nextNames.length > 0 ? nextNames.join(' · ') : 'Capstone concept in this domain',
    },
  ]

  const audioScript = [
    `Welcome to Aya Learn. Today we are exploring ${topic.name}, from ${topic.subject}, tuned for the ${levelMeta.name} level through a ${lensMeta.label} lens.`,
    lensMeta.hook(topic.name),
    `Here is the key idea: ${coreDescription}`,
    lensMeta.example(topic.name),
    topic.assessmentPrompt
      ? `Now pause and try this quick check in your own words: ${cleanMarbleText(topic.assessmentPrompt)}`
      : `Try explaining ${topic.name} to someone at home in two simple sentences.`,
  ].join(' ')

  return {
    headline: `${topic.name} — through ${lensMeta.label}`,
    readingTone: `${levelMeta.name} (${levelMeta.age}) · ${levelMeta.pace}`,
    analogyTitle: `${lensMeta.label} Connection`,
    immersiveParagraphs,
    mindMapBranches,
    audioScript,
    checkQuestion:
      (topic.assessmentPrompt && cleanMarbleText(topic.assessmentPrompt)) ||
      `Explain ${topic.name} in your own words and give one real-world example from ${lensMeta.label.toLowerCase()}.`,
    masteryRubric:
      (topic.evidence && cleanMarbleText(topic.evidence)) ||
      `Learner can explain ${topic.name} clearly without rote memorization and apply it to a fresh example.`,
    hint:
      prereqNames.length > 0
        ? `Stuck? Review "${prereqNames[0]}" first — it is the stepping stone that makes this click.`
        : `Break the problem into one tiny concrete example before generalizing the rule.`,
  }
}
