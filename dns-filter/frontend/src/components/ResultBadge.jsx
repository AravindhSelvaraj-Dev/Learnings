const RESULTS = {
  ALLOWED: { icon: '✓', label: 'Allowed' },
  FORWARDED: { icon: '→', label: 'Forwarded' },
  BLOCKED: { icon: '✕', label: 'Blocked' },
  FLAGGED: { icon: '!', label: 'Flagged' },
  FAILED: { icon: '?', label: 'Failed' },
}

export default function ResultBadge({ result }) {
  const { icon, label } = RESULTS[result] ?? { icon: '', label: result }
  return (
    <span className={`badge ${result.toLowerCase()}`}>
      <span aria-hidden="true">{icon}</span> {label}
    </span>
  )
}
