import { afterEach, describe, expect, it, vi } from 'vitest'
import { attemptBoss, completeSignup, startBoss } from './bossApi'

afterEach(() => {
  vi.unstubAllGlobals()
})

describe('보스 API', () => {
  it('시작, 카드 고르기, 가입 완료를 POST로 보낸다', async () => {
    const fetchMock = vi.fn().mockResolvedValue({ ok: true, status: 200, json: () => Promise.resolve({}) })
    vi.stubGlobal('fetch', fetchMock)

    await startBoss('abc')
    await attemptBoss('abc', 7, [0, 4, 8])
    await completeSignup('abc')

    expect(fetchMock).toHaveBeenNthCalledWith(1, '/api/signups/abc/boss/games', { method: 'POST' })
    expect(fetchMock).toHaveBeenNthCalledWith(2, '/api/signups/abc/boss/games/7/attempts', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ positions: [0, 4, 8] }),
    })
    expect(fetchMock).toHaveBeenNthCalledWith(3, '/api/signups/abc/complete', { method: 'POST' })
  })
})
