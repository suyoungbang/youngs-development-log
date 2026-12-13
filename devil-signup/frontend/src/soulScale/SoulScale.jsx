import { useState } from 'react'
import { startSoulScale, submitWeights, weigh } from '../api/soulScaleApi'
import { clampWeight, pieceName, sumOf, weighingLabel } from './soulRules'
import WeightSlider from './WeightSlider'
import './SoulScale.css'

const DIFFICULTIES = [
  { value: 'EASY', name: '쉬움', description: '조각 3개, 저울 3번. 하나씩 올려도 된다' },
  { value: 'NORMAL', name: '보통', description: '조각 4개, 저울 3번. 2개 이상 올려야 한다. 슬라이더가 놓고 1초 뒤 미끄러진다' },
  { value: 'HARD', name: '어려움', description: '조각 5개, 저울 4번. 2개 이상 올려야 한다. 슬라이더가 놓자마자 튄다' },
]

export default function SoulScale({ onPass }) {
  const [game, setGame] = useState(null)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState(null)

  async function handleStart(difficulty) {
    setLoading(true)
    setError(null)
    try {
      setGame(await startSoulScale(difficulty))
    } catch (e) {
      setError(e.message)
    } finally {
      setLoading(false)
    }
  }

  if (!game) {
    return (
      <section className="panel">
        <h2>3단계: 결제 수단 등록</h2>
        <p>
          악마의 사이트는 영혼으로만 결제할 수 있습니다. 영혼 조각마다 무게(1~9g)를 재서 등록하세요.
          조각 무게를 모두 더하면 <b>21g</b>입니다. 저울에 조각을 올리면 올린 조각들의 무게 합을 알려줍니다.
        </p>
        <div className="difficulty-list">
          {DIFFICULTIES.map((d) => (
            <button key={d.value} type="button" className="difficulty" onClick={() => handleStart(d.value)} disabled={loading}>
              <strong>{d.name}</strong>
              <span>{d.description}</span>
            </button>
          ))}
        </div>
        {error && <p className="error">{error}</p>}
      </section>
    )
  }
  return (
    <SoulScalePlay
      key={game.gameId}
      game={game}
      sliderDifficulty={game.difficulty}
      nextLabel="영혼 등록하러 가기"
      onPass={() => onPass(game.gameId)}
      onRestart={() => setGame(null)}
    />
  )
}

