import { useCallback, useEffect, useState } from 'react'
import { get } from './api.js'

const REFRESH_MS = 3000

export function usePolling(path) {
  const [data, setData] = useState(null)
  const [error, setError] = useState(null)
  const [version, setVersion] = useState(0)

  useEffect(() => {
    const controller = new AbortController()
    let timer

    async function load() {
      try {
        const result = await get(path, controller.signal)
        setData(result)
        setError(null)
      } catch (problem) {
        if (controller.signal.aborted) return
        setError(problem.message)
      }
      if (!controller.signal.aborted) {
        timer = setTimeout(load, REFRESH_MS)
      }
    }

    load()
    return () => {
      controller.abort()
      clearTimeout(timer)
    }
  }, [path, version])

  const refresh = useCallback(() => setVersion((value) => value + 1), [])

  return { data, error, refresh }
}
