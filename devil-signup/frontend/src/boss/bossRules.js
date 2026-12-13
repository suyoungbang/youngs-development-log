/** 보스에서 이겨야 하는 게임. 값은 서버의 BossStage와 같다. */
export const BOSS_STAGES = [
  { value: 'MEMORY_POKER', name: '메모리 포커' },
  { value: 'FORMULA', name: '수식 신호등' },
  { value: 'SOUL_SCALE', name: '영혼 저울' },
]

/** 1부터 센 단계 번호 */
export function stageNumber(stage) {
  return BOSS_STAGES.findIndex((s) => s.value === stage) + 1
}

export function isLastStage(stage) {
  return stageNumber(stage) === BOSS_STAGES.length
}

/** 125 → "2분 5초". 0인 단위는 뺀다. */
export function formatElapsed(totalSeconds) {
  const parts = [
    [Math.floor(totalSeconds / 3600), '시간'],
    [Math.floor((totalSeconds % 3600) / 60), '분'],
    [totalSeconds % 60, '초'],
  ].filter(([value]) => value > 0)
  return parts.length === 0 ? '0초' : parts.map(([value, unit]) => value + unit).join(' ')
}
