import { useEffect, useState } from 'react'
import { guessFormula, startFormula } from '../api/formulaApi'
import { DevilSays } from '../devil/Devil'
import GameGuide, { DifficultyPicker } from '../guide/GameGuide'
import { KEYS, displayKey, keyColors, shuffled } from './keypad'
import './FormulaSignal.css'

const DIFFICULTIES = [
  { value: 'EASY', name: '쉬움', description: '5칸. 제출할 때만 키패드가 섞인다', shuffleOnPress: false, hideLabels: false },
  { value: 'NORMAL', name: '보통', description: '6칸. 누를 때마다 키패드가 섞인다', shuffleOnPress: true, hideLabels: false },
  { value: 'HARD', name: '어려움', description: '7칸. 누를 때마다 섞이고, 글자가 잠깐 사라진다', shuffleOnPress: true, hideLabels: true },
]

/** 어려움에서 섞인 뒤 키 글자를 가리는 시간 */
const HIDE_LABELS_MS = 500

export default function FormulaSignal({ onPass }) {
  const [game, setGame] = useState(null)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState(null)

  async function handleStart(difficulty) {
    setLoading(true)
    setError(null)
    try {
      const started = await startFormula(difficulty)
      setGame({ ...started, rule: DIFFICULTIES.find((d) => d.value === difficulty) })
    } catch (e) {
      setError(e.message)
    } finally {
      setLoading(false)
    }
  }

  if (!game) {
    return <DifficultySelect onSelect={handleStart} loading={loading} error={error} />
  }
  return <Board key={game.gameId} game={game} onPass={() => onPass(game.gameId)} onRestart={() => setGame(null)} />
}

const STEPS = [
  <>악마의 비밀번호는 <b>계산이 맞는 등식</b>입니다. 숫자와 + − × ÷ = 로 되어 있습니다.</>,
  <>키패드로 등식을 추측해서 제출합니다. 키패드 자리는 계속 바뀝니다.</>,
  <>칸마다 신호등이 켜집니다. 색을 보고 다음 추측을 고칩니다.</>,
  <>기회는 <b>6번</b>입니다. 계산이 틀린 등식은 제출해도 기회가 줄지 않습니다.</>,
]

/** 정답이 2+3=5일 때 3+2=5를 제출한 결과. 계산이 맞아도 순서가 다르면 통과가 아니라는 것까지 보여준다. */
const EXAMPLE_GUESS = '3+2=5'
const EXAMPLE_SIGNALS = ['YELLOW', 'GREEN', 'YELLOW', 'GREEN', 'GREEN']

function Example() {
  return (
    <>
      <p>비밀번호가 <code>2+3=5</code>일 때 <code>3+2=5</code>를 제출하면:</p>
      <div className="guide-row">
        {[...EXAMPLE_GUESS].map((char, index) => (
          <span key={index} className={`cell ${EXAMPLE_SIGNALS[index]}`}>{char}</span>
        ))}
      </div>
      <p>2와 3은 들어 있지만 자리가 반대라서 노란불입니다. 계산이 맞아도 <b>글자 순서까지 같아야</b> 통과합니다.</p>
      <ul className="signal-legend">
        <li><span className="cell GREEN">3</span> 자리까지 맞음</li>
        <li><span className="cell YELLOW">4</span> 있는데 자리가 틀림</li>
        <li><span className="cell GRAY">7</span> 없음</li>
      </ul>
    </>
  )
}

function DifficultySelect({ onSelect, loading, error }) {
  return (
    <section className="panel">
      <GameGuide
        title="2단계: 비밀번호 설정"
        story="비밀번호를 정하고 싶다고요? 그럼 제 비밀번호부터 맞혀 보시죠."
        steps={STEPS}
        example={<Example />}
      />
      <DifficultyPicker difficulties={DIFFICULTIES} onSelect={onSelect} loading={loading} />
      {error && <p className="error">{error}</p>}
    </section>
  )
}

