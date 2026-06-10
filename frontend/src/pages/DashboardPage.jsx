import { useEffect } from 'react'
import Header from '../components/Header'
import StatsCards from '../components/StatsCards'
import RulesToolbar from '../components/RulesToolbar'
import ValidationRulesTable from '../components/ValidationRulesTable'
import { useValidationRules } from '../hooks/useValidationRules'

export default function DashboardPage({ auth }) {
  const {
    rules,
    loading,
    deploying,
    selectedIds,
    fetchRules,
    enableRule,
    disableRule,
    enableAll,
    disableAll,
    toggleSelected,
    deployRules,
    toggleSelect,
    selectAll,
    clearSelection,
  } = useValidationRules()

  // Fetch rules on mount
  useEffect(() => {
    fetchRules()
  }, [fetchRules])

  const handleSelectAll = () => {
    const allSelected = rules.every((r) => selectedIds.has(r.id))
    allSelected ? clearSelection() : selectAll()
  }

  return (
    <div className="min-h-screen gradient-bg">
      <Header auth={auth} />

      <main className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        {/* Page heading */}
        <div className="mb-8 animate-slide-up">
          <div className="flex items-start justify-between">
            <div>
              <h2 className="text-2xl font-bold text-white mb-1">
                Validation Rules
              </h2>
              <p className="text-white/40 text-sm">
                Account Object | {auth.instanceUrl
                  ? <a
                      href={auth.instanceUrl}
                      target="_blank"
                      rel="noopener noreferrer"
                      className="text-sf-cloud/70 hover:text-sf-cloud transition-colors"
                    >
                      {auth.instanceUrl}
                    </a>
                  : 'Salesforce Org'}
              </p>
            </div>

            {/* API badge */}
            <div className="hidden sm:flex items-center gap-2 px-3 py-1.5 rounded-lg bg-white/5 border border-white/10 text-xs text-white/40">
              <span className="w-1.5 h-1.5 rounded-full bg-sf-accent" />
              Tooling API v59.0
            </div>
          </div>
        </div>

        {/* Stats */}
        {rules.length > 0 && (
          <StatsCards rules={rules} />
        )}

        {/* Toolbar */}
        <RulesToolbar
          rulesCount={rules.length}
          selectedCount={selectedIds.size}
          loading={loading}
          deploying={deploying}
          onRefresh={fetchRules}
          onEnableAll={enableAll}
          onDisableAll={disableAll}
          onEnableSelected={() => toggleSelected(true)}
          onDisableSelected={() => toggleSelected(false)}
          onSelectAll={selectAll}
          onClearSelection={clearSelection}
          onDeploy={deployRules}
        />

        {/* Rules Table */}
        <ValidationRulesTable
          rules={rules}
          loading={loading}
          selectedIds={selectedIds}
          onToggleSelect={toggleSelect}
          onSelectAll={handleSelectAll}
          onEnable={enableRule}
          onDisable={disableRule}
          onRefresh={fetchRules}
        />

        {/* Footer note */}
        <div className="mt-6 text-center">
          <p className="text-white/20 text-xs">
            Changes made via Tooling API are immediate | Use Deploy to sync via Metadata API
          </p>
        </div>
      </main>
    </div>
  )
}
