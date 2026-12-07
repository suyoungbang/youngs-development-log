package com.youngs.devilsignup.poker;

import static java.util.stream.Collectors.counting;
import static java.util.stream.Collectors.groupingBy;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;

public final class HandEvaluator {

    private static final List<Integer> LOW_ACE_STRAIGHT = List.of(2, 3, 4, 5, 14);

    private HandEvaluator() {
    }

    /** 카드 5장의 족보를 판정한다. 같은 족보끼리의 세기는 비교하지 않는다. */
    public static HandRank evaluate(List<Card> cards) {
        if (cards.size() != 5) {
            throw new IllegalArgumentException("카드는 5장이어야 합니다: " + cards.size() + "장");
        }
        if (new HashSet<>(cards).size() != 5) {
            throw new IllegalArgumentException("같은 카드가 두 장 이상 있습니다: " + cards);
        }

        boolean flush = cards.stream().map(Card::suit).distinct().count() == 1;
        boolean straight = isStraight(cards);
        List<Long> counts = cards.stream()
                .collect(groupingBy(Card::rank, counting()))
                .values().stream()
                .sorted(Comparator.reverseOrder())
                .toList();

        if (straight && flush) return HandRank.STRAIGHT_FLUSH;
        if (counts.get(0) == 4) return HandRank.FOUR_OF_A_KIND;
        if (counts.get(0) == 3 && counts.get(1) == 2) return HandRank.FULL_HOUSE;
        if (flush) return HandRank.FLUSH;
        if (straight) return HandRank.STRAIGHT;
        if (counts.get(0) == 3) return HandRank.THREE_OF_A_KIND;
        if (counts.get(0) == 2 && counts.get(1) == 2) return HandRank.TWO_PAIR;
        if (counts.get(0) == 2) return HandRank.ONE_PAIR;
        return HandRank.HIGH_CARD;
    }

    /** 숫자 5개가 연속이면 스트레이트다. A는 A-2-3-4-5에서만 1로 친다. */
    private static boolean isStraight(List<Card> cards) {
        List<Integer> values = cards.stream()
                .map(card -> card.rank().value())
                .distinct()
                .sorted()
                .toList();
        if (values.size() != 5) {
            return false;
        }
        return values.get(4) - values.get(0) == 4 || values.equals(LOW_ACE_STRAIGHT);
    }
}
