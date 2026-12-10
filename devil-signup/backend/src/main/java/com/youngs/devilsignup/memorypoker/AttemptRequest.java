package com.youngs.devilsignup.memorypoker;

import java.util.List;

import com.youngs.devilsignup.poker.Board;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** 판에서 고른 두 자리(0~15). 같은 자리를 두 번 고르면 게임 규칙에서 막는다. */
public record AttemptRequest(
        @NotNull
        @Size(min = 2, max = 2)
        List<@NotNull @Min(0) @Max(Board.CARD_COUNT - 1) Integer> positions) {

    int firstPosition() {
        return positions.get(0);
    }

    int secondPosition() {
        return positions.get(1);
    }
}
