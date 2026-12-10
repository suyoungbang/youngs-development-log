// 서버와 같은 규칙. 화면에서 먼저 알려주고, 최종 판단은 서버가 한다.

const USERNAME = /^[a-z0-9]{4,12}$/
const MIN_PASSWORD = 8
const MAX_PASSWORD = 30

export function usernameError(username) {
  return USERNAME.test(username) ? null : '아이디는 영어 소문자와 숫자 4~12자여야 합니다'
}

export function passwordError(password, confirm) {
  if (password.length < MIN_PASSWORD || password.length > MAX_PASSWORD) {
    return `비밀번호는 ${MIN_PASSWORD}~${MAX_PASSWORD}자여야 합니다`
  }
  if (password !== confirm) {
    return '비밀번호 확인이 다릅니다'
  }
  return null
}
