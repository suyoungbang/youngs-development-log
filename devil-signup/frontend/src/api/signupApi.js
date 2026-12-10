import { postJson, putJson, request } from './client'

const SIGNUPS = '/api/signups'

export function createSignup(memoryPokerGameId, username) {
  return request(SIGNUPS, postJson({ memoryPokerGameId, username }))
}

export function setPassword(signupId, formulaGameId, password) {
  return request(`${SIGNUPS}/${signupId}/password`, putJson({ formulaGameId, password }))
}
