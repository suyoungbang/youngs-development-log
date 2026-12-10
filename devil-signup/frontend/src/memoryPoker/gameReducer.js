/**
 * 메모리 포커 화면의 진행 상태.
 * select(난이도 고르기) → loading → memorizing(외우기) → picking(고르기) ⇄ checking(채점 중) → passed | failed
 */
export const initialState = {
  phase: 'select',
  gameId: null,
  difficulty: null,
  target: null,
  cards: [],
  memorizeSeconds: 0,
  previewCard: null,
  publicCards: [],
  selected: [],
  opened: {},
  attempts: [],
  remainingAttempts: 0,
  error: null,
}

const PICK_COUNT = 2

export function gameReducer(state, action) {
  switch (action.type) {
    case 'start':
      return { ...initialState, phase: 'loading' }

    case 'started': {
      const { game } = action
      return {
        ...state,
        phase: 'memorizing',
        gameId: game.gameId,
        difficulty: game.difficulty,
        target: game.target,
        cards: game.cards,
        memorizeSeconds: game.memorizeSeconds,
        previewCard: game.previewCard,
        remainingAttempts: game.maxAttempts,
      }
    }

    case 'revealed':
      return { ...state, phase: 'picking', publicCards: action.publicCards }

    case 'toggle': {
      const { position } = action
      if (state.phase !== 'picking' || position in state.opened) {
        return state
      }
      if (state.selected.includes(position)) {
        return { ...state, selected: state.selected.filter((p) => p !== position) }
      }
      if (state.selected.length >= PICK_COUNT) {
        return state
      }
      return { ...state, selected: [...state.selected, position] }
    }

    case 'submit':
      return { ...state, phase: 'checking', error: null }

    case 'attempted': {
      const { result } = action
      const [first, second] = result.positions
      return {
        ...state,
        phase: nextPhase(result.status),
        selected: [],
        // 고른 카드는 앞면으로 남겨서 다음 기회에 참고할 수 있게 한다.
        opened: { ...state.opened, [first]: result.cards[0], [second]: result.cards[1] },
        attempts: [...state.attempts, result],
        remainingAttempts: result.remainingAttempts,
      }
    }

    case 'error':
      return {
        ...state,
        error: action.message,
        phase: state.phase === 'checking' ? 'picking' : state.phase,
      }

    case 'reset':
      return initialState

    default:
      return state
  }
}

function nextPhase(status) {
  if (status === 'PASSED') return 'passed'
  if (status === 'FAILED') return 'failed'
  return 'picking'
}
