import { useState, useEffect, useCallback } from 'react'
import { questionService } from '../services/questionService'
import {
  Sparkles, ChevronDown, ChevronUp, CheckCircle2,
  Clock, SkipForward, Loader2, Code2, Filter, X, BookOpen
} from 'lucide-react'
import toast from 'react-hot-toast'

// ── Constants ─────────────────────────────────────────────────
const DIFFICULTIES = ['EASY', 'MEDIUM', 'HARD']
const STATUS_MAP   = {
  UNSOLVED:    { label: 'Unsolved',     color: 'text-gray-400  bg-gray-500/10  border-gray-500/20' },
  IN_PROGRESS: { label: 'In Progress',  color: 'text-amber-400 bg-amber-500/10 border-amber-500/20' },
  SOLVED:      { label: 'Solved',       color: 'text-emerald-400 bg-emerald-500/10 border-emerald-500/20' },
  SKIPPED:     { label: 'Skipped',      color: 'text-gray-600  bg-gray-700/10  border-gray-700/20' },
}
const DIFF_COLOR = {
  EASY:   'text-emerald-400 bg-emerald-500/10 border-emerald-500/20',
  MEDIUM: 'text-amber-400   bg-amber-500/10   border-amber-500/20',
  HARD:   'text-rose-400    bg-rose-500/10    border-rose-500/20',
}
const TOPICS = [
  'Arrays', 'Strings', 'Linked Lists', 'Trees', 'Graphs',
  'Dynamic Programming', 'Sorting', 'Binary Search', 'Recursion',
  'Hashing', 'Stacks & Queues', 'Backtracking', 'Bit Manipulation',
]
const LANGUAGES = ['Python', 'JavaScript', 'Java', 'C++', 'Go', 'Rust', 'TypeScript']

// ── Generate Modal ─────────────────────────────────────────────
function GenerateModal({ onClose, onGenerated }) {
  const [form, setForm]       = useState({ difficulty: 'MEDIUM', topic: 'Arrays', language: 'Python', customTopic: '' })
  const [generating, setGen]  = useState(false)
  const [useCustom, setCustom] = useState(false)

  const handleGenerate = async () => {
    const topic = useCustom ? form.customTopic.trim() : form.topic
    if (!topic) { toast.error('Please enter a topic.'); return }

    setGen(true)
    try {
      const question = await questionService.generate({
        difficulty: form.difficulty,
        topic,
        language: form.language,
      })
      toast.success('Question generated!')
      onGenerated(question)
      onClose()
    } catch (err) {
      toast.error(err?.response?.data?.message ?? 'Failed to generate question.')
    } finally {
      setGen(false)
    }
  }

  return (
    <div className="fixed inset-0 bg-black/60 backdrop-blur-sm z-50 flex items-center justify-center p-4">
      <div className="bg-[#1a1b2e] border border-white/10 rounded-2xl w-full max-w-md shadow-2xl animate-fade-in">
        <div className="flex items-center justify-between p-5 border-b border-white/10">
          <div className="flex items-center gap-2">
            <Sparkles size={18} className="text-primary-400" />
            <h3 className="font-semibold text-white">Generate Question</h3>
          </div>
          <button onClick={onClose} className="text-gray-500 hover:text-white transition-colors">
            <X size={18} />
          </button>
        </div>

        <div className="p-5 space-y-4">
          {/* Difficulty */}
          <div>
            <label className="text-xs font-medium text-gray-400 uppercase tracking-wider mb-2 block">Difficulty</label>
            <div className="grid grid-cols-3 gap-2">
              {DIFFICULTIES.map(d => (
                <button
                  key={d}
                  type="button"
                  onClick={() => setForm(f => ({ ...f, difficulty: d }))}
                  className={`py-2 rounded-xl text-xs font-semibold border transition-all ${
                    form.difficulty === d ? DIFF_COLOR[d] : 'border-white/10 text-gray-500 hover:border-white/20'
                  }`}
                >
                  {d}
                </button>
              ))}
            </div>
          </div>

          {/* Topic */}
          <div>
            <div className="flex items-center justify-between mb-2">
              <label className="text-xs font-medium text-gray-400 uppercase tracking-wider">Topic</label>
              <button
                type="button"
                onClick={() => setCustom(p => !p)}
                className="text-xs text-primary-400 hover:text-primary-300"
              >
                {useCustom ? 'Use preset' : 'Custom topic'}
              </button>
            </div>
            {useCustom ? (
              <input
                type="text"
                placeholder="e.g. Trie, LRU Cache, Sliding Window..."
                value={form.customTopic}
                onChange={e => setForm(f => ({ ...f, customTopic: e.target.value }))}
                className="input-field"
              />
            ) : (
              <select
                value={form.topic}
                onChange={e => setForm(f => ({ ...f, topic: e.target.value }))}
                className="input-field"
                style={{ background: 'rgba(255,255,255,0.04)' }}
              >
                {TOPICS.map(t => <option key={t} value={t} style={{ background: '#1e1f33' }}>{t}</option>)}
              </select>
            )}
          </div>

          {/* Language */}
          <div>
            <label className="text-xs font-medium text-gray-400 uppercase tracking-wider mb-2 block">Language (for examples)</label>
            <div className="flex flex-wrap gap-2">
              {LANGUAGES.map(l => (
                <button
                  key={l}
                  type="button"
                  onClick={() => setForm(f => ({ ...f, language: l }))}
                  className={`px-3 py-1 rounded-lg text-xs font-medium border transition-all ${
                    form.language === l
                      ? 'border-primary-500 bg-primary-500/10 text-primary-300'
                      : 'border-white/10 text-gray-500 hover:border-white/20'
                  }`}
                >
                  {l}
                </button>
              ))}
            </div>
          </div>
        </div>

        <div className="p-5 pt-0">
          <button
            onClick={handleGenerate}
            disabled={generating}
            className="btn-primary w-full"
          >
            {generating ? <Loader2 size={16} className="animate-spin" /> : <Sparkles size={16} />}
            {generating ? 'Generating with AI...' : 'Generate Question'}
          </button>
        </div>
      </div>
    </div>
  )
}

