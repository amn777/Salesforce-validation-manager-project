import { useState, useEffect, useCallback } from 'react'
import { authService } from '../services/api'

export function useAuth() {
  const [auth, setAuth] = useState({
    authenticated: false,
    instanceUrl: null,
    userId: null,
    orgId: null,
    loading: true,
    error: null,
  })

  const checkStatus = useCallback(async () => {
    try {
      const status = await authService.getStatus()
      setAuth((prev) => ({
        ...prev,
        ...status,
        loading: false,
        error: null,
      }))
    } catch (err) {
      setAuth((prev) => ({
        ...prev,
        authenticated: false,
        loading: false,
        error: err.message,
      }))
    }
  }, [])

  useEffect(() => {
    checkStatus()
  }, [checkStatus])

  // Check for auth result params in URL after OAuth callback
  useEffect(() => {
    const params = new URLSearchParams(window.location.search)
    if (params.get('auth_success') === 'true') {
      // Clean URL and re-check status
      window.history.replaceState({}, '', '/')
      checkStatus()
    } else if (params.get('auth_error')) {
      const errorCode = params.get('auth_error')
      window.history.replaceState({}, '', '/')
      setAuth((prev) => ({
        ...prev,
        loading: false,
        error: `Login failed: ${errorCode}`,
      }))
    }
  }, [checkStatus])

  const login = useCallback(() => {
    authService.login()
  }, [])

  const logout = useCallback(async () => {
    setAuth((prev) => ({ ...prev, loading: true }))
    try {
      await authService.logout()
      setAuth({
        authenticated: false,
        instanceUrl: null,
        userId: null,
        orgId: null,
        loading: false,
        error: null,
      })
    } catch (err) {
      setAuth((prev) => ({ ...prev, loading: false, error: err.message }))
    }
  }, [])

  return { ...auth, login, logout, refresh: checkStatus }
}
