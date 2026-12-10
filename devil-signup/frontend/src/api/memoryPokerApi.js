import { postJson, request } from './client'

export { ApiError } from './client'

const GAMES = '/api/memory-poker/games'

export function startGame(difficulty) {
  return request(GAMES, postJson({ difficulty }))
}

export function reveal(gameId) {
  return request(`${GAMES}/${gameId}/reveal`, { method: 'POST' })
}

export function attempt(gameId, positions) {
  return request(`${GAMES}/${gameId}/attempts`, postJson({ positions }))
}
