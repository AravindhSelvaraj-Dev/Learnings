async function request(path, options) {
  const response = await fetch(`/api${path}`, options)
  if (!response.ok) {
    const problem = await response.json().catch(() => null)
    throw new Error(problem?.detail ?? `The server returned an error (${response.status})`)
  }
  return response.status === 204 ? null : response.json()
}

export function get(path, signal) {
  return request(path, { signal })
}

export function saveRule(domain, action) {
  return request('/rules', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ domain, action }),
  })
}

export function deleteRule(id) {
  return request(`/rules/${id}`, { method: 'DELETE' })
}
