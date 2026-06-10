import { useState, useCallback } from 'react'
import { rulesService } from '../services/api'
import toast from 'react-hot-toast'

export function useValidationRules() {
  const [rules, setRules] = useState([])
  const [loading, setLoading] = useState(false)
  const [deploying, setDeploying] = useState(false)
  const [selectedIds, setSelectedIds] = useState(new Set())

  const fetchRules = useCallback(async () => {
    setLoading(true)
    try {
      const data = await rulesService.getAll()
      setRules(data || [])
      setSelectedIds(new Set())
    } catch (err) {
      toast.error('Failed to fetch rules: ' + err.message)
    } finally {
      setLoading(false)
    }
  }, [])

  const enableRule = useCallback(async (ruleId) => {
    const toastId = toast.loading('Enabling rule...')
    try {
      await rulesService.enable(ruleId)
      setRules((prev) =>
        prev.map((r) => (r.id === ruleId ? { ...r, active: true } : r))
      )
      toast.success('Rule enabled', { id: toastId })
    } catch (err) {
      toast.error('Failed to enable: ' + err.message, { id: toastId })
    }
  }, [])

  const disableRule = useCallback(async (ruleId) => {
    const toastId = toast.loading('Disabling rule...')
    try {
      await rulesService.disable(ruleId)
      setRules((prev) =>
        prev.map((r) => (r.id === ruleId ? { ...r, active: false } : r))
      )
      toast.success('Rule disabled', { id: toastId })
    } catch (err) {
      toast.error('Failed to disable: ' + err.message, { id: toastId })
    }
  }, [])

  const enableAll = useCallback(async () => {
    const toastId = toast.loading('Enabling all rules...')
    try {
      const updated = await rulesService.enableAll()
      setRules(updated || [])
      toast.success('All rules enabled', { id: toastId })
    } catch (err) {
      toast.error('Failed to enable all: ' + err.message, { id: toastId })
    }
  }, [])

  const disableAll = useCallback(async () => {
    const toastId = toast.loading('Disabling all rules...')
    try {
      const updated = await rulesService.disableAll()
      setRules(updated || [])
      toast.success('All rules disabled', { id: toastId })
    } catch (err) {
      toast.error('Failed to disable all: ' + err.message, { id: toastId })
    }
  }, [])

  const toggleSelected = useCallback(async (active) => {
    if (selectedIds.size === 0) {
      toast.error('No rules selected')
      return
    }
    const toastId = toast.loading(`${active ? 'Enabling' : 'Disabling'} ${selectedIds.size} rule(s)...`)
    try {
      const updated = await rulesService.toggleBatch([...selectedIds], active)
      setRules(updated || [])
      setSelectedIds(new Set())
      toast.success(`${selectedIds.size} rule(s) ${active ? 'enabled' : 'disabled'}`, { id: toastId })
    } catch (err) {
      toast.error('Toggle failed: ' + err.message, { id: toastId })
    }
  }, [selectedIds])

  const deployRules = useCallback(async () => {
    setDeploying(true)
    const toastId = toast.loading('Deploying to Salesforce...')
    try {
      const result = await rulesService.deploy()
      if (result.success) {
        toast.success(result.message || 'Deployed successfully!', { id: toastId, duration: 5000 })
      } else {
        toast.error(result.message || 'Deployment failed', { id: toastId, duration: 5000 })
      }
      return result
    } catch (err) {
      toast.error('Deploy failed: ' + err.message, { id: toastId })
    } finally {
      setDeploying(false)
    }
  }, [])

  const toggleSelect = useCallback((id) => {
    setSelectedIds((prev) => {
      const next = new Set(prev)
      if (next.has(id)) next.delete(id)
      else next.add(id)
      return next
    })
  }, [])

  const selectAll = useCallback(() => {
    setSelectedIds(new Set(rules.map((r) => r.id)))
  }, [rules])

  const clearSelection = useCallback(() => {
    setSelectedIds(new Set())
  }, [])

  return {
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
  }
}
