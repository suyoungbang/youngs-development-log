package com.youngs.devilsignup.memorypoker;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.youngs.devilsignup.poker.Card;

class CardListConverterTest {

    private final CardListConverter converter = new CardListConverter();

    @Test
    void 카드_목록을_쉼표로_이은_문자열로_바꾸고_되돌린다() {
        List<Card> cards = List.of(Card.fromCode("AS"), Card.fromCode("10H"), Card.fromCode("QD"));

        assertThat(converter.convertToDatabaseColumn(cards)).isEqualTo("AS,10H,QD");
        assertThat(converter.convertToEntityAttribute("AS,10H,QD")).isEqualTo(cards);
    }
}