// ── Question Card ──────────────────────────────────────────────
function QuestionCard({ question, onUpdate }) {
  const [expanded, setExpanded] = useState(false)
  const [solution, setSolution] = useState(question.userSolution ?? '')
  const [saving, setSaving]     = useState(false)

  const status = STATUS_MAP[question.status] ?? STATUS_MAP.UNSOLVED

  const handleStatus = async (newStatus) => {
    try {
      const updated = await questionService.update(question.id, { status: newStatus })
      onUpdate(updated)
      toast.success(`Marked as ${STATUS_MAP[newStatus]?.label}`)
    } catch {
      toast.error('Failed to update status.')
    }
  }

  const handleSaveSolution = async () => {
    setSaving(true)
    try {
      const updated = await questionService.update(question.id, {
        userSolution: solution,
        status: 'IN_PROGRESS'
      })
      onUpdate(updated)
      toast.success('Solution saved!')
    } catch {
      toast.error('Failed to save solution.')
    } finally {
      setSaving(false)
    }
  }

  return (
    <div className="glass-card overflow-hidden">
      {/* Card header */}
      <button
        className="w-full text-left p-5 flex items-start gap-3"
        onClick={() => setExpanded(p => !p)}
      >
        <div className="flex-1 min-w-0">
          <div className="flex items-center gap-2 flex-wrap mb-1.5">
            <span className={`text-xs font-semibold px-2 py-0.5 rounded-lg border ${DIFF_COLOR[question.difficulty]}`}>
              {question.difficulty}
            </span>
            <span className={`text-xs font-medium px-2 py-0.5 rounded-lg border ${status.color}`}>
              {status.label}
            </span>
            <span className="text-xs text-gray-600 font-mono">{question.topic}</span>
            {question.aiProviderUsed && (
              <span className="text-xs text-gray-700 ml-auto">via {question.aiProviderUsed}</span>
            )}
          </div>
          <p className="text-sm font-semibold text-white truncate">{question.title}</p>
        </div>
        <div className="text-gray-600 flex-shrink-0 mt-0.5">
          {expanded ? <ChevronUp size={16} /> : <ChevronDown size={16} />}
        </div>
      </button>

      {/* Expanded content */}
      {expanded && (
        <div className="border-t border-white/[0.06] p-5 space-y-4 animate-fade-in">
          {/* Description */}
          <div>
            <p className="text-xs font-semibold text-gray-500 uppercase tracking-wider mb-2">Problem</p>
            <p className="text-sm text-gray-300 leading-relaxed whitespace-pre-wrap">{question.description}</p>
          </div>

          {/* Example */}
          {question.exampleInput && (
            <div className="grid grid-cols-2 gap-3">
              <div className="bg-black/20 rounded-xl p-3">
                <p className="text-xs text-gray-600 mb-1.5">Input</p>
                <p className="text-xs text-gray-300 font-mono whitespace-pre-wrap">{question.exampleInput}</p>
              </div>
              <div className="bg-black/20 rounded-xl p-3">
                <p className="text-xs text-gray-600 mb-1.5">Output</p>
                <p className="text-xs text-emerald-300 font-mono whitespace-pre-wrap">{question.exampleOutput}</p>
              </div>
            </div>
          )}

          {/* Hints */}
          {question.hints && (
            <div className="bg-amber-500/5 border border-amber-500/15 rounded-xl p-3">
              <p className="text-xs font-semibold text-amber-400 mb-1">💡 Hint</p>
              <p className="text-xs text-gray-400 whitespace-pre-wrap">{question.hints}</p>
            </div>
          )}

          {/* Solution editor */}
          <div>
            <p className="text-xs font-semibold text-gray-500 uppercase tracking-wider mb-2">Your Solution</p>
            <textarea
              value={solution}
              onChange={e => setSolution(e.target.value)}
              placeholder="Write your solution here..."
              rows={6}
              className="w-full bg-black/20 border border-white/10 rounded-xl p-3 text-sm text-gray-300 font-mono
                         focus:outline-none focus:border-primary-500/50 resize-y transition-colors"
            />
          </div>

          {/* Actions */}
          <div className="flex items-center gap-2 flex-wrap">
            <button
              onClick={handleSaveSolution}
              disabled={saving}
              className="btn-primary text-xs py-1.5 px-3"
            >
              {saving ? <Loader2 size={12} className="animate-spin" /> : null}
              Save
            </button>
            <button
              onClick={() => handleStatus('SOLVED')}
              className="flex items-center gap-1.5 text-xs px-3 py-1.5 rounded-lg border border-emerald-500/30 text-emerald-400 hover:bg-emerald-500/10 transition-all"
            >
              <CheckCircle2 size={12} /> Mark Solved
            </button>
            <button
              onClick={() => handleStatus('IN_PROGRESS')}
              className="flex items-center gap-1.5 text-xs px-3 py-1.5 rounded-lg border border-amber-500/30 text-amber-400 hover:bg-amber-500/10 transition-all"
            >
              <Clock size={12} /> In Progress
            </button>
            <button
              onClick={() => handleStatus('SKIPPED')}
              className="flex items-center gap-1.5 text-xs px-3 py-1.5 rounded-lg border border-white/10 text-gray-500 hover:bg-white/5 transition-all"
            >
              <SkipForward size={12} /> Skip
            </button>
          </div>
        </div>
      )}
    </div>
  )
}

