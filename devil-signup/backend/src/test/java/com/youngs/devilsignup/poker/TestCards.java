package com.youngs.devilsignup.poker;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/** 테스트에서 카드를 문자열로 짧게 쓰기 위한 도우미. */
final class TestCards {

    private static final List<String> RANK_SYMBOLS =
            List.of("2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K", "A");

    private static final Map<Character, Suit> SUITS =
            Map.of('S', Suit.SPADES, 'H', Suit.HEARTS, 'D', Suit.DIAMONDS, 'C', Suit.CLUBS);

    private TestCards() {
    }

    /** "AS 10H" 같은 문자열을 카드 목록으로 바꾼다. 마지막 글자가 무늬(S, H, D, C)다. */
    static List<Card> cards(String hand) {
        return Arrays.stream(hand.trim().split("\\s+"))
                .map(code -> new Card(
                        Rank.values()[RANK_SYMBOLS.indexOf(code.substring(0, code.length() - 1))],
                        SUITS.get(code.charAt(code.length() - 1))))
                .toList();
    }
}
