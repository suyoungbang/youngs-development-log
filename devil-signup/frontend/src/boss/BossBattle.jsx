import { useState } from 'react'
import { completeSignup, nextBossGame } from '../api/bossApi'
import { FormulaPlay } from '../formula/FormulaSignal'
import { MemoryPokerPlay } from '../memoryPoker/MemoryPoker'
import { SoulScalePlay } from '../soulScale/SoulScale'
import { BOSS_STAGES, isLastStage, stageNumber } from './bossRules'
import './BossBattle.css'

/** 문제는 쉬움이지만 키패드는 누를 때마다 섞인다. */
const BOSS_KEYPAD_RULE = { shuffleOnPress: true, hideLabels: false }

/**
 * 보스(최종 가입). 앞의 세 게임을 쉬움 문제로 연속해서 이긴다.
 * 어떤 게임을 할 차례인지는 서버가 정한다. 지면 그 게임만 새 문제로 다시 한다.
 */
export default function BossBattle({ signupId, onCompleted }) {
  const [current, setCurrent] = useState(null)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState(null)

  async function run(action) {
    if (loading) return
    setLoading(true)
    setError(null)
    try {
      await action()
    } catch (e) {
      setError(e.message)
    } finally {
      setLoading(false)
    }
  }

  const loadNextGame = () => run(async () => setCurrent(await nextBossGame(signupId)))
  const finish = () => run(async () => onCompleted(await completeSignup(signupId)))

  if (!current) {
    return <Intro onStart={loadNextGame} loading={loading} error={error} />
  }

  const { stage, game } = current
  const last = isLastStage(stage)
  const play = {
    game,
    onPass: last ? finish : loadNextGame,
    onRestart: loadNextGame,
    nextLabel: last ? '가입 완료하기' : '다음 확인으로 넘어가기',
  }

  // key가 바뀌면 화면 상태를 처음부터 다시 만든다. 새 문제를 받았을 때 앞 문제의 기록이 남지 않게 한다.
  return (
    <>
      <StageBar stage={stage} />
      {stage === 'MEMORY_POKER' && <MemoryPokerPlay key={game.gameId} {...play} cookiePopup />}
      {stage === 'FORMULA' && <FormulaPlay key={game.gameId} {...play} rule={BOSS_KEYPAD_RULE} />}
      {stage === 'SOUL_SCALE' && <SoulScalePlay key={game.gameId} {...play} sliderDifficulty="NORMAL" />}
      {error && <p className="error">{error}</p>}
    </>
  )
}

function Intro({ onStart, loading, error }) {
  return (
    <section className="panel boss-intro">
      <h2>👹 최종 가입</h2>
      <p>
        악마: &quot;거의 다 됐습니다. 보안을 위해 <b>처음부터 전부 다시</b> 확인하겠습니다.&quot;
      </p>
      <ol>
        {BOSS_STAGES.map((s) => (
          <li key={s.value}>{s.name}</li>
        ))}
      </ol>
      <p className="boss-rule">
        문제는 모두 쉬움이지만 쿠키 팝업, 섞이는 키패드, 미끄러지는 슬라이더가 모두 나옵니다.
        실패하면 그 게임만 새 문제로 다시 하면 됩니다.
      </p>
      <button type="button" className="submit" onClick={onStart} disabled={loading}>
        {loading ? '악마를 부르는 중...' : '보스에 도전하기'}
      </button>
      {error && <p className="error">{error}</p>}
    </section>
  )
}

function StageBar({ stage }) {
  const now = stageNumber(stage)
  return (
    <ol className="boss-stages">
      {BOSS_STAGES.map((s, index) => (
        <li key={s.value} className={index + 1 === now ? 'current' : index + 1 < now ? 'done' : ''}>
          {index + 1 < now ? '✅' : '👹'} {s.name}
        </li>
      ))}
    </ol>
  )
}
