package com.youngs.devilsignup.formula;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record GuessRequest(@NotBlank @Size(max = 10) String guess) {
}
