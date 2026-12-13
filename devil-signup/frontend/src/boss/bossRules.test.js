import { describe, expect, it } from 'vitest'
import { BOSS_STAGES, formatElapsed, isLastStage, stageNumber } from './bossRules'

describe('보스 단계', () => {
  it('메모리 포커, 수식 신호등, 저울 순서다', () => {
    expect(BOSS_STAGES.map((s) => s.value)).toEqual(['MEMORY_POKER', 'FORMULA', 'SOUL_SCALE'])
    expect(stageNumber('MEMORY_POKER')).toBe(1)
    expect(stageNumber('SOUL_SCALE')).toBe(3)
  })

  it('저울이 마지막이다', () => {
    expect(isLastStage('FORMULA')).toBe(false)
    expect(isLastStage('SOUL_SCALE')).toBe(true)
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
