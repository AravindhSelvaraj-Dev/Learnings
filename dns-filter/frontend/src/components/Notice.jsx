export default function Notice({ error, message }) {
  if (error) {
    return (
      <p className="notice failed" role="alert">
        Can&apos;t load the latest data. Check that the backend is running. ({error})
      </p>
    )
  }
  if (message) {
    return (
      <p className={message.failed ? 'notice failed' : 'notice'} role="status">
        {message.text}
      </p>
    )
  }
  return null
}
