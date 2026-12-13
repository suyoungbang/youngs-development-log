import { afterEach, describe, expect, it, vi } from 'vitest'
import { createSignup, registerSoul, setPassword } from './signupApi'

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

describe('가입 신청서 API', () => {
  it('통과한 메모리 포커 번호와 아이디를 보낸다', async () => {
    const fetchMock = mockFetch(201, { signupId: 'abc', nextStep: 'PASSWORD' })

    const signup = await createSignup(3, 'devil666')

    expect(signup).toEqual({ signupId: 'abc', nextStep: 'PASSWORD' })
    expect(fetchMock).toHaveBeenCalledWith('/api/signups', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ memoryPokerGameId: 3, username: 'devil666' }),
    })
  })

  it('통과한 수식 신호등 번호와 비밀번호를 PUT으로 보낸다', async () => {
    const fetchMock = mockFetch(200, {})

    await setPassword('abc', 7, 'devil-pass-123')

    expect(fetchMock).toHaveBeenCalledWith('/api/signups/abc/password', {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ formulaGameId: 7, password: 'devil-pass-123' }),
    })
  })

  it('통과한 저울 게임 번호와 동의 여부를 PUT으로 보낸다', async () => {
    const fetchMock = mockFetch(200, {})

    await registerSoul('abc', 9, true)

    expect(fetchMock).toHaveBeenCalledWith('/api/signups/abc/soul', {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ soulScaleGameId: 9, agreed: true }),
    })
  })
})
