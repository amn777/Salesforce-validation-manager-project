import { useEffect } from 'react'
import toast from 'react-hot-toast'

const SalesforceIcon = () => (
  <svg viewBox="0 0 52 36" fill="none" xmlns="http://www.w3.org/2000/svg" className="w-8 h-8">
    <path
      d="M21.6 3.6C23.4 1.4 26.1 0 29.2 0C33.6 0 37.4 2.7 39.1 6.6C40.5 5.9 42.1 5.5 43.8 5.5C49.4 5.5 54 10.1 54 15.7C54 21.3 49.4 25.9 43.8 25.9C43.2 25.9 42.6 25.8 42 25.7C40.5 28.4 37.6 30.2 34.3 30.2C33 30.2 31.8 29.9 30.7 29.4C29.2 32.2 26.2 34.1 22.8 34.1C19.3 34.1 16.2 32.1 14.7 29.1C14 29.3 13.3 29.4 12.5 29.4C7.8 29.4 4 25.6 4 20.9C4 17.9 5.5 15.2 7.8 13.6C7.3 12.5 7 11.3 7 10C7 5.5 10.7 1.8 15.2 1.8C17.6 1.8 19.8 2.9 21.6 3.6Z"
      fill="#00A1E0"
    />
  </svg>
)

const GridBackground = () => (
  <div className="absolute inset-0 overflow-hidden pointer-events-none">
    <div
      className="absolute inset-0 opacity-[0.03]"
      style={{
        backgroundImage: `radial-gradient(circle, #00A1E0 1px, transparent 1px)`,
        backgroundSize: '40px 40px',
      }}
    />
    <div className="absolute top-[-20%] left-[-10%] w-[600px] h-[600px] rounded-full opacity-10"
      style={{ background: 'radial-gradient(circle, #00A1E0 0%, transparent 70%)' }} />
    <div className="absolute bottom-[-10%] right-[-10%] w-[400px] h-[400px] rounded-full opacity-8"
      style={{ background: 'radial-gradient(circle, #032D60 0%, transparent 70%)' }} />
  </div>
)

export default function LoginPage({ auth }) {
  useEffect(() => {
    if (auth.error) {
      toast.error(auth.error)
    }
  }, [auth.error])

  return (
    <div className="min-h-screen gradient-bg relative flex items-center justify-center px-4">
      <GridBackground />

      <div className="relative z-10 w-full max-w-md animate-slide-up">
        <div className="text-center mb-10">
          <div className="inline-flex items-center justify-center w-16 h-16 rounded-2xl bg-white/5 border border-white/10 mb-6 animate-pulse-glow">
            <SalesforceIcon />
          </div>
          <h1 className="text-3xl font-bold text-white tracking-tight mb-2"
            style={{ fontFamily: 'DM Sans, sans-serif', fontWeight: 700 }}>
            Validation Rule Manager
          </h1>
          <p className="text-white/40 text-sm">
            Salesforce Connected App | Tooling & Metadata API
          </p>
        </div>

        <div className="card p-8 shadow-2xl shadow-black/40">
          <div className="mb-8">
            <h2 className="text-xl font-semibold text-white mb-2">Connect to Salesforce</h2>
            <p className="text-white/50 text-sm leading-relaxed">
              Sign in with your Salesforce credentials using OAuth 2.0. You will be redirected to
              Salesforce to authorize this application.
            </p>
          </div>

          <div className="space-y-3 mb-8">
            {[
              { icon: 'API', text: 'Fetch Account validation rules via Tooling API' },
              { icon: 'ON', text: 'Enable / disable rules with one click' },
              { icon: 'DEP', text: 'Deploy changes via Metadata API' },
            ].map((item) => (
              <div key={item.text} className="flex items-center gap-3 text-sm text-white/60">
                <span className="text-[10px] font-semibold tracking-wide text-sf-cloud w-8">{item.icon}</span>
                <span>{item.text}</span>
              </div>
            ))}
          </div>

          <button
            onClick={auth.login}
            className="w-full btn-primary flex items-center justify-center gap-3 py-3.5 text-base shadow-lg shadow-sf-cloud/20"
          >
            <SalesforceIcon />
            <span>Login with Salesforce</span>
          </button>

          <p className="text-center text-white/25 text-xs mt-5">
            OAuth 2.0 Authorization Code Flow | Tokens stored server-side only
          </p>
        </div>

        <p className="text-center text-white/20 text-xs mt-6">
          Connected App required | See README for setup instructions
        </p>
      </div>
    </div>
  )
}