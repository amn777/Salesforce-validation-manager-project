const SalesforceIcon = () => (
  <svg viewBox="0 0 52 36" fill="none" xmlns="http://www.w3.org/2000/svg" className="w-5 h-5">
    <path
      d="M21.6 3.6C23.4 1.4 26.1 0 29.2 0C33.6 0 37.4 2.7 39.1 6.6C40.5 5.9 42.1 5.5 43.8 5.5C49.4 5.5 54 10.1 54 15.7C54 21.3 49.4 25.9 43.8 25.9C43.2 25.9 42.6 25.8 42 25.7C40.5 28.4 37.6 30.2 34.3 30.2C33 30.2 31.8 29.9 30.7 29.4C29.2 32.2 26.2 34.1 22.8 34.1C19.3 34.1 16.2 32.1 14.7 29.1C14 29.3 13.3 29.4 12.5 29.4C7.8 29.4 4 25.6 4 20.9C4 17.9 5.5 15.2 7.8 13.6C7.3 12.5 7 11.3 7 10C7 5.5 10.7 1.8 15.2 1.8C17.6 1.8 19.8 2.9 21.6 3.6Z"
      fill="#00A1E0"
    />
  </svg>
)

export default function Header({ auth }) {
  return (
    <header className="sticky top-0 z-50 bg-sf-dark/80 backdrop-blur-xl border-b border-white/10">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="flex items-center justify-between h-16">
          {/* Brand */}
          <div className="flex items-center gap-3">
            <div className="flex items-center justify-center w-9 h-9 rounded-lg bg-white/5 border border-white/10">
              <SalesforceIcon />
            </div>
            <div>
              <h1 className="text-white font-semibold text-sm leading-tight">
                Validation Rule Manager
              </h1>
              <p className="text-white/35 text-xs">Salesforce Tooling + Metadata API</p>
            </div>
          </div>

          {/* Right side: org info + logout */}
          <div className="flex items-center gap-4">
            {auth.orgId && (
              <div className="hidden sm:flex items-center gap-2 px-3 py-1.5 rounded-lg bg-white/5 border border-white/10">
                <div className="w-2 h-2 rounded-full bg-sf-success animate-pulse" />
                <span className="text-white/60 text-xs font-mono">{auth.orgId}</span>
              </div>
            )}
            <button
              onClick={auth.logout}
              className="text-white/40 hover:text-white/80 text-sm transition-colors duration-200 flex items-center gap-1.5"
            >
              <span>Logout</span>
              <svg className="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={1.5}>
                <path strokeLinecap="round" strokeLinejoin="round"
                  d="M15.75 9V5.25A2.25 2.25 0 0013.5 3h-6a2.25 2.25 0 00-2.25 2.25v13.5A2.25 2.25 0 007.5 21h6a2.25 2.25 0 002.25-2.25V15M12 9l-3 3m0 0l3 3m-3-3h12.75" />
              </svg>
            </button>
          </div>
        </div>
      </div>
    </header>
  )
}
