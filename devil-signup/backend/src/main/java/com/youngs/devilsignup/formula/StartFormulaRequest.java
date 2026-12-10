package com.youngs.devilsignup.formula;

import jakarta.validation.constraints.NotNull;

public record StartFormulaRequest(@NotNull FormulaDifficulty difficulty) {
}
