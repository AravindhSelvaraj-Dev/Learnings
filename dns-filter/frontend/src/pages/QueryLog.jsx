import { useState } from 'react'
import { usePolling } from '../usePolling.js'
import { useRules } from '../useRules.js'
import { formatTime, REASONS } from '../format.js'
import Notice from '../components/Notice.jsx'
import ResultBadge from '../components/ResultBadge.jsx'

export default function QueryLog() {
  const [search, setSearch] = useState('')
  const [result, setResult] = useState('')
  const [page, setPage] = useState(0)

  const params = new URLSearchParams({ search, result, page })
  const { data, error, refresh } = usePolling(`/queries?${params}`)
  const { message, save } = useRules(refresh)

  function change(setter) {
    return (event) => {
      setter(event.target.value)
      setPage(0)
    }
  }

  return (
    <>
      <h1>Query log</h1>
      <div className="filters">
        <input
          type="search"
          placeholder="Search domains"
          aria-label="Search domains"
          value={search}
          onChange={change(setSearch)}
        />
        <select aria-label="Result" value={result} onChange={change(setResult)}>
          <option value="">All results</option>
          <option value="FORWARDED">Forwarded</option>
          <option value="ALLOWED">Allowed</option>
          <option value="BLOCKED">Blocked</option>
          <option value="FLAGGED">Flagged</option>
          <option value="FAILED">Failed</option>
        </select>
      </div>
      <Notice error={error} message={message} />
      {data && data.items.length === 0 && <p className="muted">No queries found.</p>}
      {data && data.items.length > 0 && (
        <>
          <div className="card scroll">
            <table>
              <thead>
                <tr>
                  <th>Time</th><th>Device</th><th>Domain</th><th>Type</th><th>Result</th><th>Reason</th><th>Action</th>
                </tr>
              </thead>
              <tbody>
                {data.items.map((query) => {
                  const blocked = query.result === 'BLOCKED'
                  return (
                    <tr key={query.id}>
                      <td>{formatTime(query.queriedAt)}</td>
                      <td>{query.client}</td>
                      <td className="domain">{query.domain}</td>
                      <td>{query.recordType}</td>
                      <td><ResultBadge result={query.result} /></td>
                      <td>
                        {REASONS[query.reason] ?? '-'}
                        {query.rule && query.rule !== query.domain && (
                          <span className="muted"> ({query.rule})</span>
                        )}
                      </td>
                      <td>
                        <button onClick={() => save(query.domain, blocked ? 'ALLOW' : 'BLOCK')}>
                          {blocked ? 'Allow' : 'Block'}
                        </button>
                      </td>
                    </tr>
                  )
                })}
              </tbody>
            </table>
          </div>
          <div className="pager">
            <button disabled={page === 0} onClick={() => setPage(page - 1)}>Newer</button>
            <span>Page {data.page + 1} of {data.pages} ({data.total.toLocaleString()} queries)</span>
            <button disabled={page + 1 >= data.pages} onClick={() => setPage(page + 1)}>Older</button>
          </div>
        </>
      )}
    </>
  )
}
