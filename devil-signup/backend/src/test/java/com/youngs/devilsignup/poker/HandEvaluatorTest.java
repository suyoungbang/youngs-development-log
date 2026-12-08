package com.youngs.devilsignup.poker;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class HandEvaluatorTest {

    @ParameterizedTest(name = "{0} → {1}")
    @CsvSource({
            "9H 10H JH QH KH, STRAIGHT_FLUSH",
            "7S 7H 7D 7C KS,  FOUR_OF_A_KIND",
            "7S 7H 7D KC KS,  FULL_HOUSE",
            "2D 5D 9D JD KD,  FLUSH",
            "5S 6H 7D 8C 9S,  STRAIGHT",
            "7S 7H 7D 3C KS,  THREE_OF_A_KIND",
            "7S 7H KD KC 3S,  TWO_PAIR",
            "7S 7H 3D 9C KS,  ONE_PAIR",
            "2S 5H 9D JC KS,  HIGH_CARD",
    })
    void 족보_9가지를_판정한다(String hand, HandRank expected) {
        assertThat(HandEvaluator.evaluate(cards(hand))).isEqualTo(expected);
    }

    @ParameterizedTest(name = "{0} → {1}")
    @CsvSource({
            "10S JH QD KC AS, STRAIGHT",
            "AS 2H 3D 4C 5S,  STRAIGHT",
            "AH 2H 3H 4H 5H,  STRAIGHT_FLUSH",
            "QS KH AD 2C 3S,  HIGH_CARD",
    })
    void A는_가장_높은_카드이자_A_2_3_4_5에서는_1이다(String hand, HandRank expected) {
        assertThat(HandEvaluator.evaluate(cards(hand))).isEqualTo(expected);
    }

    @Test
    void 카드가_5장이_아니면_에러() {
        assertThatThrownBy(() -> HandEvaluator.evaluate(cards("2S 5H 9D JC")))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> HandEvaluator.evaluate(cards("2S 5H 9D JC KS AS")))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void 같은_카드가_두_장이면_에러() {
        assertThatThrownBy(() -> HandEvaluator.evaluate(cards("7S 7S 3D 9C KS")))
                .isInstanceOf(IllegalArgumentException.class);
    }

    private static final List<String> RANK_SYMBOLS =
            List.of("2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K", "A");

    private static final Map<Character, Suit> SUITS =
            Map.of('S', Suit.SPADES, 'H', Suit.HEARTS, 'D', Suit.DIAMONDS, 'C', Suit.CLUBS);

    /** "AS 10H" 같은 문자열을 카드 목록으로 바꾼다. 마지막 글자가 무늬(S, H, D, C)다. */
    private static List<Card> cards(String hand) {
        return Arrays.stream(hand.trim().split("\\s+"))
                .map(code -> new Card(
                        Rank.values()[RANK_SYMBOLS.indexOf(code.substring(0, code.length() - 1))],
                        SUITS.get(code.charAt(code.length() - 1))))
                .toList();
    }
}
