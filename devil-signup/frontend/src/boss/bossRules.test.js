import { describe, expect, it } from 'vitest'
import { attemptText, cardName, equationText, formatElapsed, togglePick } from './bossRules'

describe('카드 고르기', () => {
  it('3장까지 고를 수 있고, 다시 누르면 풀린다', () => {
    expect(togglePick([0, 4], 8, 3)).toEqual([0, 4, 8])
    expect(togglePick([0, 4, 8], 1, 3)).toEqual([0, 4, 8])
    expect(togglePick([0, 4, 8], 4, 3)).toEqual([0, 8])
  })
})

describe('등식 표시', () => {
  it('카드는 A~I로 부른다', () => {
    expect(cardName(0)).toBe('A')
    expect(cardName(8)).toBe('I')
  })

  it('아직 안 고른 칸은 빈칸으로 보여준다', () => {
    expect(equationText([], 3, 21)).toBe('□ + □ + □ = 21')
    expect(equationText([0, 4], 3, 21)).toBe('A + E + □ = 21')
  })
})

describe('저울 기록', () => {
  it('21보다 모자란지 넘었는지 알려준다', () => {
    expect(attemptText({ positions: [0, 4, 8], sum: 18 }, 21)).toBe('A + E + I = 18g (3g 부족)')
    expect(attemptText({ positions: [0, 1, 2], sum: 23 }, 21)).toBe('A + B + C = 23g (2g 초과)')
    expect(attemptText({ positions: [0, 1, 2], sum: 21 }, 21)).toBe('A + B + C = 21g ✅')
  })
})

describe('걸린 시간 표시', () => {
  it('0인 단위는 빼고 보여준다', () => {
    expect(formatElapsed(45)).toBe('45초')
    expect(formatElapsed(125)).toBe('2분 5초')
    expect(formatElapsed(300)).toBe('5분')
    expect(formatElapsed(3725)).toBe('1시간 2분 5초')
  })

  it('1초도 안 걸렸으면 0초다', () => {
    expect(formatElapsed(0)).toBe('0초')
  })
})
