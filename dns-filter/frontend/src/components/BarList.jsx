export default function BarList({ items, empty }) {
  if (items.length === 0) {
    return <p className="muted">{empty}</p>
  }
  const largest = Math.max(...items.map((item) => item.count))
  return (
    <ul className="bars">
      {items.map((item) => (
        <li key={item.name} title={`${item.name}: ${item.count.toLocaleString()}`}>
          <span className="bar-name">{item.name}</span>
          <span className="bar-count">{item.count.toLocaleString()}</span>
          <span className="bar" style={{ width: `${(item.count / largest) * 100}%` }} />
        </li>
      ))}
    </ul>
  )
}