/** 받은 게임 한 판을 진행한다. 슬라이더 방해는 문제 난이도와 따로 정할 수 있어서 보스에서도 쓴다. */
export function SoulScalePlay({ game, sliderDifficulty, nextLabel, onPass, onRestart }) {
  const { gameId, pieces, totalWeight, maxWeighings, minPiecesOnScale, maxSubmissions } = game
  const [onScale, setOnScale] = useState([])
  const [weighings, setWeighings] = useState([])
  const [weights, setWeights] = useState(() => Array(pieces).fill(Math.round(totalWeight / pieces)))
  const [lastCorrect, setLastCorrect] = useState(null)
  const [submissionsLeft, setSubmissionsLeft] = useState(maxSubmissions)
  const [busy, setBusy] = useState(false)
  const [message, setMessage] = useState(null)
  const [result, setResult] = useState(null)

  const weighingsLeft = maxWeighings - weighings.length

  function togglePiece(index) {
    setOnScale((current) =>
      current.includes(index) ? current.filter((i) => i !== index) : [...current, index].sort((a, b) => a - b),
    )
  }

  function updateWeight(index, update) {
    setWeights((current) => current.map((w, i) => (i === index ? clampWeight(update(w)) : w)))
  }

  async function handleWeigh() {
    setBusy(true)
    setMessage(null)
    try {
      const response = await weigh(gameId, onScale)
      setWeighings([...weighings, response])
      setOnScale([])
    } catch (e) {
      setMessage(e.message)
    } finally {
      setBusy(false)
    }
  }

  async function handleSubmit() {
    setBusy(true)
    setMessage(null)
    try {
      const response = await submitWeights(gameId, weights)
      setLastCorrect(response.correct)
      setSubmissionsLeft(response.remainingSubmissions)
      if (response.status !== 'PLAYING') setResult(response)
    } catch (e) {
      // 합이 21g이 아니면 기회를 쓰지 않는다.
      setMessage(e.message)
    } finally {
      setBusy(false)
    }
  }

  if (result) {
    return <Result result={result} weighings={weighings} nextLabel={nextLabel} onPass={onPass} onRestart={onRestart} />
  }

  const sum = sumOf(weights)

  return (
    <section className="panel">
      <div className="status-bar">
        <span>조각 {pieces}개, 합 <b>{totalWeight}g</b></span>
        <span>저울 <b>{weighingsLeft}</b>번 · 제출 <b>{submissionsLeft}</b>번 남음</span>
      </div>

      <h3 className="soul-heading">⚖️ 저울</h3>
      <div className="souls">
        {Array.from({ length: pieces }, (_, i) => (
          <button
            key={i}
            type="button"
            className={`soul ${onScale.includes(i) ? 'on-scale' : ''}`}
            onClick={() => togglePiece(i)}
            disabled={busy || weighingsLeft === 0}
          >
            <span className="soul-icon">👻</span>
            {pieceName(i)}
          </button>
        ))}
      </div>
      <p className="soul-hint">
        {minPiecesOnScale > 1 ? `조각을 ${minPiecesOnScale}개 이상 골라 올리세요.` : '조각을 골라 올리세요.'}
      </p>
      <button
        type="button"
        className="submit"
        onClick={handleWeigh}
        disabled={busy || weighingsLeft === 0 || onScale.length === 0}
      >
        {weighingsLeft === 0 ? '저울을 다 썼습니다' : `저울에 올리기 (${onScale.length}개)`}
      </button>
      <WeighingLog weighings={weighings} />

      <h3 className="soul-heading">📝 무게 등록</h3>
      {Array.from({ length: pieces }, (_, i) => (
        <WeightSlider
          key={i}
          name={pieceName(i)}
          value={weights[i]}
          difficulty={sliderDifficulty}
          onUpdate={(update) => updateWeight(i, update)}
          mark={lastCorrect ? (lastCorrect[i] ? '✅' : '❌') : ''}
          disabled={busy}
        />
      ))}
      <p className={`weight-sum ${sum === totalWeight ? 'ok' : ''}`}>
        지금 합: {sum}g / {totalWeight}g
      </p>
      {message && <p className="error formula-message">{message}</p>}
      <button type="button" className="submit" onClick={handleSubmit} disabled={busy}>
        이 무게로 영혼 등록하기
      </button>
    </section>
  )
}

function WeighingLog({ weighings }) {
  if (weighings.length === 0) return null
  return (
    <ul className="weighings">
      {weighings.map((w) => (
        <li key={w.weighingNumber}>
          {w.weighingNumber}번째: {weighingLabel(w.pieces)} = <b>{w.total}g</b>
        </li>
      ))}
    </ul>
  )
}

function Result({ result, weighings, nextLabel, onPass, onRestart }) {
  const passed = result.status === 'PASSED'
  return (
    <section className={`panel result ${passed ? 'passed' : 'failed'}`}>
      <h2>{passed ? '영혼 계량 완료' : '영혼 계량 실패'}</h2>
      <p>
        {passed
          ? '악마: "정확하군요. 21g, 딱 영혼 하나 무게입니다."'
          : '악마: "자기 영혼 무게도 모르면서 결제를 하겠다고요?"'}
      </p>
      <p className="answer">
        정답: {result.weights.map((w, i) => `${pieceName(i)} ${w}g`).join(', ')}
      </p>
      <WeighingLog weighings={weighings} />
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
