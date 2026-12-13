import { request } from './client'

const SIGNUPS = '/api/signups'

/** 앞 게임을 이겼으면 다음 게임을, 아니면 같은 게임의 새 문제를 받는다. 응답: { stage, game } */
export function nextBossGame(signupId) {
  return request(`${SIGNUPS}/${signupId}/boss/games`, { method: 'POST' })
}

export function completeSignup(signupId) {
  return request(`${SIGNUPS}/${signupId}/complete`, { method: 'POST' })
}
