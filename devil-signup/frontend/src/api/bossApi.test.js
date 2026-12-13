import { afterEach, describe, expect, it, vi } from 'vitest'
import { completeSignup, nextBossGame } from './bossApi'

afterEach(() => {
  vi.unstubAllGlobals()
})

describe('보스 API', () => {
  it('다음 게임 받기와 가입 완료를 POST로 보낸다', async () => {
    const fetchMock = vi.fn().mockResolvedValue({ ok: true, status: 200, json: () => Promise.resolve({}) })
    vi.stubGlobal('fetch', fetchMock)

    await nextBossGame('abc')
    await completeSignup('abc')

    expect(fetchMock).toHaveBeenNthCalledWith(1, '/api/signups/abc/boss/games', { method: 'POST' })
    expect(fetchMock).toHaveBeenNthCalledWith(2, '/api/signups/abc/complete', { method: 'POST' })
  })
})
