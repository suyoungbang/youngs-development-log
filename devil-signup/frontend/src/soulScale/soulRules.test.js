import { describe, expect, it } from 'vitest'
import { clampWeight, pieceName, slipDelayMs, slipDelta, sumOf, weighingLabel } from './soulRules'

describe('무게 범위', () => {
  it('1~9g 밖으로 나가지 않는다', () => {
    expect(clampWeight(0)).toBe(1)
    expect(clampWeight(10)).toBe(9)
    expect(clampWeight(5)).toBe(5)
  })
})

describe('미끄러지는 슬라이더', () => {
  it('쉬움은 미끄러지지 않는다', () => {
    expect(slipDelayMs('EASY')).toBeNull()
    expect(slipDelta('EASY', () => 0.9)).toBe(0)
  })

  it('보통은 놓고 1초 뒤, 어려움은 놓자마자 미끄러진다', () => {
    expect(slipDelayMs('NORMAL')).toBe(1000)
    expect(slipDelayMs('HARD')).toBe(0)
  })

  it('한 칸 위나 아래로 미끄러진다', () => {
    expect(slipDelta('NORMAL', () => 0.1)).toBe(-1)
    expect(slipDelta('HARD', () => 0.9)).toBe(1)
  })
})

describe('표시', () => {
  it('조각은 A, B, C...로 부른다', () => {
    expect(pieceName(0)).toBe('A')
    expect(pieceName(4)).toBe('E')
  })

  it('저울 기록은 "A + C" 처럼 보여준다', () => {
    expect(weighingLabel([0, 2])).toBe('A + C')
  })

  it('입력한 무게의 합을 계산한다', () => {
    expect(sumOf([5, 7, 9])).toBe(21)
  })
})
