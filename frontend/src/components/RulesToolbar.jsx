import Spinner from './Spinner'

export default function RulesToolbar({
  rulesCount,
  selectedCount,
  loading,
  deploying,
  onRefresh,
  onEnableAll,
  onDisableAll,
  onEnableSelected,
  onDisableSelected,
  onSelectAll,
  onClearSelection,
  onDeploy,
}) {
  const hasSelection = selectedCount > 0

  return (
    <div className="flex flex-wrap items-center gap-3 mb-5">
      {/* Left: counts */}
      <div className="flex items-center gap-3 flex-1 min-w-0">
        <span className="text-white/40 text-sm">
          {rulesCount} rule{rulesCount !== 1 ? 's' : ''}
          {hasSelection && (
            <span className="text-sf-cloud ml-2">· {selectedCount} selected</span>
          )}
        </span>
        {hasSelection && (
          <div className="flex items-center gap-2">
            <button
              onClick={onEnableSelected}
              disabled={loading}
              className="btn-success text-xs px-3 py-1.5"
            >
              Enable Selected
            </button>
            <button
              onClick={onDisableSelected}
              disabled={loading}
              className="btn-danger text-xs px-3 py-1.5"
            >
              Disable Selected
            </button>
            <button
              onClick={onClearSelection}
              className="text-white/40 hover:text-white/70 text-xs transition-colors"
            >
              Clear
            </button>
          </div>
        )}
        {!hasSelection && rulesCount > 0 && (
          <button
            onClick={onSelectAll}
            className="text-sf-cloud/70 hover:text-sf-cloud text-xs transition-colors"
          >
            Select all
          </button>
        )}
      </div>

      {/* Right: action buttons */}
      <div className="flex items-center gap-2 flex-wrap">
        {/* Refresh */}
        <button
          onClick={onRefresh}
          disabled={loading}
          className="btn-secondary flex items-center gap-2 text-sm"
        >
          {loading ? (
            <Spinner size="sm" />
          ) : (
            <svg className="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2}>
              <path strokeLinecap="round" strokeLinejoin="round"
                d="M16.023 9.348h4.992v-.001M2.985 19.644v-4.992m0 0h4.992m-4.993 0l3.181 3.183a8.25 8.25 0 0013.803-3.7M4.031 9.865a8.25 8.25 0 0113.803-3.7l3.181 3.182m0-4.991v4.99" />
            </svg>
          )}
          <span>Refresh</span>
        </button>

        {/* Enable All */}
        <button
          onClick={onEnableAll}
          disabled={loading}
          className="btn-success flex items-center gap-2 text-sm"
        >
          <svg className="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2}>
            <path strokeLinecap="round" strokeLinejoin="round" d="M9 12.75L11.25 15 15 9.75M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
          </svg>
          Enable All
        </button>

        {/* Disable All */}
        <button
          onClick={onDisableAll}
          disabled={loading}
          className="btn-danger flex items-center gap-2 text-sm"
        >
          <svg className="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2}>
            <path strokeLinecap="round" strokeLinejoin="round" d="M18.364 18.364A9 9 0 005.636 5.636m12.728 12.728A9 9 0 015.636 5.636m12.728 12.728L5.636 5.636" />
          </svg>
          Disable All
        </button>

        {/* Deploy */}
        <button
          onClick={onDeploy}
          disabled={deploying || loading}
          className="btn-primary flex items-center gap-2 text-sm shadow-lg shadow-sf-cloud/20"
        >
          {deploying ? (
            <Spinner size="sm" />
          ) : (
            <svg className="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2}>
              <path strokeLinecap="round" strokeLinejoin="round" d="M3 16.5v2.25A2.25 2.25 0 005.25 21h13.5A2.25 2.25 0 0021 18.75V16.5m-13.5-9L12 3m0 0l4.5 4.5M12 3v13.5" />
            </svg>
          )}
          <span>{deploying ? 'Deploying...' : 'Deploy Changes'}</span>
        </button>
      </div>
    </div>
  )
}
