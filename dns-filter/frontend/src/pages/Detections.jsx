import { usePolling } from '../usePolling.js'
import { useRules } from '../useRules.js'
import { formatTime } from '../format.js'
import Notice from '../components/Notice.jsx'

export default function Detections() {
  const { data, error, refresh } = usePolling('/detections')
  const { message, save } = useRules(refresh)

  return (
    <>
      <h1>ML detections</h1>
      <p className="muted">
        Names from the last 7 days that look machine-generated. The model can be wrong, so check before you block.
      </p>
      <Notice error={error} message={message} />
      {data && data.length === 0 && <p className="muted">Nothing to review.</p>}
      {data && data.length > 0 && (
        <div className="card scroll">
          <table>
            <thead>
              <tr>
                <th>Domain</th><th className="number">Score</th><th className="number">Queries</th>
                <th>Last seen</th><th>Action</th>
              </tr>
            </thead>
            <tbody>
              {data.map((item) => (
                <tr key={item.domain}>
                  <td className="domain">{item.domain}</td>
                  <td className="number">{(item.score * 100).toFixed(1)}%</td>
                  <td className="number">{item.count}</td>
                  <td>{formatTime(item.lastSeen)}</td>
                  <td className="actions">
                    <button onClick={() => save(item.domain, 'BLOCK')}>Confirm bad</button>
                    <button onClick={() => save(item.domain, 'ALLOW')}>Mark safe</button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </>
  )
}
