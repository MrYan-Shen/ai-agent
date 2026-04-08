export interface StreamSseTextOptions {
  onData: (data: string) => void
  onError?: (err: unknown) => void
  signal?: AbortSignal
}

// Read SSE (or SSE-ish) stream from the backend and emit `data:` payloads incrementally.
// Backend for `Flux<String>` may or may not include standard `data:` lines, so we include a fallback.
export async function streamSseText(url: string, options: StreamSseTextOptions): Promise<void> {
  const res = await fetch(url, {
    method: 'GET',
    headers: {
      Accept: 'text/event-stream'
    },
    signal: options.signal
  })

  if (!res.ok) {
    const text = await res.text().catch(() => '')
    throw new Error(`SSE request failed: ${res.status} ${res.statusText}${text ? ` - ${text}` : ''}`)
  }

  if (!res.body) throw new Error('SSE response has no body')

  const reader = res.body.getReader()
  const decoder = new TextDecoder('utf-8')

  // mode:
  // - unknown: before we detect `data:`/SSE fields, treat non-empty lines as raw
  // - sse: standard SSE parsing; emit immediately on every `data:` line for better streaming robustness
  // - raw: emit each non-empty line directly
  let mode: 'unknown' | 'sse' | 'raw' = 'unknown'
  let buffer = ''

  const handleLine = (line: string) => {
    // Normalize: avoid \r at end
    const l = line.replace(/\r$/, '')

    if (l.startsWith('data:')) {
      mode = 'sse'
      const payload = l.slice(5).trimStart()
      options.onData(payload)
      return
    }

    if (l.startsWith('event:') || l.startsWith('id:') || l.startsWith('retry:') || l.startsWith(':')) {
      // SSE fields / comments
      mode = 'sse'
      return
    }

    if (l.trim() === '') {
      return
    }

    if (mode === 'raw') {
      options.onData(l)
      return
    }

    if (mode === 'unknown') {
      mode = 'raw'
      options.onData(l)
    }
  }

  try {
    while (true) {
      const { value, done } = await reader.read()
      if (done) break

      buffer += decoder.decode(value, { stream: true })

      // Process complete lines. Keep the trailing partial line in `buffer`.
      const lines = buffer.split(/\n/)
      buffer = lines.pop() ?? ''

      for (const line of lines) {
        handleLine(line)
      }
    }

    // Flush remaining buffer.
    if (buffer.length > 0) {
      handleLine(buffer)
    }
  } catch (err) {
    options.onError?.(err)
    throw err
  }
}

