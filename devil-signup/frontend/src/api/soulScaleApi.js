import { postJson, request } from './client'

const GAMES = '/api/soul-scale/games'

export function startSoulScale(difficulty) {
  return request(GAMES, postJson({ difficulty }))
}

export function weigh(gameId, pieces) {
  return request(`${GAMES}/${gameId}/weighings`, postJson({ pieces }))
}

export function submitWeights(gameId, weights) {
  return request(`${GAMES}/${gameId}/submissions`, postJson({ weights }))
}
