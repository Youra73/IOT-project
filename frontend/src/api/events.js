/**
 * Listens to the SSE stream of roasts. Calls onRoast(text) for each new roast.
 * @return a function that closes the connection.
 */
export function listenRoasts(onRoast) {
  const source = new EventSource('/api/roasts/stream')
  source.onmessage = (event) => {
    if (event.data) onRoast(event.data) // ignores the empty "heartbeat" messages sent every 15 s
  }
  return () => source.close()
}