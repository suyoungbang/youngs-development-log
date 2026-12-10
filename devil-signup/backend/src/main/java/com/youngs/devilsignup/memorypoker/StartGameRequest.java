package com.youngs.devilsignup.memorypoker;

import jakarta.validation.constraints.NotNull;

public record StartGameRequest(@NotNull Difficulty difficulty) {
}
