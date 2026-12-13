package com.youngs.devilsignup.soulscale;

import java.util.List;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SubmitRequest(@NotNull @Size(max = 5) List<@NotNull Integer> weights) {
}
