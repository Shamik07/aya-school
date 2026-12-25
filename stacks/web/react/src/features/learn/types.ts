export interface MarbleTopic {
  id: string
  subject: string
  domain: string
  name: string
  description: string
  type: string
  ageStart: number
  ageEnd: number
  assessmentPrompt: string
  evidence: string
  ncert: string[]
}

export interface MarbleDependency {
  topicId: string
  prerequisiteId: string
  strength: string
  reason: string
}

export interface MarbleCluster {
  subject: string
  domain: string
  ageRangeStart: number
  summary: string
}

export interface AyaLearnDataset {
  meta: {
    source: string
    topicCount: number
    edgeCount: number
    indiaAlignedCount: number
    subjects: string[]
  }
  topics: MarbleTopic[]
  dependencies: MarbleDependency[]
  clusters: MarbleCluster[]
}

export type MasteryStatus = 'not_started' | 'in_progress' | 'mastered'

export type LearnerLevel = 'explorer' | 'builder' | 'scholar'

export type InterestLens = 'cricket' | 'space' | 'gaming' | 'nature' | 'bharat'
