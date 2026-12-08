package com.youngs.devilsignup.poker;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static com.youngs.devilsignup.poker.TestCards.cards;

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
}
