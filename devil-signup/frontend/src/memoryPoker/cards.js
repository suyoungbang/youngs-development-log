const RANK_SYMBOLS = {
  TWO: '2', THREE: '3', FOUR: '4', FIVE: '5', SIX: '6', SEVEN: '7', EIGHT: '8',
  NINE: '9', TEN: '10', JACK: 'J', QUEEN: 'Q', KING: 'K', ACE: 'A',
}

const SUIT_SYMBOLS = { SPADES: '♠', HEARTS: '♥', DIAMONDS: '♦', CLUBS: '♣' }

const HAND_RANK_LABELS = {
  HIGH_CARD: '하이카드',
  ONE_PAIR: '원페어',
  TWO_PAIR: '투페어',
  THREE_OF_A_KIND: '트리플',
  STRAIGHT: '스트레이트',
  FLUSH: '플러시',
  FULL_HOUSE: '풀하우스',
  FOUR_OF_A_KIND: '포카드',
  STRAIGHT_FLUSH: '스트레이트 플러시',
}

export function cardLabel(card) {
  return RANK_SYMBOLS[card.rank] + SUIT_SYMBOLS[card.suit]
}

export function isRed(card) {
  return card.suit === 'HEARTS' || card.suit === 'DIAMONDS'
}

export function handRankLabel(handRank) {
  return HAND_RANK_LABELS[handRank]
}
