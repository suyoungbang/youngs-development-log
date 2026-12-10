export const MIN_WEIGHT = 1
export const MAX_WEIGHT = 9

/** 손을 놓은 뒤 미끄러지기까지의 시간. null이면 미끄러지지 않는다. */
const SLIP_DELAY_MS = { EASY: null, NORMAL: 1000, HARD: 0 }

export function clampWeight(weight) {
  return Math.min(MAX_WEIGHT, Math.max(MIN_WEIGHT, weight))
}

export function slipDelayMs(difficulty) {
  return SLIP_DELAY_MS[difficulty]
}

/** 미끄러지는 방향. 한 칸 위나 아래로. 쉬움은 0 */
export function slipDelta(difficulty, random = Math.random) {
  if (slipDelayMs(difficulty) === null) return 0
  return random() < 0.5 ? -1 : 1
}

export function pieceName(index) {
  return String.fromCharCode('A'.charCodeAt(0) + index)
}

export function weighingLabel(pieces) {
  return pieces.map(pieceName).join(' + ')
}

export function sumOf(weights) {
  return weights.reduce((sum, w) => sum + w, 0)
}
