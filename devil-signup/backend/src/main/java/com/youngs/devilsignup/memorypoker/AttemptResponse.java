package com.youngs.devilsignup.memorypoker;

import java.util.List;

import com.youngs.devilsignup.poker.Card;
import com.youngs.devilsignup.poker.HandRank;

/** 고른 결과. 고른 두 자리의 카드를 보여주고, 공개 카드와 합친 족보와 통과 여부를 알려준다. */
public record AttemptResponse(
        int attemptNumber,
        List<Integer> positions,
        List<Card> cards,
        HandRank handRank,
        boolean passed,
        int remainingAttempts,
        GameStatus status) {

    static AttemptResponse from(MemoryPokerAttempt attempt) {
        MemoryPokerGame game = attempt.getGame();
        List<Card> boardCards = game.getBoard().cards();
        return new AttemptResponse(
                attempt.getAttemptNumber(),
                List.of(attempt.getFirstPosition(), attempt.getSecondPosition()),
                List.of(boardCards.get(attempt.getFirstPosition()), boardCards.get(attempt.getSecondPosition())),
                attempt.getHandRank(),
                attempt.isPassed(),
                game.getRemainingAttempts(),
                game.getStatus());
    }
}
