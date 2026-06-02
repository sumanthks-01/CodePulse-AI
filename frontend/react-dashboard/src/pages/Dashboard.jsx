import { useState, useEffect } from 'react'
import { activityService } from '../services/activityService'
import { streakService } from '../services/streakService'
import { useAuth } from '../hooks/useAuth'
import {
  Flame, Code2, FileEdit, Bug, Clock, Zap,
  TrendingUp, Activity, Star, Loader2
} from 'lucide-react'
import toast from 'react-hot-toast'

// ────────────────────────────────────────────────
// Stat Card
// ────────────────────────────────────────────────
function StatCard({ icon: Icon, label, value, sub, color = 'primary', delay = 0 }) {
  const colorMap = {
    primary: 'text-primary-400  bg-primary-500/10  border-primary-500/20',
    emerald: 'text-emerald-400  bg-emerald-500/10  border-emerald-500/20',
    amber:   'text-amber-400    bg-amber-500/10    border-amber-500/20',
    rose:    'text-rose-400     bg-rose-500/10     border-rose-500/20',
    violet:  'text-violet-400   bg-violet-500/10   border-violet-500/20',
    cyan:    'text-cyan-400     bg-cyan-500/10     border-cyan-500/20',
  }
  const cls = colorMap[color] ?? colorMap.primary

  return (
    <div
      className="glass-card p-5 flex items-start gap-4 animate-fade-in"
      style={{ animationDelay: `${delay}ms` }}
    >
      <div className={`p-2.5 rounded-xl border ${cls} flex-shrink-0`}>
        <Icon size={20} />
      </div>
      <div className="min-w-0">
        <p className="text-xs text-gray-500 uppercase tracking-wider font-medium">{label}</p>
        <p className="text-2xl font-bold text-white mt-0.5 leading-tight">
          {value ?? <span className="text-gray-600">—</span>}
        </p>
        {sub && <p className="text-xs text-gray-500 mt-0.5">{sub}</p>}
      </div>
    </div>
  )
}

// ────────────────────────────────────────────────
// Streak Flame Display
// ────────────────────────────────────────────────
function StreakDisplay({ streak }) {
  return (
    <div className="glass-card p-6 flex flex-col items-center justify-center text-center animate-fade-in">
      <div className="relative">
        <Flame
          size={56}
          className={streak?.currentStreak > 0 ? 'text-orange-400 drop-shadow-[0_0_16px_rgba(251,146,60,0.6)]' : 'text-gray-700'}
        />
        {streak?.currentStreak > 0 && (
          <div className="absolute inset-0 rounded-full animate-pulse-slow opacity-30 bg-orange-400 blur-xl" />
        )}
      </div>
      <p className="text-5xl font-bold text-white mt-2 tabular-nums">
        {streak?.currentStreak ?? 0}
      </p>
      <p className="text-sm text-gray-400 mt-1">Day Streak</p>
      <div className="flex items-center gap-4 mt-4 pt-4 border-t border-white/10 w-full justify-center">
        <div className="text-center">
          <p className="text-xs text-gray-500">Best</p>
          <p className="text-lg font-semibold text-amber-400">{streak?.bestStreak ?? 0}</p>
        </div>
        <div className="w-px h-8 bg-white/10" />
        <div className="text-center">
          <p className="text-xs text-gray-500">Total Days</p>
          <p className="text-lg font-semibold text-primary-400">{streak?.totalActiveDays ?? 0}</p>
        </div>
      </div>
    </div>
  )
}

// ────────────────────────────────────────────────
// Activity Feed Item
// ────────────────────────────────────────────────
const EVENT_META = {
  FILE_SAVE:    { label: 'File Saved',      icon: FileEdit, color: 'text-emerald-400' },
  FILE_OPEN:    { label: 'File Opened',     icon: Code2,    color: 'text-primary-400' },
  DEBUG_START:  { label: 'Debug Started',   icon: Bug,      color: 'text-rose-400' },
  DEBUG_STOP:   { label: 'Debug Stopped',   icon: Bug,      color: 'text-gray-500' },
  HEARTBEAT:    { label: 'Heartbeat',       icon: Activity, color: 'text-gray-600' },
}

