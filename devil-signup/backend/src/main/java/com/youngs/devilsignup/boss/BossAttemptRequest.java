package com.youngs.devilsignup.boss;

import java.util.List;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record BossAttemptRequest(@NotNull @Size(max = BossGame.CARD_COUNT) List<@NotNull Integer> positions) {
}
