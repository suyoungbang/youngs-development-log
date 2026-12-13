import { postJson, request } from './client'

const SIGNUPS = '/api/signups'

/** 새로 섞은 판을 받는다. 졌을 때도 이걸로 다시 도전한다. */
export function startBoss(signupId) {
  return request(`${SIGNUPS}/${signupId}/boss/games`, { method: 'POST' })
}

export function attemptBoss(signupId, gameId, positions) {
  return request(`${SIGNUPS}/${signupId}/boss/games/${gameId}/attempts`, postJson({ positions }))
}

export function completeSignup(signupId) {
  return request(`${SIGNUPS}/${signupId}/complete`, { method: 'POST' })
}
