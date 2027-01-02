import {
  CartesianGrid, Legend, Line, LineChart, ResponsiveContainer, Tooltip, XAxis, YAxis,
} from 'recharts'
import { formatHour } from '../format.js'

const LINES = [
  { key: 'answered', name: 'Answered', color: 'var(--series-1)' },
  { key: 'blocked', name: 'Blocked', color: 'var(--series-2)' },
]

export default function HourlyChart({ hours }) {
  return (
    <>
      <ResponsiveContainer width="100%" height={260}>
        <LineChart data={hours} margin={{ top: 8, right: 16, bottom: 0, left: 0 }}>
          <CartesianGrid vertical={false} stroke="var(--grid)" />
          <XAxis
            dataKey="start"
            tickFormatter={formatHour}
            minTickGap={40}
            stroke="var(--axis)"
            tick={{ fill: 'var(--muted)', fontSize: 12 }}
          />
          <YAxis
            allowDecimals={false}
            width={48}
            stroke="var(--axis)"
            tick={{ fill: 'var(--muted)', fontSize: 12 }}
          />
          <Tooltip
            labelFormatter={formatHour}
            contentStyle={{ background: 'var(--surface)', borderColor: 'var(--grid)', borderRadius: 6 }}
            itemStyle={{ color: 'var(--text)' }}
          />
          <Legend
            verticalAlign="top"
            align="left"
            height={32}
            formatter={(name) => <span className="legend-text">{name}</span>}
          />
          {LINES.map((line) => (
            <Line
              key={line.key}
              dataKey={line.key}
              name={line.name}
              stroke={line.color}
              strokeWidth={2}
              dot={false}
              activeDot={{ r: 5, stroke: 'var(--surface)', strokeWidth: 2 }}
              isAnimationActive={false}
            />
          ))}
        </LineChart>
      </ResponsiveContainer>
      <details>
        <summary>Show as a table</summary>
        <table>
          <thead>
            <tr><th>Hour</th><th className="number">Answered</th><th className="number">Blocked</th></tr>
          </thead>
          <tbody>
            {hours.map((hour) => (
              <tr key={hour.start}>
                <td>{formatHour(hour.start)}</td>
                <td className="number">{hour.answered}</td>
                <td className="number">{hour.blocked}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </details>
    </>
  )
}
