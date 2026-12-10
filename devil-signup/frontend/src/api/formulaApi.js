import { postJson, request } from './client'

const GAMES = '/api/formula/games'

export function startFormula(difficulty) {
  return request(GAMES, postJson({ difficulty }))
}

export function guessFormula(gameId, guess) {
  return request(`${GAMES}/${gameId}/guesses`, postJson({ guess }))
}
