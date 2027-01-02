import { useState } from 'react'
import { deleteRule, saveRule } from './api.js'

export function useRules(refresh) {
  const [message, setMessage] = useState(null)

  async function run(change, success) {
    try {
      await change()
      setMessage({ text: success, failed: false })
      refresh()
      return true
    } catch (problem) {
      setMessage({ text: problem.message, failed: true })
      return false
    }
  }

  return {
    message,
    save: (domain, action) =>
      run(
        () => saveRule(domain, action),
        `${domain} will be ${action === 'ALLOW' ? 'allowed' : 'blocked'} within a few seconds.`,
      ),
    remove: (rule) => run(() => deleteRule(rule.id), `Removed the rule for ${rule.domain}.`),
  }
}
