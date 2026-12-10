const GAMES = '/api/memory-poker/games'

/** 서버가 ProblemDetail로 보낸 에러. message에는 서버의 설명(detail)이 들어 있다. */
export class ApiError extends Error {
  constructor(status, message) {
    super(message)
    this.name = 'ApiError'
    this.status = status
  }
}

async function request(url, options) {
  let response
  try {
    response = await fetch(url, options)
  } catch {
    throw new ApiError(0, '서버에 연결할 수 없습니다')
  }
  const body = await response.json().catch(() => null)
  if (!response.ok) {
    throw new ApiError(response.status, body?.detail ?? `요청이 실패했습니다 (${response.status})`)
  }
  return body
}

function postJson(body) {
  return {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(body),
  }
}

export function startGame(difficulty) {
  return request(GAMES, postJson({ difficulty }))
}

export function reveal(gameId) {
  return request(`${GAMES}/${gameId}/reveal`, { method: 'POST' })
}

export function attempt(gameId, positions) {
  return request(`${GAMES}/${gameId}/attempts`, postJson({ positions }))
}
