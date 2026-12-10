export const KEYS = ['1', '2', '3', '4', '5', '6', '7', '8', '9', '0', '+', '-', '*', '/', '=']

const DISPLAY = { '*': '×', '/': '÷' }

const RANK = { GRAY: 0, YELLOW: 1, GREEN: 2 }

/** 화면에 보여줄 글자. 서버에는 * / 그대로 보낸다. */
export function displayKey(key) {
  return DISPLAY[key] ?? key
}

/** 피셔-예이츠 섞기. 원래 배열은 그대로 두고 새 배열을 돌려준다. */
export function shuffled(keys, random = Math.random) {
  const result = [...keys]
  for (let i = result.length - 1; i > 0; i--) {
    const j = Math.floor(random() * (i + 1))
    ;[result[i], result[j]] = [result[j], result[i]]
  }
  return result
}

/** 지금까지의 추측에서 글자마다 가장 좋은 색. 키패드 버튼을 칠하는 데 쓴다. */
export function keyColors(rows) {
  const colors = {}
  for (const { guess, signals } of rows) {
    ;[...guess].forEach((key, i) => {
      const signal = signals[i]
      if (colors[key] === undefined || RANK[signal] > RANK[colors[key]]) {
        colors[key] = signal
      }
    })
  }
  return colors
}
