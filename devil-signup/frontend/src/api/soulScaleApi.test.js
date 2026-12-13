import { afterEach, describe, expect, it, vi } from 'vitest'
import { startSoulScale, submitWeights, weigh } from './soulScaleApi'

function mockFetch(status, body) {
  const fetchMock = vi.fn().mockResolvedValue({
    ok: status >= 200 && status < 300,
    status,
    json: () => Promise.resolve(body),
  })
  vi.stubGlobal('fetch', fetchMock)
  return fetchMock
}

afterEach(() => {
  vi.unstubAllGlobals()
})

describe('저울 게임 API', () => {
  it('난이도를 보내 게임을 시작한다', async () => {
    const fetchMock = mockFetch(201, { gameId: 4 })

    await startSoulScale('HARD')

    expect(fetchMock).toHaveBeenCalledWith('/api/soul-scale/games', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ difficulty: 'HARD' }),
    })
  })

  it('저울에 올린 조각과 제출한 무게를 보낸다', async () => {
    const fetchMock = mockFetch(200, {})

    await weigh(4, [0, 2])
    await submitWeights(4, [5, 7, 9])

    expect(fetchMock).toHaveBeenNthCalledWith(1, '/api/soul-scale/games/4/weighings', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ pieces: [0, 2] }),
    })
    expect(fetchMock).toHaveBeenNthCalledWith(2, '/api/soul-scale/games/4/submissions', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ weights: [5, 7, 9] }),
    })
  })
})
