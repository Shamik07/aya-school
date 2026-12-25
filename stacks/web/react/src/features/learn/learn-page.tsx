import { useEffect, useMemo, useState } from 'react'
import { Link } from 'react-router-dom'
import {
  ArrowLeft,
  ArrowRight,
  Award,
  BookOpen,
  CheckCircle2,
  Circle,
  Clock,
  GitBranch,
  Headphones,
  Lightbulb,
  Network,
  Search,
  Sparkles,
  Volume2,
  VolumeX,
} from 'lucide-react'
import { Button } from '@/components/ui/button'
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card'
import { Input } from '@/components/ui/input'
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs'
import { LoadingState } from '@/components/shared/async-state'
import { buildLearnYourWayChapter } from './learn-your-way'
import type { AyaLearnDataset, InterestLens, LearnerLevel, MarbleTopic, MasteryStatus } from './types'

const MASTERY_STORAGE_KEY = 'aya_learn_mastery_v1'

const LEVELS: { id: LearnerLevel; label: string; sub: string }[] = [
  { id: 'explorer', label: 'Explorer', sub: 'Ages 6–8' },
  { id: 'builder', label: 'Builder', sub: 'Ages 9–11' },
  { id: 'scholar', label: 'Scholar', sub: 'Ages 12+' },
]

const LENSES: { id: InterestLens; label: string }[] = [
  { id: 'cricket', label: 'Cricket' },
  { id: 'space', label: 'Space & Rockets' },
  { id: 'gaming', label: 'Gaming' },
  { id: 'nature', label: 'Nature' },
  { id: 'bharat', label: 'Everyday Bharat' },
]

function loadSavedMastery(): Record<string, MasteryStatus> {
  try {
    const raw = window.localStorage.getItem(MASTERY_STORAGE_KEY)
    if (!raw) return {}
    return JSON.parse(raw) as Record<string, MasteryStatus>
  } catch {
    return {}
  }
}

