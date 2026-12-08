package com.youngs.devilsignup.poker;

import java.util.Arrays;
import java.util.List;

/** 테스트에서 카드를 문자열로 짧게 쓰기 위한 도우미. */
public final class TestCards {

    private TestCards() {
    }

    /** "AS 10H" 같은 문자열을 카드 목록으로 바꾼다. */
    public static List<Card> cards(String hand) {
        return Arrays.stream(hand.trim().split("\\s+")).map(Card::fromCode).toList();
    }
}
