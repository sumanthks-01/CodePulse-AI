import { useLocation } from 'react-router-dom'
import { useAuth } from '../../context/AuthContext'
import { LogOut, Bell } from 'lucide-react'

const pageTitles = {
  '/dashboard': { title: 'Dashboard',  subtitle: 'Your coding activity at a glance' },
  '/analytics':  { title: 'Analytics',  subtitle: 'Deep dive into your coding patterns' },
  '/practice':   { title: 'Practice',   subtitle: 'AI-generated coding challenges' },
  '/profile':    { title: 'Profile',    subtitle: 'Your account details' },
  '/settings':   { title: 'Settings',   subtitle: 'Configure your AI provider and preferences' },
}

export default function Topbar() {
  const { pathname } = useLocation()
  const { user, logout } = useAuth()
  const page = pageTitles[pathname] ?? { title: 'CodePulse', subtitle: '' }

  return (
    <header className="flex items-center justify-between px-6 py-4 border-b border-white/5 bg-dark-800/30 backdrop-blur-sm">
      {/* Page title */}
      <div>
        <h2 className="text-lg font-bold text-white">{page.title}</h2>
        <p className="text-xs text-gray-500 mt-0.5">{page.subtitle}</p>
      </div>

      {/* Right actions */}
      <div className="flex items-center gap-3">
        <button
          id="topbar-notifications-btn"
          className="btn-ghost p-2 rounded-xl"
          aria-label="Notifications"
        >
          <Bell size={18} />
        </button>

        {/* User avatar */}
        <div className="flex items-center gap-3">
          <div className="w-8 h-8 rounded-full flex items-center justify-center text-white text-sm font-bold"
               style={{ background: 'linear-gradient(135deg, #6271f5, #a855f7)' }}>
            {user?.username?.charAt(0)?.toUpperCase() ?? 'U'}
          </div>
          <div className="hidden md:block">
            <p className="text-sm font-medium text-white leading-tight">{user?.username}</p>
            <p className="text-xs text-gray-500">{user?.email}</p>
          </div>
        </div>

        <button
          id="topbar-logout-btn"
          onClick={logout}
          className="btn-ghost p-2 rounded-xl text-gray-400 hover:text-red-400"
          aria-label="Logout"
          title="Logout"
        >
          <LogOut size={18} />
        </button>
      </div>
    </header>
  )
}