// ── Questions Page ─────────────────────────────────────────────
export default function Questions() {
  const [questions, setQuestions]   = useState([])
  const [totalElements, setTotal]   = useState(0)
  const [page, setPage]             = useState(0)
  const [loading, setLoading]       = useState(true)
  const [showModal, setShowModal]   = useState(false)
  const [filterStatus, setFilterStatus]   = useState('')
  const [filterDifficulty, setFilterDiff] = useState('')

  const loadQuestions = useCallback(async (p = 0) => {
    setLoading(true)
    try {
      const result = await questionService.list({
        status: filterStatus || undefined,
        difficulty: filterDifficulty || undefined,
        page: p,
        size: 10,
      })
      setQuestions(result.content ?? [])
      setTotal(result.totalElements ?? 0)
      setPage(p)
    } catch {
      toast.error('Failed to load questions.')
    } finally {
      setLoading(false)
    }
  }, [filterStatus, filterDifficulty])

  useEffect(() => { loadQuestions(0) }, [loadQuestions])

  const handleUpdate = (updated) => {
    setQuestions(qs => qs.map(q => q.id === updated.id ? updated : q))
  }

  const handleGenerated = (question) => {
    setQuestions(qs => [question, ...qs])
    setTotal(t => t + 1)
  }

  const clearFilters = () => { setFilterStatus(''); setFilterDiff('') }

  return (
    <div className="space-y-5 animate-fade-in">

      {/* Header */}
      <div className="flex items-center justify-between">
        <div>
          <h2 className="text-xl font-semibold text-white">Practice Questions</h2>
          <p className="text-sm text-gray-500 mt-0.5">{totalElements} questions in your library</p>
        </div>
        <button
          id="generate-question-btn"
          onClick={() => setShowModal(true)}
          className="btn-primary"
        >
          <Sparkles size={15} /> Generate Question
        </button>
      </div>

      {/* Filters */}
      <div className="flex items-center gap-3 flex-wrap">
        <Filter size={14} className="text-gray-600" />
        <select
          value={filterStatus}
          onChange={e => setFilterStatus(e.target.value)}
          className="text-xs bg-white/[0.04] border border-white/10 rounded-lg px-3 py-1.5 text-gray-400 focus:outline-none focus:border-primary-500/50"
          style={{ background: 'rgba(255,255,255,0.04)' }}
        >
          <option value="" style={{ background: '#1e1f33' }}>All Status</option>
          {Object.entries(STATUS_MAP).map(([k, v]) => (
            <option key={k} value={k} style={{ background: '#1e1f33' }}>{v.label}</option>
          ))}
        </select>
        <select
          value={filterDifficulty}
          onChange={e => setFilterDiff(e.target.value)}
          className="text-xs bg-white/[0.04] border border-white/10 rounded-lg px-3 py-1.5 text-gray-400 focus:outline-none focus:border-primary-500/50"
          style={{ background: 'rgba(255,255,255,0.04)' }}
        >
          <option value="" style={{ background: '#1e1f33' }}>All Difficulty</option>
          {DIFFICULTIES.map(d => <option key={d} value={d} style={{ background: '#1e1f33' }}>{d}</option>)}
        </select>
        {(filterStatus || filterDifficulty) && (
          <button onClick={clearFilters} className="text-xs text-gray-500 hover:text-gray-300 flex items-center gap-1">
            <X size={12} /> Clear
          </button>
        )}
      </div>

      {/* Question list */}
      {loading ? (
        <div className="flex items-center justify-center h-48">
          <Loader2 size={28} className="animate-spin text-primary-400" />
        </div>
      ) : questions.length === 0 ? (
        <div className="glass-card p-12 flex flex-col items-center justify-center text-center">
          <BookOpen size={40} className="text-gray-700 mb-4" />
          <p className="text-gray-400 font-medium">No questions yet</p>
          <p className="text-sm text-gray-600 mt-1 mb-5">
            Click "Generate Question" to create your first AI-powered coding challenge.
          </p>
          <button onClick={() => setShowModal(true)} className="btn-primary">
            <Sparkles size={15} /> Generate your first question
          </button>
        </div>
      ) : (
        <div className="space-y-3">
          {questions.map(q => (
            <QuestionCard key={q.id} question={q} onUpdate={handleUpdate} />
          ))}
        </div>
      )}

      {/* Pagination */}
      {totalElements > 10 && (
        <div className="flex items-center justify-center gap-2 pt-2">
          <button
            onClick={() => loadQuestions(page - 1)}
            disabled={page === 0}
            className="px-4 py-1.5 text-sm rounded-lg border border-white/10 text-gray-400 hover:bg-white/5 disabled:opacity-30 transition-all"
          >
            Previous
          </button>
          <span className="text-xs text-gray-600">Page {page + 1} of {Math.ceil(totalElements / 10)}</span>
          <button
            onClick={() => loadQuestions(page + 1)}
            disabled={(page + 1) * 10 >= totalElements}
            className="px-4 py-1.5 text-sm rounded-lg border border-white/10 text-gray-400 hover:bg-white/5 disabled:opacity-30 transition-all"
          >
            Next
          </button>
        </div>
      )}

      {/* Generate modal */}
      {showModal && (
        <GenerateModal onClose={() => setShowModal(false)} onGenerated={handleGenerated} />
      )}
    </div>
  )
}
