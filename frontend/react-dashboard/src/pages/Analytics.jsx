import { useState, useEffect } from 'react'
import { analyticsService } from '../services/analyticsService'
import {
  AreaChart, Area, BarChart, Bar, PieChart, Pie, Cell,
  XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer, Legend
} from 'recharts'
import { Calendar, Clock, Zap, Code2, Loader2 } from 'lucide-react'
import toast from 'react-hot-toast'

// Language color palette
const LANG_COLORS = [
  '#818cf8', '#34d399', '#f59e0b', '#f87171',
  '#38bdf8', '#a78bfa', '#fb923c', '#4ade80',
]

const CustomTooltip = ({ active, payload, label }) => {
  if (!active || !payload?.length) return null
  return (
    <div className="bg-[#1e1f33] border border-white/10 rounded-xl p-3 shadow-xl text-sm">
      <p className="text-gray-400 mb-2 font-medium">{label}</p>
      {payload.map((p, i) => (
        <p key={i} style={{ color: p.color }}>
          {p.name}: <span className="text-white font-semibold">{p.value}</span>
        </p>
      ))}
    </div>
  )
}

const PieTooltip = ({ active, payload }) => {
  if (!active || !payload?.length) return null
  return (
    <div className="bg-[#1e1f33] border border-white/10 rounded-xl p-3 shadow-xl text-sm">
      <p style={{ color: payload[0].payload.fill }} className="font-semibold">{payload[0].name}</p>
      <p className="text-white">{payload[0].value} events ({payload[0].payload.percentage}%)</p>
    </div>
  )
}

function SummaryCard({ icon: Icon, label, value, color }) {
  return (
    <div className="glass-card p-5 flex items-center gap-4">
      <div className={`p-3 rounded-xl ${color}`}>
        <Icon size={20} />
      </div>
      <div>
        <p className="text-xs text-gray-500 uppercase tracking-wider">{label}</p>
        <p className="text-2xl font-bold text-white">{value}</p>
      </div>
    </div>
  )
}

