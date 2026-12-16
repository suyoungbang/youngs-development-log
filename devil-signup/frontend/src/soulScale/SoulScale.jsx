import { useState } from 'react'
import { startSoulScale, submitWeights, weigh } from '../api/soulScaleApi'
import { DevilSays } from '../devil/Devil'
import GameGuide, { DifficultyPicker } from '../guide/GameGuide'
import { clampWeight, pieceName, sumOf, weighingLabel } from './soulRules'
import WeightSlider from './WeightSlider'
import './SoulScale.css'

const DIFFICULTIES = [
  { value: 'EASY', name: '쉬움', description: '조각 3개, 저울 3번. 하나씩 올려도 된다' },
  { value: 'NORMAL', name: '보통', description: '조각 4개, 저울 3번. 2개 이상 올려야 한다. 슬라이더가 놓고 1초 뒤 미끄러진다' },
  { value: 'HARD', name: '어려움', description: '조각 5개, 저울 4번. 2개 이상 올려야 한다. 슬라이더가 놓자마자 튄다' },
]

const STEPS = [
  <>영혼은 조각 3~5개로 나뉘어 있습니다. 조각 하나는 1~9g이고, 같은 무게가 있을 수도 있습니다.</>,
  <>무게를 <b>모두 더하면 항상 21g</b>입니다. 가장 중요한 힌트입니다.</>,
  <>조각을 골라 저울에 올리면 <b>올린 조각들의 합</b>을 알려줍니다. 잴 수 있는 횟수가 정해져 있습니다.</>,
  <>조각마다 무게를 슬라이더로 맞춰 제출합니다. 슬라이더가 미끄러지면 작은 −/+ 버튼을 쓰세요.</>,
  <>제출 기회는 <b>2번</b>입니다. 틀리면 어느 조각이 틀렸는지 알려줍니다.</>,
]

const EXAMPLE = (
  <>
    <p>조각이 A, B, C 3개일 때 A와 B를 함께 올렸더니 <b>12g</b>이 나왔다면:</p>
    <p>전체가 21g이니까 C는 재지 않아도 21 − 12 = <b>9g</b>입니다.</p>
  </>
)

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
        <GameGuide
          title="3단계: 결제 수단 등록"
          story="저희 사이트는 영혼으로만 결제할 수 있어요. 영혼 조각의 무게부터 재 볼까요?"
          steps={STEPS}
          example={EXAMPLE}
        />
        <DifficultyPicker difficulties={DIFFICULTIES} onSelect={handleStart} loading={loading} />
        {error && <p className="error">{error}</p>}
      </section>
    )
  }
  return <Board key={game.gameId} game={game} onPass={() => onPass(game.gameId)} onRestart={() => setGame(null)} />
}

function Board({ game, onPass, onRestart }) {
  const { gameId, difficulty, pieces, totalWeight, maxWeighings, minPiecesOnScale, maxSubmissions } = game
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
    return <Result result={result} weighings={weighings} onPass={onPass} onRestart={onRestart} />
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
          difficulty={difficulty}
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

function Result({ result, weighings, onPass, onRestart }) {
  const passed = result.status === 'PASSED'
  return (
    <section className={`panel result ${passed ? 'passed' : 'failed'}`}>
      <h2>{passed ? '영혼 계량 완료' : '영혼 계량 실패'}</h2>
      <DevilSays mood={passed ? 'shock' : 'laugh'}>
        {passed
          ? '정, 정확하네요. 21g, 딱 영혼 하나 무게예요.'
          : '푸하하! 자기 영혼 무게도 모르면서 결제를 하겠다고요?'}
      </DevilSays>
      <p className="answer">
        정답: {result.weights.map((w, i) => `${pieceName(i)} ${w}g`).join(', ')}
      </p>
      <WeighingLog weighings={weighings} />
      <div className="result-buttons">
        {passed ? (
          <button type="button" className="submit" onClick={onPass}>영혼 등록하러 가기</button>
        ) : (
          <button type="button" className="submit" onClick={onRestart}>새 문제로 다시 도전</button>
        )}
      </div>
    </section>
  )
}
