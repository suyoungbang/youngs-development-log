package com.youngs.devilsignup.poker;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 메모리 포커 한 판. 외워야 하는 카드 16장과, 뒤집힌 뒤에 나오는 공개 카드 3장.
 */
public record Board(List<Card> cards, List<Card> publicCards) {

    public static final int CARD_COUNT = 16;
    public static final int PUBLIC_CARD_COUNT = 3;

    public Board {
        cards = List.copyOf(cards);
        publicCards = List.copyOf(publicCards);
        if (cards.size() != CARD_COUNT) {
            throw new IllegalArgumentException("판의 카드는 " + CARD_COUNT + "장이어야 합니다: " + cards.size() + "장");
        }
        if (publicCards.size() != PUBLIC_CARD_COUNT) {
            throw new IllegalArgumentException(
                    "공개 카드는 " + PUBLIC_CARD_COUNT + "장이어야 합니다: " + publicCards.size() + "장");
        }
        Set<Card> all = new HashSet<>(cards);
        all.addAll(publicCards);
        if (all.size() != CARD_COUNT + PUBLIC_CARD_COUNT) {
            throw new IllegalArgumentException("판과 공개 카드에 같은 카드가 있습니다");
        }
    }

    /** 공개 카드 3장에 판의 두 위치(0~15) 카드를 더한 5장. */
    public List<Card> hand(int firstPosition, int secondPosition) {
        if (!isOnBoard(firstPosition) || !isOnBoard(secondPosition)) {
            throw new IllegalArgumentException(
                    "위치는 0부터 " + (CARD_COUNT - 1) + "까지입니다: " + firstPosition + ", " + secondPosition);
        }
        if (firstPosition == secondPosition) {
            throw new IllegalArgumentException("서로 다른 두 자리를 골라야 합니다: " + firstPosition);
        }
        List<Card> hand = new ArrayList<>(publicCards);
        hand.add(cards.get(firstPosition));
        hand.add(cards.get(secondPosition));
        return hand;
    }

    /** 판에서 2장을 골라 공개 카드 3장과 합쳤을 때, target 이상인 조합이 하나라도 있는지. */
    public boolean canMake(HandRank target) {
        for (int i = 0; i < cards.size(); i++) {
            for (int j = i + 1; j < cards.size(); j++) {
                if (HandEvaluator.evaluate(hand(i, j)).compareTo(target) >= 0) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean isOnBoard(int position) {
        return position >= 0 && position < CARD_COUNT;
    }
}
