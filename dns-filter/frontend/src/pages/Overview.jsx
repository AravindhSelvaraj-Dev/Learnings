import { usePolling } from '../usePolling.js'
import { formatPercent, REASONS } from '../format.js'
import BarList from '../components/BarList.jsx'
import HourlyChart from '../components/HourlyChart.jsx'
import Notice from '../components/Notice.jsx'

const zone = Intl.DateTimeFormat().resolvedOptions().timeZone

function Tile({ label, value }) {
  return (
    <div className="card tile">
      <span className="muted">{label}</span>
      <strong>{value}</strong>
    </div>
  )
}

export default function Overview() {
  const { data, error } = usePolling(`/stats?zone=${encodeURIComponent(zone)}`)

  return (
    <>
      <h1>Last 24 hours</h1>
      <Notice error={error} />
      {!data && !error && <p className="muted">Loading</p>}
      {data && (
        <>
          <div className="tiles">
            <Tile label="Queries" value={data.totals.total.toLocaleString()} />
            <Tile label="Blocked" value={data.totals.blocked.toLocaleString()} />
            <Tile label="Block rate" value={formatPercent(data.totals.blocked, data.totals.total)} />
            <Tile label="Flagged by ML" value={data.totals.flagged.toLocaleString()} />
            <Tile label="Devices" value={data.totals.devices.toLocaleString()} />
          </div>
          <section className="card">
            <h2>Queries per hour</h2>
            <HourlyChart hours={data.hours} />
          </section>
          <div className="columns">
            <section className="card">
              <h2>Top blocked domains</h2>
              <BarList items={data.topBlocked} empty="Nothing has been blocked yet." />
            </section>
            <section className="card">
              <h2>Why they were blocked</h2>
              <BarList
                items={data.reasons.map((item) => ({ ...item, name: REASONS[item.name] }))}
                empty="Nothing has been blocked yet."
              />
            </section>
          </div>
        </>
      )}
    </>
  )
}
