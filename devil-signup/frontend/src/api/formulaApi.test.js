import { afterEach, describe, expect, it, vi } from 'vitest'
import { ApiError } from './client'
import { guessFormula, startFormula } from './formulaApi'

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

describe('수식 신호등 API', () => {
  it('난이도를 보내 게임을 시작한다', async () => {
    const fetchMock = mockFetch(201, { gameId: 7, length: 6 })

    const game = await startFormula('NORMAL')

    expect(game).toEqual({ gameId: 7, length: 6 })
    expect(fetchMock).toHaveBeenCalledWith('/api/formula/games', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ difficulty: 'NORMAL' }),
    })
  })

  it('추측한 수식을 보낸다', async () => {
    const fetchMock = mockFetch(200, { guessNumber: 1 })

    await guessFormula(7, '3*4=12')

    expect(fetchMock).toHaveBeenCalledWith('/api/formula/games/7/guesses', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ guess: '3*4=12' }),
    })
  })

  it('틀린 등식이면 서버가 알려준 이유로 에러를 던진다', async () => {
    mockFetch(400, { detail: '등식이 참이 아닙니다. 왼쪽은 12입니다' })

    const error = await guessFormula(7, '3*4=13').catch((e) => e)

    expect(error).toBeInstanceOf(ApiError)
    expect(error.status).toBe(400)
    expect(error.message).toBe('등식이 참이 아닙니다. 왼쪽은 12입니다')
  })
})
