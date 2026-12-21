import './Devil.css'

const INK = '#3B0A1A'

const eyeDots = (
  <>
    <circle cx="60" cy="88" r="8" fill={INK} />
    <circle cx="100" cy="88" r="8" fill={INK} />
    <circle cx="63" cy="85" r="3" fill="#fff" />
    <circle cx="103" cy="85" r="3" fill="#fff" />
  </>
)

function Line({ d }) {
  return <path d={d} fill="none" stroke={INK} strokeWidth="5" strokeLinecap="round" strokeLinejoin="round" />
}

function Drop({ x, y }) {
  return <path d={`M${x} ${y} Q${x + 10} ${y + 16} ${x} ${y + 20} Q${x - 10} ${y + 16} ${x} ${y} Z`} fill="#8FD3FF" />
}

/**
 * 상황별 표정. 플레이어가 잘할수록 악마가 무너진다.
 * hello(시작) → hurry(외울 때 재촉) → laugh(틀렸을 때) / shock(맞혔을 때) → defeat(가입 완료)
 */
const FACES = {
  hello: {
    label: '웃는',
    face: (
      <>
        {eyeDots}
        <Line d="M60 110 Q80 126 100 110" />
        <path d="M66 113 L71 124 L77 115 Z" fill="#fff" />
      </>
    ),
  },
  hurry: {
    label: '재촉하는',
    face: (
      <>
        {eyeDots}
        <Line d="M48 70 L68 77 M112 70 L92 77" />
        <ellipse cx="80" cy="117" rx="11" ry="9" fill={INK} />
        <ellipse cx="80" cy="121" rx="6" ry="4" fill="#FF9DB0" />
      </>
    ),
  },
  laugh: {
    label: '비웃는',
    face: (
      <>
        <Line d="M50 90 Q60 76 70 90 M90 90 Q100 76 110 90" />
        <path d="M58 106 H102 Q98 132 80 132 Q62 132 58 106 Z" fill={INK} />
        <path d="M64 106 L69 117 L75 106 Z M85 106 L91 117 L96 106 Z" fill="#fff" />
      </>
    ),
  },
  shock: {
    label: '당황한',
    face: (
      <>
        <circle cx="60" cy="86" r="14" fill="#fff" />
        <circle cx="100" cy="86" r="14" fill="#fff" />
        <circle cx="60" cy="87" r="5" fill={INK} />
        <circle cx="100" cy="87" r="5" fill={INK} />
        <ellipse cx="80" cy="119" rx="7" ry="9" fill={INK} />
        <Drop x={124} y={58} />
      </>
    ),
  },
  defeat: {
    label: '우는',
    face: (
      <>
        <Line d="M50 80 L68 88 L50 96 M110 80 L92 88 L110 96" />
        <Line d="M62 118 Q71 108 80 118 T98 118" />
        <Drop x={46} y={100} />
      </>
    ),
  },
}

/** 악마 캐릭터. 이미지 파일 대신 SVG로 그려서 표정을 쉽게 바꾼다. */
export default function Devil({ mood = 'hello' }) {
  const { label, face } = FACES[mood]
  return (
    <svg className="devil" viewBox="0 0 160 170" role="img" aria-label={`${label} 악마`}>
      <path d="M124 132 Q156 136 148 104" fill="none" stroke="#B92F4C" strokeWidth="6" strokeLinecap="round" />
      <path d="M148 88 L160 108 L137 107 Z" fill="#B92F4C" />
      <path
        d="M32 92 Q4 70 6 98 Q14 96 16 108 Q24 104 34 114 Z M128 92 Q156 66 154 84 Q146 88 144 100 Q136 100 126 112 Z"
        fill="#8E2745"
      />
      <path d="M42 56 Q26 36 36 14 Q44 34 64 42 Z M118 56 Q134 36 124 14 Q116 34 96 42 Z" fill="#FFD166" />
      <ellipse cx="62" cy="152" rx="15" ry="9" fill="#B92F4C" />
      <ellipse cx="98" cy="152" rx="15" ry="9" fill="#B92F4C" />
      <circle cx="80" cy="96" r="54" fill="#F0506E" />
      <ellipse cx="44" cy="108" rx="10" ry="6" fill="#FF9DB0" />
      <ellipse cx="116" cy="108" rx="10" ry="6" fill="#FF9DB0" />
      {face}
    </svg>
  )
}

/** 악마가 말풍선으로 말한다. compact는 게임 도중처럼 자리가 좁을 때 쓴다. */
export function DevilSays({ mood = 'hello', compact = false, children }) {
  return (
    <div className={`devil-says ${compact ? 'compact' : ''}`}>
      <Devil mood={mood} />
      <p className="devil-bubble">{children}</p>
    </div>
  )
}
