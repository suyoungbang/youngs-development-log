import { useState } from 'react'

/**
 * 어려움 난이도와 보스의 방해. 외우는 도중에 떠서 카드를 가린다.
 * 큰 버튼은 확인 창을 한 번 더 띄우고, 작은 링크는 바로 닫힌다. 어느 쪽이든 닫을 수는 있다.
 */
export default function CookiePopup({ onClose }) {
  const [confirming, setConfirming] = useState(false)

  if (confirming) {
    return (
      <div className="cookie-popup" role="dialog" aria-label="쿠키 확인">
        <p>🍪 정말 <b>모든</b> 쿠키를 허용할까요?</p>
        <p className="cookie-small">영혼 추적 쿠키, 악몽 맞춤 광고 쿠키가 포함됩니다.</p>
        <div className="cookie-buttons">
          <button type="button" className="cookie-accept" onClick={onClose}>네, 영혼까지 허용</button>
          <button type="button" className="cookie-accept" onClick={onClose}>아니요, 그래도 허용</button>
        </div>
      </div>
    )
  }

  return (
    <div className="cookie-popup" role="dialog" aria-label="쿠키 설정">
      <p>🍪 이 사이트는 더 나은 영혼 수집 경험을 위해 쿠키를 사용합니다.</p>
      <div className="cookie-buttons">
        <button type="button" className="cookie-accept" onClick={() => setConfirming(true)}>
          모든 쿠키 허용하고 계속하기
        </button>
      </div>
      <button type="button" className="cookie-reject" onClick={onClose}>필수 쿠키만</button>
    </div>
  )
}
