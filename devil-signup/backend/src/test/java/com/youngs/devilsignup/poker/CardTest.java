package com.youngs.devilsignup.poker;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class CardTest {

    @ParameterizedTest(name = "{0} {1} ↔ {2}")
    @CsvSource({
            "ACE,   SPADES,   AS",
            "TEN,   HEARTS,   10H",
            "QUEEN, DIAMONDS, QD",
            "TWO,   CLUBS,    2C",
    })
    void 카드를_짧은_코드로_바꾸고_되돌린다(Rank rank, Suit suit, String code) {
        Card card = new Card(rank, suit);

        assertThat(card.code()).isEqualTo(code);
        assertThat(Card.fromCode(code)).isEqualTo(card);
    }

    @Test
    void 카드_52장_모두_코드가_다르고_되돌리면_같은_카드다() {
        List<Card> deck = Arrays.stream(Rank.values())
                .flatMap(rank -> Arrays.stream(Suit.values()).map(suit -> new Card(rank, suit)))
                .toList();

        assertThat(deck).extracting(Card::code).doesNotHaveDuplicates();
        assertThat(deck).allSatisfy(card -> assertThat(Card.fromCode(card.code())).isEqualTo(card));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "A", "1S", "AX", "11H", "as"})
    void 없는_카드_코드면_에러(String code) {
        assertThatThrownBy(() -> Card.fromCode(code))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
