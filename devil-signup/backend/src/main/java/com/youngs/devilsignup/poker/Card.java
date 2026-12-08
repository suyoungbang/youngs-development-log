package com.youngs.devilsignup.poker;

import java.util.Arrays;
import java.util.Objects;

public record Card(Rank rank, Suit suit) {

    public Card {
        Objects.requireNonNull(rank, "rank");
        Objects.requireNonNull(suit, "suit");
    }

    /** "AS", "10H"처럼 숫자 기호 뒤에 무늬 기호를 붙인 코드 */
    public String code() {
        return rank.symbol() + suit.symbol();
    }

    public static Card fromCode(String code) {
        if (code.length() < 2) {
            throw new IllegalArgumentException("없는 카드 코드입니다: " + code);
        }
        String rankSymbol = code.substring(0, code.length() - 1);
        char suitSymbol = code.charAt(code.length() - 1);
        Rank rank = Arrays.stream(Rank.values())
                .filter(r -> r.symbol().equals(rankSymbol))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("없는 카드 코드입니다: " + code));
        Suit suit = Arrays.stream(Suit.values())
                .filter(s -> s.symbol() == suitSymbol)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("없는 카드 코드입니다: " + code));
        return new Card(rank, suit);
    }
}
