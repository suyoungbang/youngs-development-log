package com.youngs.devilsignup.formula;

import java.util.List;

/** 추측 한 번의 결과 */
public record FormulaGuess(int guessNumber, String guess, List<Signal> signals) {
}
