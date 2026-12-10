import { describe, expect, it } from 'vitest'
import { cardLabel, isRed, handRankLabel } from './cards'

describe('카드 표시', () => {
  it('숫자와 무늬 기호로 보여준다', () => {
    expect(cardLabel({ rank: 'TEN', suit: 'HEARTS' })).toBe('10♥')
    expect(cardLabel({ rank: 'ACE', suit: 'SPADES' })).toBe('A♠')
    expect(cardLabel({ rank: 'QUEEN', suit: 'DIAMONDS' })).toBe('Q♦')
    expect(cardLabel({ rank: 'TWO', suit: 'CLUBS' })).toBe('2♣')
  })

  it('하트와 다이아는 빨간색이다', () => {
    expect(isRed({ rank: 'TWO', suit: 'HEARTS' })).toBe(true)
    expect(isRed({ rank: 'TWO', suit: 'DIAMONDS' })).toBe(true)
    expect(isRed({ rank: 'TWO', suit: 'SPADES' })).toBe(false)
  })

  it('족보는 한글 이름으로 보여준다', () => {
    expect(handRankLabel('TWO_PAIR')).toBe('투페어')
    expect(handRankLabel('STRAIGHT_FLUSH')).toBe('스트레이트 플러시')
  })
})
