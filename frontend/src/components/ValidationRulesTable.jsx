import StatusBadge from './StatusBadge'
import Spinner from './Spinner'

function EmptyState({ onRefresh }) {
  return (
    <div className="text-center py-20">
      <div className="w-16 h-16 rounded-2xl bg-white/5 border border-white/10 flex items-center justify-center mx-auto mb-4">
        <svg className="w-8 h-8 text-white/20" fill="none" viewBox="0 0 24 24" stroke="currentColor">
          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5}
            d="M9 12h3.75M9 15h3.75M9 18h3.75m3 .75H18a2.25 2.25 0 002.25-2.25V6.108c0-1.135-.845-2.098-1.976-2.192a48.424 48.424 0 00-1.123-.08m-5.801 0c-.065.21-.1.433-.1.664 0 .414.336.75.75.75h4.5a.75.75 0 00.75-.75 2.25 2.25 0 00-.1-.664m-5.8 0A2.251 2.251 0 0113.5 2.25H15c1.012 0 1.867.668 2.15 1.586m-5.8 0c-.376.023-.75.05-1.124.08C9.095 4.01 8.25 4.973 8.25 6.108V8.25m0 0H4.875c-.621 0-1.125.504-1.125 1.125v11.25c0 .621.504 1.125 1.125 1.125h9.75c.621 0 1.125-.504 1.125-1.125V9.375c0-.621-.504-1.125-1.125-1.125H8.25zM6.75 12h.008v.008H6.75V12zm0 3h.008v.008H6.75V15zm0 3h.008v.008H6.75V18z" />
        </svg>
      </div>
      <p className="text-white/40 text-sm mb-4">No validation rules found for the Account object</p>
      <button onClick={onRefresh} className="btn-secondary text-sm">
        Refresh
      </button>
    </div>
  )
}

function TableRow({ rule, selected, onToggleSelect, onEnable, onDisable, loading }) {
  const isLoading = loading

  return (
    <tr className="table-row group">
      {/* Checkbox */}
      <td className="px-4 py-4 w-12">
        <input
          type="checkbox"
          checked={selected}
          onChange={() => onToggleSelect(rule.id)}
          className="w-4 h-4 rounded border-white/20 bg-white/5 text-sf-cloud 
                     focus:ring-sf-cloud focus:ring-offset-sf-dark cursor-pointer"
        />
      </td>

      {/* Rule Name */}
      <td className="px-4 py-4">
        <div>
          <p className="text-white font-medium text-sm">{rule.validationName}</p>
          {rule.description && (
            <p className="text-white/35 text-xs mt-0.5 truncate max-w-xs">{rule.description}</p>
          )}
        </div>
      </td>

      {/* API Name */}
      <td className="px-4 py-4">
        <code className="text-sf-cloud/80 text-xs font-mono bg-sf-cloud/8 px-2 py-1 rounded">
          {rule.apiName}
        </code>
      </td>

      {/* Object */}
      <td className="px-4 py-4">
        <span className="text-white/60 text-sm">{rule.objectName || 'Account'}</span>
      </td>

      {/* Status */}
      <td className="px-4 py-4">
        <StatusBadge active={rule.active} />
      </td>

      {/* Action */}
      <td className="px-4 py-4 text-right">
        {rule.active ? (
          <button
            onClick={() => onDisable(rule.id)}
            disabled={isLoading}
            className="btn-danger text-xs px-3 py-1.5 inline-flex items-center gap-1.5"
          >
            {isLoading ? <Spinner size="sm" /> : (
              <svg className="w-3.5 h-3.5" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2}>
                <path strokeLinecap="round" strokeLinejoin="round"
                  d="M18.364 18.364A9 9 0 005.636 5.636m12.728 12.728A9 9 0 015.636 5.636m12.728 12.728L5.636 5.636" />
              </svg>
            )}
            Disable
          </button>
        ) : (
          <button
            onClick={() => onEnable(rule.id)}
            disabled={isLoading}
            className="btn-success text-xs px-3 py-1.5 inline-flex items-center gap-1.5"
          >
            {isLoading ? <Spinner size="sm" /> : (
              <svg className="w-3.5 h-3.5" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2}>
                <path strokeLinecap="round" strokeLinejoin="round"
                  d="M9 12.75L11.25 15 15 9.75M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
              </svg>
            )}
            Enable
          </button>
        )}
      </td>
    </tr>
  )
}

export default function ValidationRulesTable({
  rules,
  loading,
  selectedIds,
  onToggleSelect,
  onSelectAll,
  onEnable,
  onDisable,
  onRefresh,
}) {
  if (loading && rules.length === 0) {
    return (
      <div className="card overflow-hidden">
        <div className="flex items-center justify-center py-24">
          <div className="flex flex-col items-center gap-4">
            <Spinner size="lg" />
            <p className="text-white/40 text-sm">Fetching validation rules from Salesforce...</p>
          </div>
        </div>
      </div>
    )
  }

  if (!loading && rules.length === 0) {
    return (
      <div className="card overflow-hidden">
        <EmptyState onRefresh={onRefresh} />
      </div>
    )
  }

  const allSelected = rules.length > 0 && rules.every((r) => selectedIds.has(r.id))
  const someSelected = rules.some((r) => selectedIds.has(r.id))

  return (
    <div className="card overflow-hidden animate-fade-in">
      <div className="overflow-x-auto">
        <table className="w-full">
          <thead>
            <tr className="border-b border-white/10 bg-white/2">
              <th className="px-4 py-3.5 w-12 text-left">
                <input
                  type="checkbox"
                  checked={allSelected}
                  ref={(el) => {
                    if (el) el.indeterminate = someSelected && !allSelected
                  }}
                  onChange={onSelectAll}
                  className="w-4 h-4 rounded border-white/20 bg-white/5 text-sf-cloud 
                             focus:ring-sf-cloud focus:ring-offset-sf-dark cursor-pointer"
                />
              </th>
              <th className="px-4 py-3.5 text-left text-xs font-semibold text-white/40 uppercase tracking-wider">
                Rule Name
              </th>
              <th className="px-4 py-3.5 text-left text-xs font-semibold text-white/40 uppercase tracking-wider">
                API Name
              </th>
              <th className="px-4 py-3.5 text-left text-xs font-semibold text-white/40 uppercase tracking-wider">
                Object
              </th>
              <th className="px-4 py-3.5 text-left text-xs font-semibold text-white/40 uppercase tracking-wider">
                Status
              </th>
              <th className="px-4 py-3.5 text-right text-xs font-semibold text-white/40 uppercase tracking-wider">
                Action
              </th>
            </tr>
          </thead>
          <tbody>
            {rules.map((rule) => (
              <TableRow
                key={rule.id}
                rule={rule}
                selected={selectedIds.has(rule.id)}
                onToggleSelect={onToggleSelect}
                onEnable={onEnable}
                onDisable={onDisable}
                loading={loading}
              />
            ))}
          </tbody>
        </table>
      </div>

      {/* Footer stats */}
      <div className="px-4 py-3 border-t border-white/10 flex items-center justify-between">
        <span className="text-white/30 text-xs">
          {rules.filter((r) => r.active).length} active · {rules.filter((r) => !r.active).length} inactive
        </span>
        <span className="text-white/20 text-xs font-mono">
          Account Object · Salesforce Tooling API
        </span>
      </div>
    </div>
  )
}
