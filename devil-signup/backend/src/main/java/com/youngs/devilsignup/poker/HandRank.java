package com.youngs.devilsignup.poker;

/** 약한 족보부터 순서대로 둔다. 통과 조건은 compareTo로 비교한다. */
public enum HandRank {
    HIGH_CARD,
    ONE_PAIR,
    TWO_PAIR,
    THREE_OF_A_KIND,
    STRAIGHT,
    FLUSH,
    FULL_HOUSE,
    FOUR_OF_A_KIND,
    STRAIGHT_FLUSH
}
