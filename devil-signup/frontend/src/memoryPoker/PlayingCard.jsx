import { cardLabel, isRed } from './cards'

/** 카드 한 장. card가 없으면 뒷면을 보여준다. */
export default function PlayingCard({ card, selected = false, onClick, disabled = false }) {
  const classes = ['playing-card']
  if (card) classes.push('face-up', isRed(card) ? 'red' : 'black')
  else classes.push('face-down')
  if (selected) classes.push('selected')

  return (
    <button type="button" className={classes.join(' ')} onClick={onClick} disabled={disabled}>
      {card ? cardLabel(card) : '😈'}
    </button>
  )
}