export default function Analytics() {
  const [data, setData]       = useState(null)
  const [days, setDays]       = useState(7)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    const load = async () => {
      setLoading(true)
      try {
        const result = await analyticsService.getAnalytics(days)
        setData(result)
      } catch {
        toast.error('Failed to load analytics.')
      } finally {
        setLoading(false)
      }
    }
    load()
  }, [days])

  if (loading) {
    return (
      <div className="flex items-center justify-center h-64">
        <Loader2 size={32} className="animate-spin text-primary-400" />
      </div>
    )
  }

  const formatMinutes = (m) => m >= 60 ? `${Math.floor(m/60)}h ${m%60}m` : `${m}m`

  // Format X axis labels to show just day/month
  const formatDate = (dateStr) => {
    const d = new Date(dateStr)
    return d.toLocaleDateString('en-US', { month: 'short', day: 'numeric' })
  }

  return (
    <div className="space-y-6 animate-fade-in">

      {/* Header + period toggle */}
      <div className="flex items-center justify-between">
        <div>
          <h2 className="text-xl font-semibold text-white">Analytics</h2>
          <p className="text-sm text-gray-500 mt-0.5">{data?.periodLabel}</p>
        </div>
        <div className="flex gap-2">
          {[7, 30].map(d => (
            <button
              key={d}
              onClick={() => setDays(d)}
              className={`px-4 py-1.5 rounded-lg text-sm font-medium transition-all ${
                days === d
                  ? 'bg-primary-600 text-white'
                  : 'bg-white/[0.04] text-gray-400 hover:bg-white/[0.08]'
              }`}
            >
              {d}d
            </button>
          ))}
        </div>
      </div>

      {/* Summary cards */}
      <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
        <SummaryCard icon={Clock}    label="Coding Time"  value={formatMinutes(data?.totalCodingMinutes ?? 0)} color="bg-primary-500/10 text-primary-400" />
        <SummaryCard icon={Zap}      label="Total Events" value={data?.totalEvents ?? 0}                       color="bg-violet-500/10 text-violet-400" />
        <SummaryCard icon={Calendar} label="Active Days"  value={data?.activeDays ?? 0}                        color="bg-emerald-500/10 text-emerald-400" />
        <SummaryCard icon={Code2}    label="Languages"    value={data?.languageStats?.length ?? 0}             color="bg-amber-500/10 text-amber-400" />
      </div>

      {/* Activity chart */}
      <div className="glass-card p-6">
        <h3 className="text-sm font-semibold text-white mb-5">Coding Activity</h3>
        <ResponsiveContainer width="100%" height={220}>
          <AreaChart data={data?.dailyStats} margin={{ top: 5, right: 5, bottom: 5, left: -20 }}>
            <defs>
              <linearGradient id="eventsGrad" x1="0" y1="0" x2="0" y2="1">
                <stop offset="5%"  stopColor="#818cf8" stopOpacity={0.3} />
                <stop offset="95%" stopColor="#818cf8" stopOpacity={0} />
              </linearGradient>
              <linearGradient id="minutesGrad" x1="0" y1="0" x2="0" y2="1">
                <stop offset="5%"  stopColor="#34d399" stopOpacity={0.3} />
                <stop offset="95%" stopColor="#34d399" stopOpacity={0} />
              </linearGradient>
            </defs>
            <CartesianGrid strokeDasharray="3 3" stroke="rgba(255,255,255,0.04)" />
            <XAxis dataKey="date" tickFormatter={formatDate} tick={{ fill: '#6b7280', fontSize: 11 }} axisLine={false} tickLine={false} />
            <YAxis tick={{ fill: '#6b7280', fontSize: 11 }} axisLine={false} tickLine={false} />
            <Tooltip content={<CustomTooltip />} />
            <Legend wrapperStyle={{ fontSize: '12px', color: '#9ca3af', paddingTop: '12px' }} />
            <Area type="monotone" dataKey="totalEvents"   name="Events"          stroke="#818cf8" fill="url(#eventsGrad)"  strokeWidth={2} dot={false} />
            <Area type="monotone" dataKey="codingMinutes" name="Coding (min)"     stroke="#34d399" fill="url(#minutesGrad)" strokeWidth={2} dot={false} />
          </AreaChart>
        </ResponsiveContainer>
      </div>

      {/* File saves bar + Language pie */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-4">

        {/* File saves bar chart */}
        <div className="glass-card p-6">
          <h3 className="text-sm font-semibold text-white mb-5">File Saves per Day</h3>
          <ResponsiveContainer width="100%" height={200}>
            <BarChart data={data?.dailyStats} margin={{ top: 5, right: 5, bottom: 5, left: -20 }}>
              <CartesianGrid strokeDasharray="3 3" stroke="rgba(255,255,255,0.04)" />
              <XAxis dataKey="date" tickFormatter={formatDate} tick={{ fill: '#6b7280', fontSize: 11 }} axisLine={false} tickLine={false} />
              <YAxis tick={{ fill: '#6b7280', fontSize: 11 }} axisLine={false} tickLine={false} />
              <Tooltip content={<CustomTooltip />} />
              <Bar dataKey="fileSaves" name="File Saves" fill="#f59e0b" radius={[4, 4, 0, 0]} maxBarSize={32} />
            </BarChart>
          </ResponsiveContainer>
        </div>

        {/* Language pie chart */}
        <div className="glass-card p-6">
          <h3 className="text-sm font-semibold text-white mb-5">Language Breakdown</h3>
          {data?.languageStats?.length > 0 ? (
            <div className="flex items-center gap-4">
              <ResponsiveContainer width="55%" height={200}>
                <PieChart>
                  <Pie data={data.languageStats} dataKey="count" nameKey="language"
                       cx="50%" cy="50%" outerRadius={80} innerRadius={50}
                       paddingAngle={3}>
                    {data.languageStats.map((entry, index) => (
                      <Cell key={entry.language} fill={LANG_COLORS[index % LANG_COLORS.length]} />
                    ))}
                  </Pie>
                  <Tooltip content={<PieTooltip />} />
                </PieChart>
              </ResponsiveContainer>
              <div className="flex-1 space-y-2">
                {data.languageStats.map((lang, i) => (
                  <div key={lang.language} className="flex items-center justify-between text-sm">
                    <div className="flex items-center gap-2">
                      <div className="w-2.5 h-2.5 rounded-full flex-shrink-0"
                           style={{ backgroundColor: LANG_COLORS[i % LANG_COLORS.length] }} />
                      <span className="text-gray-300 font-mono">{lang.language}</span>
                    </div>
                    <span className="text-gray-500">{lang.percentage}%</span>
                  </div>
                ))}
              </div>
            </div>
          ) : (
            <div className="flex items-center justify-center h-48 text-gray-600 text-sm">
              No language data yet.
            </div>
          )}
        </div>
      </div>
    </div>
  )
}
