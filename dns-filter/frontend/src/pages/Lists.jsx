import { useState } from 'react'
import { usePolling } from '../usePolling.js'
import { useRules } from '../useRules.js'
import { formatTime } from '../format.js'
import Notice from '../components/Notice.jsx'

function RuleList({ title, rules, onRemove }) {
  return (
    <section className="card">
      <h2>{title}</h2>
      {rules.length === 0 && <p className="muted">No domains yet.</p>}
      <ul className="rules">
        {rules.map((rule) => (
          <li key={rule.id}>
            <span className="domain">{rule.domain}</span>
            <button onClick={() => onRemove(rule)} aria-label={`Remove ${rule.domain}`}>Remove</button>
          </li>
        ))}
      </ul>
    </section>
  )
}

export default function Lists() {
  const [domain, setDomain] = useState('')
  const [action, setAction] = useState('BLOCK')
  const rules = usePolling('/rules')
  const feeds = usePolling('/feeds')
  const { message, save, remove } = useRules(rules.refresh)

  async function submit(event) {
    event.preventDefault()
    if (await save(domain, action)) {
      setDomain('')
    }
  }

  return (
    <>
      <h1>Lists</h1>
      <p className="muted">
        A rule covers the domain and everything under it. If two rules match, the more specific one wins.
      </p>
      <form className="filters" onSubmit={submit}>
        <input
          required
          placeholder="example.com"
          aria-label="Domain"
          value={domain}
          onChange={(event) => setDomain(event.target.value)}
        />
        <select aria-label="Action" value={action} onChange={(event) => setAction(event.target.value)}>
          <option value="BLOCK">Block</option>
          <option value="ALLOW">Allow</option>
        </select>
        <button className="primary">Add rule</button>
      </form>
      <Notice error={rules.error ?? feeds.error} message={message} />
      {rules.data && (
        <div className="columns">
          <RuleList
            title="Blocked"
            rules={rules.data.filter((rule) => rule.action === 'BLOCK')}
            onRemove={remove}
          />
          <RuleList
            title="Allowed"
            rules={rules.data.filter((rule) => rule.action === 'ALLOW')}
            onRemove={remove}
          />
        </div>
      )}
      <section className="card">
        <h2>Threat feeds</h2>
        {feeds.data?.length === 0 && <p className="muted">No feed has been loaded yet.</p>}
        {feeds.data?.map((feed) => (
          <p key={feed.name}>
            <strong>{feed.name}</strong>: {feed.domainCount.toLocaleString()} domains,{' '}
            updated {formatTime(feed.updatedAt)}
          </p>
        ))}
      </section>
    </>
  )
}