function ActivityFeedItem({ item }) {
  const meta = EVENT_META[item.eventType] ?? { label: item.eventType, icon: Activity, color: 'text-gray-400' }
  const Icon = meta.icon
  const time = new Date(item.createdAt).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })

  return (
    <div className="flex items-center gap-3 py-2.5 border-b border-white/[0.06] last:border-0">
      <Icon size={15} className={meta.color} />
      <div className="flex-1 min-w-0">
        <p className="text-sm text-gray-300 truncate">
          {item.fileName ?? meta.label}
        </p>
        {item.projectName && (
          <p className="text-xs text-gray-600 truncate">{item.projectName}</p>
        )}
      </div>
      <div className="flex-shrink-0 flex items-center gap-2">
        {item.language && (
          <span className="text-xs px-1.5 py-0.5 rounded bg-white/[0.06] text-gray-500 font-mono">
            {item.language}
          </span>
        )}
        <span className="text-xs text-gray-600 tabular-nums">{time}</span>
      </div>
    </div>
  )
}

// ────────────────────────────────────────────────
// Dashboard Page
// ────────────────────────────────────────────────
export default function Dashboard() {
  const { user } = useAuth()
  const [summary, setSummary]   = useState(null)
  const [streak, setStreak]     = useState(null)
  const [history, setHistory]   = useState(null)
  const [loading, setLoading]   = useState(true)

  useEffect(() => {
    const load = async () => {
      try {
        const [summaryData, streakData, historyData] = await Promise.all([
          activityService.getTodaySummary(),
          streakService.getCurrentStreak(),
          activityService.getHistory(0, 15),
        ])
        setSummary(summaryData)
        setStreak(streakData)
        setHistory(historyData)
      } catch {
        toast.error('Failed to load dashboard data.')
      } finally {
        setLoading(false)
      }
    }
    load()
    // Auto-refresh every 60 seconds
    const interval = setInterval(load, 60_000)
    return () => clearInterval(interval)
  }, [])

  const greeting = () => {
    const h = new Date().getHours()
    if (h < 12) return 'Good morning'
    if (h < 17) return 'Good afternoon'
    return 'Good evening'
  }

  if (loading) {
    return (
      <div className="flex items-center justify-center h-64">
        <Loader2 size={32} className="animate-spin text-primary-400" />
      </div>
    )
  }

  return (
    <div className="space-y-6 animate-fade-in">

      {/* Header */}
      <div>
        <h2 className="text-xl font-semibold text-white">
          {greeting()}, <span className="text-primary-400">{user?.username ?? 'Developer'}</span> 👋
        </h2>
        <p className="text-sm text-gray-500 mt-0.5">Here's your coding activity for today.</p>
      </div>

      {/* Main stats grid */}
      <div className="grid grid-cols-2 lg:grid-cols-3 gap-4">
        <StatCard icon={Clock}      label="Coding Time"    value={`${summary?.codingMinutesToday ?? 0}m`} sub="today"                       color="primary"  delay={0}   />
        <StatCard icon={Zap}        label="Total Events"   value={summary?.totalEvents ?? 0}              sub="actions tracked"               color="violet"   delay={50}  />
        <StatCard icon={FileEdit}   label="File Saves"     value={summary?.fileSaves ?? 0}                sub="today"                        color="emerald"  delay={100} />
        <StatCard icon={Code2}      label="File Opens"     value={summary?.fileOpens ?? 0}                sub="today"                        color="cyan"     delay={150} />
        <StatCard icon={Bug}        label="Debug Sessions" value={summary?.debugSessions ?? 0}            sub="today"                        color="rose"     delay={200} />
        <StatCard icon={TrendingUp} label="Top Language"   value={summary?.mostUsedLanguage ?? 'N/A'}     sub="most active today"            color="amber"    delay={250} />
      </div>

      {/* Streak + Activity Feed */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-4">

        {/* Streak */}
        <StreakDisplay streak={streak} />

        {/* Recent activity */}
        <div className="lg:col-span-2 glass-card p-5 animate-fade-in" style={{ animationDelay: '100ms' }}>
          <div className="flex items-center justify-between mb-4">
            <h3 className="text-sm font-semibold text-white flex items-center gap-2">
              <Activity size={15} className="text-primary-400" /> Recent Activity
            </h3>
            <span className="text-xs text-gray-600">{history?.totalElements ?? 0} total</span>
          </div>
          {history?.content?.length > 0 ? (
            <div>
              {history.content.map(item => (
                <ActivityFeedItem key={item.id} item={item} />
              ))}
            </div>
          ) : (
            <div className="flex flex-col items-center justify-center py-10 text-center">
              <Star size={32} className="text-gray-700 mb-3" />
              <p className="text-sm text-gray-500">No activity recorded today.</p>
              <p className="text-xs text-gray-600 mt-1">Install the VS Code extension to start tracking!</p>
            </div>
          )}
        </div>
      </div>
    </div>
  )
}
