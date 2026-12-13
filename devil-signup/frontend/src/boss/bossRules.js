export function cardName(position) {
  return String.fromCharCode('A'.charCodeAt(0) + position)
}

/** 카드를 고르거나 풀고, 정해진 장수까지만 고르게 한다. */
export function togglePick(selected, position, pickCount) {
  if (selected.includes(position)) return selected.filter((p) => p !== position)
  if (selected.length >= pickCount) return selected
  return [...selected, position]
}

/** "A + E + □ = 21" */
export function equationText(selected, pickCount, target) {
  const slots = Array.from({ length: pickCount }, (_, i) => (i < selected.length ? cardName(selected[i]) : '□'))
  return `${slots.join(' + ')} = ${target}`
}

/** "A + E + I = 18g (3g 부족)" */
export function attemptText({ positions, sum }, target) {
  const gap = target - sum
  const verdict = gap === 0 ? '✅' : gap > 0 ? `(${gap}g 부족)` : `(${-gap}g 초과)`
  return `${positions.map(cardName).join(' + ')} = ${sum}g ${verdict}`
}

/** 125 → "2분 5초". 0인 단위는 뺀다. */
export function formatElapsed(totalSeconds) {
  const parts = [
    [Math.floor(totalSeconds / 3600), '시간'],
    [Math.floor((totalSeconds % 3600) / 60), '분'],
    [totalSeconds % 60, '초'],
  ].filter(([value]) => value > 0)
  return parts.length === 0 ? '0초' : parts.map(([value, unit]) => value + unit).join(' ')
}
