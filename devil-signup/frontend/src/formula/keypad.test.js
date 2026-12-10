import { describe, expect, it } from 'vitest'
import { KEYS, displayKey, keyColors, shuffled } from './keypad'

/** 정해진 순서로 값을 내는 가짜 Math.random */
function sequence(...values) {
  let i = 0
  return () => values[i++ % values.length]
}

describe('키패드', () => {
  it('숫자 10개와 기호 5개가 있다', () => {
    expect(KEYS).toHaveLength(15)
    expect(KEYS).toEqual(expect.arrayContaining(['0', '9', '+', '-', '*', '/', '=']))
  })

  it('섞어도 같은 키가 그대로 있고, 원래 배열은 바꾸지 않는다', () => {
    const original = [...KEYS]

    const result = shuffled(KEYS, sequence(0.1, 0.7, 0.3, 0.9))

    expect(result).not.toEqual(KEYS)
    expect([...result].sort()).toEqual([...KEYS].sort())
    expect(KEYS).toEqual(original)
  })

  it('곱하기와 나누기는 × ÷ 로 보여준다', () => {
    expect(displayKey('*')).toBe('×')
    expect(displayKey('/')).toBe('÷')
    expect(displayKey('7')).toBe('7')
  })
})

describe('키 색', () => {
  it('지금까지의 추측에서 글자마다 가장 좋은 색을 기억한다', () => {
    const rows = [
      { guess: '12/2=6', signals: ['YELLOW', 'YELLOW', 'GRAY', 'GRAY', 'YELLOW', 'GRAY'] },
      { guess: '4*3=12', signals: ['YELLOW', 'GREEN', 'YELLOW', 'GREEN', 'GREEN', 'GREEN'] },
    ]

    expect(keyColors(rows)).toEqual({
      1: 'GREEN',
      2: 'GREEN',
      '/': 'GRAY',
      '=': 'GREEN',
      6: 'GRAY',
      4: 'YELLOW',
      '*': 'GREEN',
      3: 'YELLOW',
    })
  })

  it('같은 추측 안에서 회색과 노랑이 같이 나오면 노랑으로 본다', () => {
    // 정답에 2가 하나뿐이면 두 번째 2는 회색이지만, 2는 정답에 있는 글자다.
    const rows = [{ guess: '12/2=6', signals: ['YELLOW', 'YELLOW', 'GRAY', 'GRAY', 'YELLOW', 'GRAY'] }]

    expect(keyColors(rows)['2']).toBe('YELLOW')
  })
})
