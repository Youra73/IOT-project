/**
 * Listens to the SSE stream of roasts. Calls onRoast(text) for each new roast.
 * @return a function that closes the connection.
 */
export function listenEvents(onEvent) {
  const source = new EventSource('/api/roasts/stream')
  source.onmessage = (event) => {
    if (!event.data) return // ignores the empty "heartbeat" messages sent every 15 s
    try {
      onEvent(JSON.parse(event.data))
    } catch {
      console.warn("Message failed", event.data)
    }
  }
  return () => source.close()
}