export function LearnPage() {
  const [dataset, setDataset] = useState<AyaLearnDataset | null>(null)
  const [loadError, setLoadError] = useState('')
  const [indiaOnly, setIndiaOnly] = useState(true)
  const [subject, setSubject] = useState<string>('All')
  const [query, setQuery] = useState('')
  const [selectedId, setSelectedId] = useState<string>('')
  const [mastery, setMastery] = useState<Record<string, MasteryStatus>>(() => loadSavedMastery())
  const [level, setLevel] = useState<LearnerLevel>('builder')
  const [lens, setLens] = useState<InterestLens>('space')
  const [showRubric, setShowRubric] = useState(false)
  const [learnerAnswer, setLearnerAnswer] = useState('')
  const [speaking, setSpeaking] = useState(false)

  useEffect(() => {
    let active = true
    fetch('/data/aya-learn-graph.json')
      .then((res) => {
        if (!res.ok) throw new Error('Failed to load taxonomy')
        return res.json() as Promise<AyaLearnDataset>
      })
      .then((data) => {
        if (!active) return
        setDataset(data)
        const firstIndia = data.topics.find((t) => t.ncert.length > 0 && t.subject === 'Science')
          ?? data.topics.find((t) => t.ncert.length > 0)
          ?? data.topics[0]
        if (firstIndia) setSelectedId(firstIndia.id)
      })
      .catch(() => {
        if (active) setLoadError('Could not load the Marble NCERT/CBSE concept graph.')
      })
    return () => {
      active = false
      if (typeof window !== 'undefined' && 'speechSynthesis' in window) {
        window.speechSynthesis.cancel()
      }
    }
  }, [])

  const topicMap = useMemo(() => {
    const map = new Map<string, MarbleTopic>()
    if (!dataset) return map
    for (const t of dataset.topics) map.set(t.id, t)
    return map
  }, [dataset])

  const filteredTopics = useMemo(() => {
    if (!dataset) return []
    const q = query.trim().toLowerCase()
    return dataset.topics.filter((t) => {
      if (indiaOnly && t.ncert.length === 0) return false
      if (subject !== 'All' && t.subject !== subject) return false
      if (!q) return true
      return (
        t.name.toLowerCase().includes(q) ||
        t.domain.toLowerCase().includes(q) ||
        t.description.toLowerCase().includes(q) ||
        t.ncert.some((code) => code.toLowerCase().includes(q))
      )
    })
  }, [dataset, indiaOnly, subject, query])

  const selectedTopic = useMemo(() => {
    if (!dataset) return null
    return topicMap.get(selectedId) ?? filteredTopics[0] ?? dataset.topics[0] ?? null
  }, [dataset, topicMap, selectedId, filteredTopics])

  const { prereqEdges, unlockEdges } = useMemo(() => {
    if (!dataset || !selectedTopic) return { prereqEdges: [], unlockEdges: [] }
    return {
      prereqEdges: dataset.dependencies.filter((d) => d.topicId === selectedTopic.id),
      unlockEdges: dataset.dependencies.filter((d) => d.prerequisiteId === selectedTopic.id),
    }
  }, [dataset, selectedTopic])

  const prereqTopics = useMemo(
    () => prereqEdges.map((e) => topicMap.get(e.prerequisiteId)).filter((t): t is MarbleTopic => Boolean(t)),
    [prereqEdges, topicMap],
  )

  const unlockTopics = useMemo(
    () => unlockEdges.map((e) => topicMap.get(e.topicId)).filter((t): t is MarbleTopic => Boolean(t)),
    [unlockEdges, topicMap],
  )

  const chapter = useMemo(() => {
    if (!selectedTopic) return null
    return buildLearnYourWayChapter(selectedTopic, level, lens, prereqTopics, unlockTopics)
  }, [selectedTopic, level, lens, prereqTopics, unlockTopics])

  const masteredCount = useMemo(
    () => Object.values(mastery).filter((s) => s === 'mastered').length,
    [mastery],
  )

  const indiaMasteredCount = useMemo(() => {
    if (!dataset) return 0
    return dataset.topics.filter((t) => t.ncert.length > 0 && mastery[t.id] === 'mastered').length
  }, [dataset, mastery])

  function updateMastery(topicId: string, status: MasteryStatus) {
    const next = { ...mastery, [topicId]: status }
    setMastery(next)
    try {
      window.localStorage.setItem(MASTERY_STORAGE_KEY, JSON.stringify(next))
    } catch {
      // ignore storage quota failures
    }
  }

  function selectConcept(id: string) {
    setSelectedId(id)
    setShowRubric(false)
    setLearnerAnswer('')
    if (speaking && typeof window !== 'undefined' && 'speechSynthesis' in window) {
      window.speechSynthesis.cancel()
      setSpeaking(false)
    }
  }

  function toggleAudio() {
    if (!chapter || typeof window === 'undefined' || !('speechSynthesis' in window)) return
    if (speaking) {
      window.speechSynthesis.cancel()
      setSpeaking(false)
      return
    }
    window.speechSynthesis.cancel()
    const utterance = new SpeechSynthesisUtterance(chapter.audioScript)
    utterance.rate = 0.96
    utterance.onend = () => setSpeaking(false)
    utterance.onerror = () => setSpeaking(false)
    setSpeaking(true)
    window.speechSynthesis.speak(utterance)
  }

  const indiaTotal = dataset?.meta.indiaAlignedCount ?? 313
  const ncertPercent = Math.min(100, Math.round((indiaMasteredCount / Math.max(1, indiaTotal)) * 100))

  return (
    <div className="min-h-screen bg-background text-foreground">
      <header className="sticky top-0 z-20 border-b border-border bg-card/95 backdrop-blur">
        <div className="mx-auto flex h-16 max-w-7xl items-center justify-between gap-4 px-4 sm:px-6">
          <div className="flex items-center gap-3">
            <Link to="/" className="flex items-center gap-2 text-base font-semibold tracking-tight">
              <span className="inline-flex h-8 w-8 items-center justify-center rounded-md bg-primary text-sm font-bold text-primary-foreground">
                A
              </span>
              <span>Aya Learn</span>
            </Link>
            <span className="hidden rounded-full border border-border bg-secondary px-2.5 py-0.5 text-xs font-medium text-secondary-foreground md:inline">
              NCERT / CBSE Mastery Graph + Learn-Your-Way
            </span>
          </div>
          <div className="flex items-center gap-2">
            <div className="hidden items-center gap-2 rounded-md border border-border bg-background px-3 py-1.5 text-xs sm:flex">
              <Award className="h-3.5 w-3.5 text-primary" aria-hidden="true" />
              <span className="font-medium">{masteredCount} mastered</span>
              <span className="text-muted-foreground">· NIOS/NCERT {ncertPercent}%</span>
            </div>
            <Button variant="ghost" size="sm" asChild>
              <Link to="/campus">Aya Campus</Link>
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

      <main id="main-content" tabIndex={-1} className="mx-auto max-w-7xl px-4 py-6 sm:px-6">
        {loadError && (
          <Card className="mx-auto max-w-lg">
            <CardHeader>
              <CardTitle>Could not load Aya Learn</CardTitle>
              <CardDescription>{loadError}</CardDescription>
            </CardHeader>
            <CardContent>
              <Button onClick={() => window.location.reload()}>Retry</Button>
            </CardContent>
          </Card>
        )}

        {!dataset && !loadError && <LoadingState label="Loading 1,810 Marble concepts & NCERT dependency graph…" />}

        {dataset && selectedTopic && chapter && (
          <div className="space-y-6">
            {/* Homeschool & Certification Readiness Strip */}
            <section
              aria-label="Homeschool and certification readiness"
              className="grid gap-4 rounded-xl border border-border bg-card p-4 sm:grid-cols-4"
            >
              <div>
                <p className="text-xs font-medium text-muted-foreground">Open Knowledge Graph</p>
                <p className="mt-1 text-lg font-semibold">
                  {dataset.meta.topicCount.toLocaleString()} concepts · {dataset.meta.edgeCount.toLocaleString()} links
                </p>
              </div>
              <div>
                <p className="text-xs font-medium text-muted-foreground">India NCERT / CBSE Mapped</p>
                <p className="mt-1 text-lg font-semibold">{dataset.meta.indiaAlignedCount} core outcomes</p>
              </div>
              <div>
                <p className="text-xs font-medium text-muted-foreground">Learner Mastery</p>
                <p className="mt-1 text-lg font-semibold">
                  {masteredCount} mastered · {indiaMasteredCount}/{indiaTotal} NCERT
                </p>
              </div>
              <div>
                <p className="text-xs font-medium text-muted-foreground">Certification Pathways</p>
                <p className="mt-1 text-sm font-medium">NIOS · CBSE Private · IGCSE · Portfolio</p>
              </div>
            </section>

            {/* Main 2-Column Studio */}
            <div className="grid gap-6 lg:grid-cols-12">
              {/* Left Rail: Concept Browser */}
              <section aria-label="Concept navigator" className="space-y-4 lg:col-span-4">
                <Card>
                  <CardHeader className="pb-3">
                    <div className="flex items-center justify-between gap-2">
                      <CardTitle className="text-base">Concept Explorer</CardTitle>
                      <Button
                        size="sm"
                        variant={indiaOnly ? 'default' : 'outline'}
                        aria-pressed={indiaOnly}
                        onClick={() => setIndiaOnly((v) => !v)}
                      >
                        {indiaOnly ? 'India NCERT Only' : 'All Global (1,810)'}
                      </Button>
                    </div>
                    <CardDescription>
                      Pick any concept to trace its prerequisites and generate a personalized lesson.
                    </CardDescription>
                  </CardHeader>
                  <CardContent className="space-y-3">
                    <div className="relative">
                      <Search
                        className="pointer-events-none absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground"
                        aria-hidden="true"
                      />
                      <Input
                        aria-label="Search concepts or NCERT codes"
                        placeholder="Search fractions, sound, solar system…"
                        value={query}
                        onChange={(e) => setQuery(e.target.value)}
                        className="pl-9"
                      />
                    </div>

                    <div className="flex flex-wrap gap-1.5" role="group" aria-label="Filter by subject">
                      {['All', 'Mathematics', 'Science', 'English', 'Computing', 'History', 'Geography'].map((sub) => (
                        <Button
                          key={sub}
                          type="button"
                          size="sm"
                          variant={subject === sub ? 'default' : 'secondary'}
                          onClick={() => setSubject(sub)}
                          className="h-7 px-2.5 text-xs"
                        >
                          {sub}
                        </Button>
                      ))}
                    </div>

                    <p className="text-xs text-muted-foreground" role="status">
                      Showing {Math.min(filteredTopics.length, 60)} of {filteredTopics.length} matching concepts
                    </p>

                    <div className="max-h-[460px] space-y-1.5 overflow-y-auto pr-1">
                      {filteredTopics.slice(0, 60).map((t) => {
                        const isSelected = t.id === selectedTopic.id
                        const status = mastery[t.id] ?? 'not_started'
                        return (
                          <button
                            key={t.id}
                            type="button"
                            onClick={() => selectConcept(t.id)}
                            className={`w-full rounded-lg border p-3 text-left transition-colors ${
                              isSelected
                                ? 'border-primary bg-primary/10'
                                : 'border-border bg-background hover:bg-accent'
                            }`}
                          >
                            <div className="flex items-start justify-between gap-2">
                              <span className="text-sm font-medium leading-snug">{t.name}</span>
                              {status === 'mastered' ? (
                                <CheckCircle2 className="mt-0.5 h-4 w-4 shrink-0 text-primary" aria-label="Mastered" />
                              ) : status === 'in_progress' ? (
                                <Clock className="mt-0.5 h-4 w-4 shrink-0 text-muted-foreground" aria-label="In progress" />
                              ) : (
                                <Circle className="mt-0.5 h-4 w-4 shrink-0 text-muted-foreground/40" aria-label="Not started" />
                              )}
                            </div>
                            <p className="mt-1 text-xs text-muted-foreground">
                              {t.subject} · Ages {t.ageStart}–{t.ageEnd}
                              {t.ncert.length > 0 ? ' · NCERT' : ''}
                            </p>
                          </button>
                        )
                      })}
                      {filteredTopics.length === 0 && (
                        <div className="rounded-lg border border-dashed border-border p-6 text-center text-sm text-muted-foreground">
                          No concepts match that filter. Try clearing the search or switching to All Global.
                        </div>
                      )}
                    </div>
                  </CardContent>
                </Card>
              </section>

              {/* Right Main Area: Dependency Graph + Learn-Your-Way Studio */}
              <section aria-label="Mastery graph and Learn Your Way studio" className="space-y-6 lg:col-span-8">
                {/* Interactive Prerequisite -> Concept -> Unlocks Graph Card */}
                <Card>
                  <CardHeader className="pb-4">
                    <div className="flex flex-wrap items-start justify-between gap-3">
                      <div>
                        <p className="text-xs font-medium text-muted-foreground">
                          {selectedTopic.subject} · {selectedTopic.domain} · Ages {selectedTopic.ageStart}–
                          {selectedTopic.ageEnd}
                        </p>
                        <CardTitle className="mt-1 text-2xl">{selectedTopic.name}</CardTitle>
                        {selectedTopic.ncert.length > 0 && (
                          <p className="mt-1.5 text-xs text-primary">
                            NCERT Alignment: {selectedTopic.ncert.slice(0, 2).join(' · ')}
                          </p>
                        )}
                      </div>
                      <div className="flex flex-wrap gap-1.5" role="group" aria-label="Set mastery status">
                        {(
                          [
                            ['not_started', 'Not started'],
                            ['in_progress', 'Learning'],
                            ['mastered', 'Mastered'],
                          ] as [MasteryStatus, string][]
                        ).map(([st, label]) => (
                          <Button
                            key={st}
                            size="sm"
                            variant={(mastery[selectedTopic.id] ?? 'not_started') === st ? 'default' : 'outline'}
                            onClick={() => updateMastery(selectedTopic.id, st)}
                          >
                            {label}
                          </Button>
                        ))}
                      </div>
                    </div>
                  </CardHeader>
                  <CardContent className="space-y-4">
                    <div className="grid gap-4 md:grid-cols-3">
                      {/* Prerequisites Column */}
                      <div className="space-y-2 rounded-lg border border-border bg-muted/40 p-3">
                        <p className="flex items-center gap-1.5 text-xs font-semibold uppercase tracking-wide text-muted-foreground">
                          <GitBranch className="h-3.5 w-3.5" aria-hidden="true" />
                          Learn First ({prereqTopics.length})
                        </p>
                        {prereqTopics.length === 0 ? (
                          <p className="text-xs text-muted-foreground">
                            Entry-level foundation. Ready to start immediately.
                          </p>
                        ) : (
                          <div className="space-y-2">
                            {prereqEdges.map((edge) => {
                              const p = topicMap.get(edge.prerequisiteId)
                              if (!p) return null
                              const pMastered = mastery[p.id] === 'mastered'
                              return (
                                <button
                                  key={p.id}
                                  type="button"
                                  onClick={() => selectConcept(p.id)}
                                  className="w-full rounded-md border border-border bg-card p-2 text-left text-xs hover:border-primary"
                                >
                                  <div className="flex items-center justify-between gap-1 font-medium">
                                    <span>{p.name}</span>
                                    {pMastered && <CheckCircle2 className="h-3.5 w-3.5 shrink-0 text-primary" />}
                                  </div>
                                  {edge.reason && (
                                    <p className="mt-1 line-clamp-2 text-muted-foreground">{edge.reason}</p>
                                  )}
                                </button>
                              )
                            })}
                          </div>
                        )}
                      </div>

                      {/* Current Concept Focus */}
                      <div className="flex flex-col justify-between rounded-lg border-2 border-primary bg-primary/5 p-4">
                        <div>
                          <p className="text-xs font-semibold uppercase tracking-wide text-primary">Active Concept</p>
                          <p className="mt-1 text-base font-semibold">{selectedTopic.name}</p>
                          <p className="mt-2 text-xs leading-relaxed text-muted-foreground">
                            {selectedTopic.description}
                          </p>
                        </div>
                        <p className="mt-3 text-xs font-medium text-foreground">
                          Click any prerequisite or unlocked node to walk the graph.
                        </p>
                      </div>

                      {/* Unlocks Next Column */}
                      <div className="space-y-2 rounded-lg border border-border bg-muted/40 p-3">
                        <p className="flex items-center gap-1.5 text-xs font-semibold uppercase tracking-wide text-muted-foreground">
                          <ArrowRight className="h-3.5 w-3.5" aria-hidden="true" />
                          Unlocks Next ({unlockTopics.length})
                        </p>
                        {unlockTopics.length === 0 ? (
                          <p className="text-xs text-muted-foreground">
                            Capstone concept in this skill chain.
                          </p>
                        ) : (
                          <div className="space-y-2">
                            {unlockEdges.slice(0, 5).map((edge) => {
                              const u = topicMap.get(edge.topicId)
                              if (!u) return null
                              return (
                                <button
                                  key={u.id}
                                  type="button"
                                  onClick={() => selectConcept(u.id)}
                                  className="w-full rounded-md border border-border bg-card p-2 text-left text-xs hover:border-primary"
                                >
                                  <p className="font-medium">{u.name}</p>
                                  {edge.reason && (
                                    <p className="mt-1 line-clamp-2 text-muted-foreground">{edge.reason}</p>
                                  )}
                                </button>
                              )
                            })}
                          </div>
                        )}
                      </div>
                    </div>
                  </CardContent>
                </Card>

                {/* Learn-Your-Way Multimodal Transformer */}
                <Card>
                  <CardHeader>
                    <div className="flex flex-wrap items-center justify-between gap-3">
                      <div>
                        <CardTitle className="flex items-center gap-2 text-lg">
                          <Sparkles className="h-5 w-5 text-primary" aria-hidden="true" />
                          Learn-Your-Way Chapter Studio
                        </CardTitle>
                        <CardDescription>
                          Personalize this concept by reading level and interest lens (inspired by Google LearnLM
                          arXiv:2509.13348).
                        </CardDescription>
                      </div>
                    </div>

                    <div className="mt-4 flex flex-wrap gap-4 border-t border-border pt-4">
                      <div className="space-y-1.5">
                        <p className="text-xs font-medium text-muted-foreground">1. Reading Level</p>
                        <div className="flex flex-wrap gap-1.5">
                          {LEVELS.map((l) => (
                            <Button
                              key={l.id}
                              size="sm"
                              variant={level === l.id ? 'default' : 'outline'}
                              onClick={() => setLevel(l.id)}
                              className="h-8 text-xs"
                            >
                              {l.label} ({l.sub})
                            </Button>
                          ))}
                        </div>
                      </div>

                      <div className="space-y-1.5">
                        <p className="text-xs font-medium text-muted-foreground">2. Interest Lens</p>
                        <div className="flex flex-wrap gap-1.5">
                          {LENSES.map((item) => (
                            <Button
                              key={item.id}
                              size="sm"
                              variant={lens === item.id ? 'default' : 'secondary'}
                              onClick={() => setLens(item.id)}
                              className="h-8 text-xs"
                            >
                              {item.label}
                            </Button>
                          ))}
                        </div>
                      </div>
                    </div>
                  </CardHeader>

                  <CardContent>
                    <Tabs defaultValue="immersive">
                      <TabsList className="grid w-full grid-cols-4">
                        <TabsTrigger value="immersive">
                          <BookOpen className="mr-1.5 h-3.5 w-3.5" aria-hidden="true" />
                          Lesson
                        </TabsTrigger>
                        <TabsTrigger value="mindmap">
                          <Network className="mr-1.5 h-3.5 w-3.5" aria-hidden="true" />
                          Mind Map
                        </TabsTrigger>
                        <TabsTrigger value="audio">
                          <Headphones className="mr-1.5 h-3.5 w-3.5" aria-hidden="true" />
                          Audio
                        </TabsTrigger>
                        <TabsTrigger value="quiz">
                          <Lightbulb className="mr-1.5 h-3.5 w-3.5" aria-hidden="true" />
                          Mastery Check
                        </TabsTrigger>
                      </TabsList>

                      <TabsContent value="immersive" className="mt-4 space-y-3">
                        <div className="rounded-lg border border-border bg-muted/30 p-4">
                          <h3 className="text-base font-semibold">{chapter.headline}</h3>
                          <p className="mt-0.5 text-xs text-muted-foreground">{chapter.readingTone}</p>
                          <div className="mt-4 space-y-3 text-sm leading-relaxed">
                            {chapter.immersiveParagraphs.map((para, idx) => (
                              <p key={idx}>{para}</p>
                            ))}
                          </div>
                        </div>
                      </TabsContent>

                      <TabsContent value="mindmap" className="mt-4">
                        <div className="grid gap-3 sm:grid-cols-2">
                          {chapter.mindMapBranches.map((branch) => (
                            <div key={branch.label} className="rounded-lg border border-border bg-card p-3.5">
                              <p className="text-xs font-semibold uppercase tracking-wide text-primary">
                                {branch.label}
                              </p>
                              <p className="mt-1.5 text-sm text-foreground">{branch.detail}</p>
                            </div>
                          ))}
                        </div>
                      </TabsContent>

                      <TabsContent value="audio" className="mt-4 space-y-4">
                        <div className="flex flex-wrap items-center justify-between gap-3 rounded-lg border border-border bg-muted/30 p-4">
                          <div>
                            <p className="text-sm font-semibold">2-Minute Spoken Lesson</p>
                            <p className="text-xs text-muted-foreground">
                              Listen aloud using browser speech synthesis (Gemini TTS upgrade ready via FastAPI).
                            </p>
                          </div>
                          <Button onClick={toggleAudio} variant={speaking ? 'destructive' : 'default'}>
                            {speaking ? (
                              <>
                                <VolumeX className="mr-2 h-4 w-4" aria-hidden="true" />
                                Stop Audio
                              </>
                            ) : (
                              <>
                                <Volume2 className="mr-2 h-4 w-4" aria-hidden="true" />
                                Play Lesson Aloud
                              </>
                            )}
                          </Button>
                        </div>
                        <p className="rounded-lg border border-border bg-card p-4 text-sm leading-relaxed text-muted-foreground">
                          {chapter.audioScript}
                        </p>
                      </TabsContent>

                      <TabsContent value="quiz" className="mt-4 space-y-4">
                        <div className="rounded-lg border border-border bg-muted/30 p-4 space-y-3">
                          <p className="text-xs font-semibold uppercase tracking-wide text-primary">
                            Mastery Verification Prompt
                          </p>
                          <p className="text-sm font-medium leading-relaxed">{chapter.checkQuestion}</p>
                          <textarea
                            aria-label="Your explanation"
                            rows={3}
                            value={learnerAnswer}
                            onChange={(e) => setLearnerAnswer(e.target.value)}
                            placeholder="Write or talk through your answer in your own words…"
                            className="w-full rounded-md border border-input bg-background px-3 py-2 text-sm text-foreground placeholder:text-muted-foreground focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring"
                          />
                          <div className="flex flex-wrap items-center gap-2">
                            <Button size="sm" onClick={() => setShowRubric(true)}>
                              Check Against Mastery Rubric
                            </Button>
                            <Button
                              size="sm"
                              variant="outline"
                              onClick={() => updateMastery(selectedTopic.id, 'mastered')}
                            >
                              Mark Concept Mastered
                            </Button>
                          </div>
                          {showRubric && (
                            <div className="mt-2 rounded-md border border-primary/30 bg-primary/5 p-3 text-sm space-y-1.5">
                              <p className="font-semibold text-primary">Evidence of Mastery:</p>
                              <p>{chapter.masteryRubric}</p>
                              <p className="text-xs text-muted-foreground">{chapter.hint}</p>
                            </div>
                          )}
                        </div>
                      </TabsContent>
                    </Tabs>
                  </CardContent>
                </Card>
              </section>
            </div>
          </div>
        )}
      </main>
    </div>
  )
}
