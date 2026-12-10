package com.youngs.devilsignup.memorypoker;

import java.util.List;

import com.youngs.devilsignup.poker.Card;

public record RevealResponse(List<Card> publicCards) {

    static RevealResponse from(MemoryPokerGame game) {
        return new RevealResponse(game.getBoard().publicCards());
    }
}
