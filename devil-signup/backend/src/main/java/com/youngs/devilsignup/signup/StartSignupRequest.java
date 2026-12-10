package com.youngs.devilsignup.signup;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record StartSignupRequest(@NotNull Long memoryPokerGameId, @NotBlank String username) {
}
