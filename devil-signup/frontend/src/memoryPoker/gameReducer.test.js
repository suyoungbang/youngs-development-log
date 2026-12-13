import { describe, expect, it } from 'vitest'
import { createState, gameReducer } from './gameReducer'

const card = (rank, suit) => ({ rank, suit })
const sixteenCards = Array.from({ length: 16 }, (_, i) => card(i % 2 ? 'ACE' : 'TWO', 'SPADES'))

const started = {
  gameId: 7,
  difficulty: 'NORMAL',
  target: 'TWO_PAIR',
  cards: sixteenCards,
  memorizeSeconds: 20,
  maxAttempts: 3,
  previewCard: card('KING', 'HEARTS'),
}

const publicCards = [card('KING', 'HEARTS'), card('SEVEN', 'CLUBS'), card('THREE', 'DIAMONDS')]

const attemptResult = (overrides) => ({
  attemptNumber: 1,
  positions: [0, 1],
  cards: [sixteenCards[0], sixteenCards[1]],
  handRank: 'ONE_PAIR',
  passed: false,
  remainingAttempts: 2,
  status: 'PLAYING',
  ...overrides,
})

function play(...actions) {
  return actions.reduce(gameReducer, createState(started))
}

describe('메모리 포커 진행 흐름', () => {
  it('게임이 시작되면 카드 16장을 외우는 단계가 된다', () => {
    const state = createState(started)

    expect(state.phase).toBe('memorizing')
    expect(state.gameId).toBe(7)
    expect(state.cards).toHaveLength(16)
    expect(state.previewCard).toEqual(card('KING', 'HEARTS'))
    expect(state.remainingAttempts).toBe(3)
  })

  it('공개 카드를 받으면 카드를 고르는 단계가 된다', () => {
    const state = play({ type: 'revealed', publicCards })

    expect(state.phase).toBe('picking')
    expect(state.publicCards).toEqual(publicCards)
  })

  it('카드는 2장까지 고를 수 있고, 다시 누르면 고르기가 풀린다', () => {
    const picking = play({ type: 'revealed', publicCards })

    const two = [1, 2, 3].reduce(
      (state, position) => gameReducer(state, { type: 'toggle', position }),
      picking,
    )
    expect(two.selected).toEqual([1, 2])

    const one = gameReducer(two, { type: 'toggle', position: 1 })
    expect(one.selected).toEqual([2])
  })

  it('못 미치면 고른 2장은 앞면으로 남고, 남은 기회로 다시 고른다', () => {
    const state = play(
      { type: 'revealed', publicCards },
      { type: 'toggle', position: 0 },
      { type: 'toggle', position: 1 },
      { type: 'submit' },
      { type: 'attempted', result: attemptResult() },
    )

    expect(state.phase).toBe('picking')
    expect(state.selected).toEqual([])
    expect(state.remainingAttempts).toBe(2)
    expect(state.opened).toEqual({ 0: sixteenCards[0], 1: sixteenCards[1] })
    expect(state.attempts).toHaveLength(1)
  })

  it('이미 앞면인 카드는 다시 고를 수 없다', () => {
    const state = play(
      { type: 'revealed', publicCards },
      { type: 'toggle', position: 0 },
      { type: 'toggle', position: 1 },
      { type: 'submit' },
      { type: 'attempted', result: attemptResult() },
      { type: 'toggle', position: 0 },
    )

    expect(state.selected).toEqual([])
  })

  it('통과하면 통과 화면, 기회를 다 쓰면 실패 화면이 된다', () => {
    const base = [
      { type: 'revealed', publicCards },
      { type: 'submit' },
    ]

    expect(play(...base, { type: 'attempted', result: attemptResult({ passed: true, status: 'PASSED' }) }).phase)
      .toBe('passed')
    expect(play(...base, { type: 'attempted', result: attemptResult({ remainingAttempts: 0, status: 'FAILED' }) }).phase)
      .toBe('failed')
  })

  it('채점 중에 서버 에러가 나면 메시지를 보여주고 다시 고를 수 있다', () => {
    const errored = play(
      { type: 'revealed', publicCards },
      { type: 'submit' },
      { type: 'error', message: '서버에 연결할 수 없습니다' },
    )

    expect(errored.error).toBe('서버에 연결할 수 없습니다')
    expect(errored.phase).toBe('picking')
  })
})
