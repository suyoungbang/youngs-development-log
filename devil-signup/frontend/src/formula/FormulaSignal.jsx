import { useEffect, useState } from 'react'
import { guessFormula, startFormula } from '../api/formulaApi'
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
      setGame(await startFormula(difficulty))
    } catch (e) {
      setError(e.message)
    } finally {
      setLoading(false)
    }
  }

  if (!game) {
    return <DifficultySelect onSelect={handleStart} loading={loading} error={error} />
  }
  return (
    <FormulaPlay
      key={game.gameId}
      game={game}
      rule={DIFFICULTIES.find((d) => d.value === game.difficulty)}
      nextLabel="비밀번호 정하러 가기"
      onPass={() => onPass(game.gameId)}
      onRestart={() => setGame(null)}
    />
  )
}

function DifficultySelect({ onSelect, loading, error }) {
  return (
    <section className="panel">
      <h2>2단계: 비밀번호 설정</h2>
      <p>
        비밀번호를 정하려면 먼저 악마의 비밀번호를 맞혀야 합니다. 악마의 비밀번호는 <b>참인 등식</b>입니다
        (예: <code>3×4=12</code>). 칸마다 신호등이 켜집니다. 기회는 6번입니다.
      </p>
      <ul className="signal-legend">
        <li><span className="cell GREEN">3</span> 자리까지 맞음</li>
        <li><span className="cell YELLOW">4</span> 있는데 자리가 틀림</li>
        <li><span className="cell GRAY">7</span> 없음</li>
      </ul>
      <div className="difficulty-list">
        {DIFFICULTIES.map((d) => (
          <button key={d.value} type="button" className="difficulty" onClick={() => onSelect(d.value)} disabled={loading}>
            <strong>{d.name}</strong>
            <span>{d.description}</span>
          </button>
        ))}
      </div>
      {error && <p className="error">{error}</p>}
    </section>
  )
}

/** 받은 게임 한 판을 진행한다. 키패드 방해(rule)는 문제 난이도와 따로 정할 수 있어서 보스에서도 쓴다. */
export function FormulaPlay({ game, rule, nextLabel, onPass, onRestart }) {
  const { gameId, length, maxGuesses } = game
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
    return <Result result={result} rows={rows} length={length} nextLabel={nextLabel} onPass={onPass} onRestart={onRestart} />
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

function Result({ result, rows, length, nextLabel, onPass, onRestart }) {
  const passed = result.status === 'PASSED'
  return (
    <section className={`panel result ${passed ? 'passed' : 'failed'}`}>
      <h2>{passed ? '악마의 비밀번호 해독 성공' : '악마의 비밀번호 해독 실패'}</h2>
      <p>
        {passed
          ? `${rows.length}번 만에 맞혔습니다. 악마: "그 비밀번호, 이제 제 것이기도 합니다."`
          : '악마: "비밀번호도 못 맞히면서 가입을 하겠다고요?"'}
      </p>
      <p className="answer">
        정답: <code>{[...result.answer].map(displayKey).join('')}</code>
      </p>
      <Grid rows={rows} input="" length={length} maxGuesses={rows.length} />
      <div className="result-buttons">
        {passed ? (
          <button type="button" className="submit" onClick={onPass}>{nextLabel}</button>
        ) : (
          <button type="button" className="submit" onClick={onRestart}>새 문제로 다시 도전</button>
        )}
      </div>
    </section>
  )
}
