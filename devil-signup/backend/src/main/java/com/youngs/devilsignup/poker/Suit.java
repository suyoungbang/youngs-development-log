package com.youngs.devilsignup.poker;

public enum Suit {
    SPADES('S'), HEARTS('H'), DIAMONDS('D'), CLUBS('C');

    private final char symbol;

    Suit(char symbol) {
        this.symbol = symbol;
    }

    /** 카드 코드에 쓰는 기호: S, H, D, C */
    public char symbol() {
        return symbol;
    }
}
