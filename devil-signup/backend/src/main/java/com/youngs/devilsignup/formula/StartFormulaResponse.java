package com.youngs.devilsignup.formula;

/** 정답은 보내지 않는다. 칸 수와 기회만 알려준다. */
public record StartFormulaResponse(Long gameId, FormulaDifficulty difficulty, int length, int maxGuesses) {

    public static StartFormulaResponse from(FormulaGame game) {
        return new StartFormulaResponse(game.getId(), game.getDifficulty(), game.getLength(), FormulaGame.MAX_GUESSES);
    }
}
