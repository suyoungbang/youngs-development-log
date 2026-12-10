package com.youngs.devilsignup.soulscale;

import jakarta.validation.constraints.NotNull;

public record StartSoulScaleRequest(@NotNull SoulDifficulty difficulty) {
}
