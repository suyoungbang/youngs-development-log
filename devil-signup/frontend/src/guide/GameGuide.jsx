import { DevilSays } from '../devil/Devil'
import './GameGuide.css'

/** 게임 시작 전에 보여주는 설명. 모든 라운드가 같은 순서(악마의 한마디 → 게임 방법 → 예시)로 설명한다. */
export default function GameGuide({ title, story, steps, example }) {
  return (
    <div className="guide">
      <h2>{title}</h2>
      <DevilSays mood="hello">{story}</DevilSays>
      <h3>게임 방법</h3>
      <ol className="guide-steps">
        {steps.map((step, index) => (
          <li key={index}>{step}</li>
        ))}
      </ol>
      <h3>예를 들면</h3>
      <div className="guide-example">{example}</div>
    </div>
  )
}

/** 난이도 버튼. 누르면 바로 게임이 시작되므로 그 사실을 먼저 알려준다. */
export function DifficultyPicker({ difficulties, onSelect, loading }) {
  return (
    <>
      <h3 className="guide-heading">난이도를 고르면 바로 시작합니다</h3>
      <div className="difficulty-list">
        {difficulties.map((d) => (
          <button key={d.value} type="button" className="difficulty" onClick={() => onSelect(d.value)} disabled={loading}>
            <strong>
              {d.name}
              {d.value === 'EASY' && <em className="guide-badge">처음이면 추천</em>}
            </strong>
            <span>{d.description}</span>
          </button>
        ))}
      </div>
    </>
  )
}