function Board({ game, onPass, onRestart }) {
  const { gameId, length, maxGuesses, rule } = game
  const [rows, setRows] = useState([])
  const [input, setInput] = useState('')
  const [keys, setKeys] = useState(() => shuffled(KEYS))
  const [labelsHidden, setLabelsHidden] = useState(rule.hideLabels)
  const [checking, setChecking] = useState(false)
  const [message, setMessage] = useState(null)
  const [result, setResult] = useState(null)

  // 어려움: 가린 글자를 잠시 뒤에 다시 보여준다. 연달아 누르면 다시 처음부터 기다린다.
  useEffect(() => {
    if (!labelsHidden) return
    const timer = setTimeout(() => setLabelsHidden(false), HIDE_LABELS_MS)
    return () => clearTimeout(timer)
  }, [labelsHidden, keys])

  function reshuffle() {
    setKeys((current) => shuffled(current))
    if (rule.hideLabels) setLabelsHidden(true)
  }

  function press(key) {
    if (input.length >= length) return
    setInput(input + key)
    setMessage(null)
    if (rule.shuffleOnPress) reshuffle()
  }

  function erase() {
    setInput(input.slice(0, -1))
    setMessage(null)
    if (rule.shuffleOnPress) reshuffle()
  }

  async function submit() {
    reshuffle()
    if (input.length !== length) {
      setMessage(`${length}칸을 모두 채워야 합니다`)
      return
    }
    setChecking(true)
    try {
      const response = await guessFormula(gameId, input)
      setRows([...rows, { guess: response.guess, signals: response.signals }])
      setInput('')
      setMessage(null)
      if (response.status !== 'PLAYING') setResult(response)
    } catch (e) {
      // 참이 아닌 등식은 기회를 쓰지 않는다. 입력은 남겨서 고칠 수 있게 한다.
      setMessage(e.message)
    } finally {
      setChecking(false)
    }
  }

  if (result) {
    return <Result result={result} rows={rows} length={length} onPass={onPass} onRestart={onRestart} />
  }

  const colors = keyColors(rows)

  return (
    <section className="panel">
      <div className="status-bar">
        <span>악마의 비밀번호를 맞히세요 ({length}칸)</span>
        <span>남은 기회 <b>{maxGuesses - rows.length}</b>번</span>
      </div>

      <Grid rows={rows} input={input} length={length} maxGuesses={maxGuesses} />

      {message && <p className="error formula-message">{message}</p>}

      <div className={`keypad ${labelsHidden ? 'labels-hidden' : ''}`}>
        {keys.map((key) => (
          <button
            key={key}
            type="button"
            className={`key ${colors[key] ?? ''}`}
            onClick={() => press(key)}
            disabled={checking}
          >
            {displayKey(key)}
          </button>
        ))}
      </div>
      <div className="keypad-actions">
        <button type="button" className="key-action" onClick={erase} disabled={checking || input.length === 0}>
          ⌫ 지우기
        </button>
        <button type="button" className="submit" onClick={submit} disabled={checking}>
          {checking ? '악마가 확인 중...' : '제출'}
        </button>
      </div>
    </section>
  )
}

function Grid({ rows, input, length, maxGuesses }) {
  const lines = []
  for (let r = 0; r < maxGuesses; r++) {
    const row = rows[r]
    const text = row ? row.guess : r === rows.length ? input : ''
    lines.push(
      <div key={r} className="grid-row" style={{ gridTemplateColumns: `repeat(${length}, 1fr)` }}>
        {Array.from({ length }, (_, c) => (
          <span key={c} className={`cell ${row ? row.signals[c] : text[c] ? 'typed' : ''}`}>
            {text[c] ? displayKey(text[c]) : ''}
          </span>
        ))}
      </div>,
    )
  }
  return <div className="grid">{lines}</div>
}

function Result({ result, rows, length, onPass, onRestart }) {
  const passed = result.status === 'PASSED'
  return (
    <section className={`panel result ${passed ? 'passed' : 'failed'}`}>
      <h2>{passed ? '악마의 비밀번호 해독 성공' : '악마의 비밀번호 해독 실패'}</h2>
      <DevilSays mood={passed ? 'shock' : 'laugh'}>
        {passed
          ? `${rows.length}번 만에 맞혔다고요? 흥, 그 비밀번호 이제 제 것이기도 해요.`
          : '푸하하! 비밀번호도 못 맞히면서 가입을 하겠다고요?'}
      </DevilSays>
      <p className="answer">
        정답: <code>{[...result.answer].map(displayKey).join('')}</code>
      </p>
      <Grid rows={rows} input="" length={length} maxGuesses={rows.length} />
      <div className="result-buttons">
        {passed ? (
          <button type="button" className="submit" onClick={onPass}>비밀번호 정하러 가기</button>
        ) : (
          <button type="button" className="submit" onClick={onRestart}>새 문제로 다시 도전</button>
        )}
      </div>
    </section>
  )
}
