import { useEffect, useRef } from 'react'
import { MAX_WEIGHT, MIN_WEIGHT, slipDelayMs, slipDelta } from './soulRules'

/**
 * 악마의 슬라이더. 손을 놓으면 난이도에 따라 한 칸 미끄러진다.
 * 옆의 작은 −/+ 버튼은 미끄러지지 않아서, 언제든 정확하게 고칠 수 있다.
 */
export default function WeightSlider({ name, value, difficulty, onUpdate, mark, disabled }) {
  const timer = useRef(null)

  useEffect(() => () => clearTimeout(timer.current), [])

  function handleRelease() {
    const delay = slipDelayMs(difficulty)
    if (delay === null) return
    const delta = slipDelta(difficulty)
    clearTimeout(timer.current)
    timer.current = setTimeout(() => onUpdate((current) => current + delta), delay)
  }

  return (
    <div className="weight-row">
      <span className="piece-badge">{name}</span>
      <input
        type="range"
        min={MIN_WEIGHT}
        max={MAX_WEIGHT}
        step={1}
        value={value}
        onChange={(e) => onUpdate(() => Number(e.target.value))}
        onPointerUp={handleRelease}
        disabled={disabled}
        aria-label={`${name} 무게`}
      />
      <button type="button" className="nudge" onClick={() => onUpdate((w) => w - 1)} disabled={disabled} aria-label={`${name} 1g 빼기`}>
        −
      </button>
      <span className="weight-value">{value}g</span>
      <button type="button" className="nudge" onClick={() => onUpdate((w) => w + 1)} disabled={disabled} aria-label={`${name} 1g 더하기`}>
        +
      </button>
      <span className="weight-mark">{mark}</span>
    </div>
  )
}
