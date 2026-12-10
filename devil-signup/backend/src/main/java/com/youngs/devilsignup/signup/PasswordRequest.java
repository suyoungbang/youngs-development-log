package com.youngs.devilsignup.signup;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PasswordRequest(@NotNull Long formulaGameId, @NotBlank String password) {
}
