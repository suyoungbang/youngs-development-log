import { describe, expect, it } from 'vitest'
import { passwordError, usernameError } from './rules'

describe('아이디 규칙', () => {
  it('영어 소문자와 숫자 4~12자면 통과', () => {
    expect(usernameError('devil666')).toBeNull()
    expect(usernameError('abcd')).toBeNull()
    expect(usernameError('a'.repeat(12))).toBeNull()
  })

  it('규칙에 안 맞으면 서버와 같은 문장으로 알려준다', () => {
    for (const username of ['abc', 'a'.repeat(13), 'Devil', 'devil_1', '악마']) {
      expect(usernameError(username)).toBe('아이디는 영어 소문자와 숫자 4~12자여야 합니다')
    }
  })
})

describe('비밀번호 규칙', () => {
  it('8~30자이고 확인이 같으면 통과', () => {
    expect(passwordError('12345678', '12345678')).toBeNull()
  })

  it('길이가 틀리면 알려준다', () => {
    expect(passwordError('short', 'short')).toBe('비밀번호는 8~30자여야 합니다')
    expect(passwordError('a'.repeat(31), 'a'.repeat(31))).toBe('비밀번호는 8~30자여야 합니다')
  })

  it('확인이 다르면 알려준다', () => {
    expect(passwordError('12345678', '12345679')).toBe('비밀번호 확인이 다릅니다')
  })
})
