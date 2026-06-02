import { useState, useEffect } from 'react'
import { settingsService } from '../services/settingsService'
import { Eye, EyeOff, Save, Loader2, CheckCircle2, Info } from 'lucide-react'
import toast from 'react-hot-toast'

const AI_PROVIDERS = [
  {
    id: 'gemini',
    name: 'Google Gemini',
    defaultModel: 'gemini-2.0-flash',
    models: ['gemini-2.0-flash', 'gemini-1.5-pro', 'gemini-1.5-flash'],
    baseUrlRequired: false,
    docsUrl: 'https://aistudio.google.com/app/apikey',
  },
  {
    id: 'openai',
    name: 'OpenAI',
    defaultModel: 'gpt-4o',
    models: ['gpt-4o', 'gpt-4o-mini', 'gpt-4-turbo', 'gpt-3.5-turbo'],
    baseUrlRequired: false,
    docsUrl: 'https://platform.openai.com/api-keys',
  },
  {
    id: 'anthropic',
    name: 'Anthropic Claude',
    defaultModel: 'claude-3-5-sonnet-20241022',
    models: ['claude-3-5-sonnet-20241022', 'claude-3-5-haiku-20241022', 'claude-3-opus-20240229'],
    baseUrlRequired: false,
    docsUrl: 'https://console.anthropic.com/',
  },
  {
    id: 'openai_compatible',
    name: 'OpenAI Compatible (Groq, Together, etc.)',
    defaultModel: 'llama-3.3-70b-versatile',
    models: [],
    baseUrlRequired: true,
    docsUrl: 'https://console.groq.com/keys',
  },
]

