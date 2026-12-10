import { afterEach, describe, expect, it, vi } from 'vitest'
import { ApiError, attempt, reveal, startGame } from './memoryPokerApi'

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

describe('메모리 포커 API', () => {
  it('난이도를 보내 게임을 시작한다', async () => {
    const fetchMock = mockFetch(201, { gameId: 1 })

    const game = await startGame('HARD')

    expect(game).toEqual({ gameId: 1 })
    expect(fetchMock).toHaveBeenCalledWith('/api/memory-poker/games', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ difficulty: 'HARD' }),
    })
  })

  it('공개 카드를 받고, 고른 두 자리를 보낸다', async () => {
    const fetchMock = mockFetch(200, {})

    await reveal(3)
    await attempt(3, [4, 9])

    expect(fetchMock).toHaveBeenNthCalledWith(1, '/api/memory-poker/games/3/reveal', { method: 'POST' })
    expect(fetchMock).toHaveBeenNthCalledWith(2, '/api/memory-poker/games/3/attempts', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ positions: [4, 9] }),
    })
  })

  it('에러 응답이면 서버가 보낸 설명과 상태 코드를 담아 던진다', async () => {
    mockFetch(409, { status: 409, detail: '아직 외우는 시간입니다' })

    const error = await reveal(3).catch((e) => e)

    expect(error).toBeInstanceOf(ApiError)
    expect(error.status).toBe(409)
    expect(error.message).toBe('아직 외우는 시간입니다')
  })
})
