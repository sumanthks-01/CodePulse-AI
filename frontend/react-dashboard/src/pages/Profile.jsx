import { useAuth } from '../context/AuthContext'

export default function Profile() {
  const { user } = useAuth()
  return (
    <div className="space-y-6 animate-fade-in max-w-xl">
      <div className="glass-card p-8">
        <h2 className="text-xl font-bold text-white mb-6">Your Profile</h2>
        <div className="space-y-4">
          {[
            { label: 'Username', value: user?.username },
            { label: 'Email',    value: user?.email },
            { label: 'Name',     value: user?.fullName ?? '—' },
          ].map(({ label, value }) => (
            <div key={label} className="flex items-center justify-between py-3 border-b border-white/5">
              <span className="text-sm text-gray-500">{label}</span>
              <span className="text-sm font-medium text-white">{value}</span>
            </div>
          ))}
        </div>
      </div>
    </div>
  )
}
