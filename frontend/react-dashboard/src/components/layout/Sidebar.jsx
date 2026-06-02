import { NavLink } from 'react-router-dom'
import {
  LayoutDashboard,
  BarChart3,
  Sparkles,
  User,
  Settings,
  Zap,
} from 'lucide-react'

const navItems = [
  { to: '/dashboard', icon: LayoutDashboard, label: 'Dashboard' },
  { to: '/analytics',  icon: BarChart3,       label: 'Analytics'  },
  { to: '/questions',  icon: Sparkles,         label: 'Questions'  },
  { to: '/profile',    icon: User,             label: 'Profile'    },
  { to: '/settings',   icon: Settings,         label: 'Settings'   },
]

export default function Sidebar() {
  return (
    <aside className="w-64 flex-shrink-0 flex flex-col border-r border-white/5 bg-dark-800/50">
      {/* Logo */}
      <div className="flex items-center gap-3 px-6 py-6 border-b border-white/5">
        <div className="w-9 h-9 rounded-xl flex items-center justify-center"
             style={{ background: 'linear-gradient(135deg, #6271f5, #a855f7)' }}>
          <Zap size={18} className="text-white" />
        </div>
        <div>
          <h1 className="font-bold text-white text-sm leading-tight">CodePulse</h1>
          <p className="text-xs text-gray-500 font-medium">AI</p>
        </div>
      </div>

      {/* Navigation */}
      <nav className="flex-1 px-3 py-4 space-y-1">
        {navItems.map(({ to, icon: Icon, label }) => (
          <NavLink
            key={to}
            to={to}
            className={({ isActive }) =>
              `nav-item ${isActive ? 'active' : ''}`
            }
          >
            <Icon size={18} />
            <span>{label}</span>
          </NavLink>
        ))}
      </nav>

      {/* Footer */}
      <div className="px-6 py-4 border-t border-white/5">
        <p className="text-xs text-gray-600">CodePulse AI v1.0.0</p>
      </div>
    </aside>
  )
}
