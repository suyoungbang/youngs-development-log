package com.youngs.devilsignup.formula;

import java.util.List;

/** answer는 게임이 끝났을 때만 채워진다. */
public record GuessResponse(
        int guessNumber,
        String guess,
        List<Signal> signals,
        int remainingGuesses,
        FormulaStatus status,
        String answer) {

    static GuessResponse from(FormulaService.GuessResult result) {
        FormulaGame game = result.game();
        FormulaGuess guess = result.guess();
        return new GuessResponse(
                guess.guessNumber(),
                guess.guess(),
                guess.signals(),
                game.getRemainingGuesses(),
                game.getStatus(),
                game.getRevealedAnswer());
    }
}