export default function Settings() {
  const [settings, setSettings]         = useState(null)
  const [loading, setLoading]           = useState(true)
  const [saving, setSaving]             = useState(false)
  const [showApiKey, setShowApiKey]     = useState(false)

  const [form, setForm] = useState({
    aiProvider: 'gemini',
    aiApiKey: '',
    aiBaseUrl: '',
    aiModel: 'gemini-2.0-flash',
    minDailyMinutes: 30,
    minDailyEvents: 10,
    theme: 'dark',
  })

  useEffect(() => {
    const load = async () => {
      try {
        const data = await settingsService.getSettings()
        setSettings(data)
        setForm(prev => ({
          ...prev,
          aiProvider:      data.aiProvider      || 'gemini',
          aiBaseUrl:       data.aiBaseUrl        || '',
          aiModel:         data.aiModel          || 'gemini-2.0-flash',
          minDailyMinutes: data.minDailyMinutes  || 30,
          minDailyEvents:  data.minDailyEvents   || 10,
          theme:           data.theme            || 'dark',
          aiApiKey: '', // never pre-fill the key
        }))
      } catch {
        toast.error('Failed to load settings.')
      } finally {
        setLoading(false)
      }
    }
    load()
  }, [])

  const selectedProvider = AI_PROVIDERS.find(p => p.id === form.aiProvider)

  const handleProviderChange = (providerId) => {
    const provider = AI_PROVIDERS.find(p => p.id === providerId)
    setForm(prev => ({
      ...prev,
      aiProvider: providerId,
      aiModel: provider?.models[0] || prev.aiModel,
      aiBaseUrl: '',
    }))
  }

  const handleSubmit = async (e) => {
    e.preventDefault()
    setSaving(true)
    try {
      const payload = {
        aiProvider:      form.aiProvider,
        aiModel:         form.aiModel,
        aiBaseUrl:       form.aiBaseUrl || null,
        minDailyMinutes: Number(form.minDailyMinutes),
        minDailyEvents:  Number(form.minDailyEvents),
        theme:           form.theme,
      }
      // Only include apiKey if user entered something new
      if (form.aiApiKey.trim()) {
        payload.aiApiKey = form.aiApiKey.trim()
      }

      const updated = await settingsService.updateSettings(payload)
      setSettings(updated)
      setForm(prev => ({ ...prev, aiApiKey: '' }))
      toast.success('Settings saved successfully!')
    } catch (err) {
      toast.error(err?.response?.data?.message ?? 'Failed to save settings.')
    } finally {
      setSaving(false)
    }
  }

  if (loading) {
    return (
      <div className="flex items-center justify-center h-64">
        <Loader2 size={32} className="animate-spin text-primary-400" />
      </div>
    )
  }

  return (
    <div className="max-w-2xl space-y-6 animate-fade-in">
      <form id="settings-form" onSubmit={handleSubmit} className="space-y-6">

        {/* AI Provider Card */}
        <div className="glass-card p-6">
          <h3 className="text-base font-semibold text-white mb-1">AI Provider</h3>
          <p className="text-xs text-gray-500 mb-5">
            Choose any AI provider. Your API key is stored securely and never shared.
          </p>

          {/* Provider grid */}
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-3 mb-5">
            {AI_PROVIDERS.map(provider => (
              <button
                key={provider.id}
                type="button"
                onClick={() => handleProviderChange(provider.id)}
                className={`text-left p-3.5 rounded-xl border transition-all duration-200 ${
                  form.aiProvider === provider.id
                    ? 'border-primary-500 bg-primary-500/10'
                    : 'border-white/10 bg-white/[0.02] hover:border-white/20'
                }`}
              >
                <p className={`text-sm font-medium ${
                  form.aiProvider === provider.id ? 'text-primary-300' : 'text-gray-300'
                }`}>
                  {provider.name}
                </p>
                {provider.baseUrlRequired && (
                  <p className="text-xs text-gray-600 mt-0.5">Custom base URL required</p>
                )}
              </button>
            ))}
          </div>

          {/* API Key */}
          <div className="space-y-1.5 mb-4">
            <div className="flex items-center justify-between">
              <label htmlFor="settings-api-key" className="text-sm font-medium text-gray-300">
                API Key
              </label>
              {settings?.aiApiKeySet && (
                <span className="flex items-center gap-1 text-xs text-green-400">
                  <CheckCircle2 size={12} /> Key is configured
                </span>
              )}
            </div>
            <div className="relative">
              <input
                id="settings-api-key"
                type={showApiKey ? 'text' : 'password'}
                placeholder={settings?.aiApiKeySet ? '••••••••••• (leave blank to keep current)' : 'Enter your API key'}
                value={form.aiApiKey}
                onChange={e => setForm(prev => ({ ...prev, aiApiKey: e.target.value }))}
                className="input-field pr-10 font-mono text-sm"
              />
              <button
                type="button"
                onClick={() => setShowApiKey(p => !p)}
                className="absolute right-3 top-1/2 -translate-y-1/2 text-gray-500 hover:text-gray-300"
                aria-label="Toggle visibility"
              >
                {showApiKey ? <EyeOff size={16} /> : <Eye size={16} />}
              </button>
            </div>
            {selectedProvider?.docsUrl && (
              <a
                href={selectedProvider.docsUrl}
                target="_blank"
                rel="noreferrer"
                className="flex items-center gap-1 text-xs text-primary-400 hover:text-primary-300 transition-colors mt-1"
              >
                <Info size={11} /> Get your API key from {selectedProvider.name}
              </a>
            )}
          </div>

          {/* Model */}
          <div className="space-y-1.5 mb-4">
            <label htmlFor="settings-model" className="text-sm font-medium text-gray-300">Model</label>
            {selectedProvider?.models.length > 0 ? (
              <select
                id="settings-model"
                value={form.aiModel}
                onChange={e => setForm(prev => ({ ...prev, aiModel: e.target.value }))}
                className="input-field"
                style={{ background: 'rgba(255,255,255,0.04)' }}
              >
                {selectedProvider.models.map(m => (
                  <option key={m} value={m} style={{ background: '#1e1f33' }}>{m}</option>
                ))}
              </select>
            ) : (
              <input
                id="settings-model"
                type="text"
                placeholder="e.g. llama-3.3-70b-versatile"
                value={form.aiModel}
                onChange={e => setForm(prev => ({ ...prev, aiModel: e.target.value }))}
                className="input-field font-mono text-sm"
              />
            )}
          </div>

          {/* Custom Base URL (openai_compatible only) */}
          {selectedProvider?.baseUrlRequired && (
            <div className="space-y-1.5">
              <label htmlFor="settings-base-url" className="text-sm font-medium text-gray-300">
                Base URL <span className="text-red-400">*</span>
              </label>
              <input
                id="settings-base-url"
                type="url"
                placeholder="e.g. https://api.groq.com/openai/v1"
                value={form.aiBaseUrl}
                onChange={e => setForm(prev => ({ ...prev, aiBaseUrl: e.target.value }))}
                className="input-field font-mono text-sm"
              />
            </div>
          )}
        </div>

        {/* Streak Thresholds */}
        <div className="glass-card p-6">
          <h3 className="text-base font-semibold text-white mb-1">Streak Settings</h3>
          <p className="text-xs text-gray-500 mb-5">A day counts toward your streak if you meet either threshold.</p>
          <div className="grid grid-cols-2 gap-4">
            <div className="space-y-1.5">
              <label htmlFor="settings-min-minutes" className="text-sm font-medium text-gray-300">
                Min. Daily Minutes
              </label>
              <input
                id="settings-min-minutes"
                type="number"
                min="1"
                max="480"
                value={form.minDailyMinutes}
                onChange={e => setForm(prev => ({ ...prev, minDailyMinutes: e.target.value }))}
                className="input-field"
              />
            </div>
            <div className="space-y-1.5">
              <label htmlFor="settings-min-events" className="text-sm font-medium text-gray-300">
                Min. Daily Events
              </label>
              <input
                id="settings-min-events"
                type="number"
                min="1"
                max="500"
                value={form.minDailyEvents}
                onChange={e => setForm(prev => ({ ...prev, minDailyEvents: e.target.value }))}
                className="input-field"
              />
            </div>
          </div>
        </div>

        {/* Save button */}
        <button
          id="settings-save-btn"
          type="submit"
          disabled={saving}
          className="btn-primary w-full"
        >
          {saving ? (
            <Loader2 size={16} className="animate-spin" />
          ) : (
            <Save size={16} />
          )}
          {saving ? 'Saving...' : 'Save Settings'}
        </button>
      </form>
    </div>
  )
}
