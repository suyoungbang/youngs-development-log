package com.youngs.devilsignup.soulscale;

import java.util.List;

/** weights(정답)는 게임이 끝났을 때만 채워진다. */
public record SubmitResponse(
        int submissionNumber,
        List<Boolean> correct,
        int remainingSubmissions,
        SoulScaleStatus status,
        List<Integer> weights) {

    static SubmitResponse from(SoulScaleService.SubmitResult result) {
        SoulScaleGame game = result.game();
        return new SubmitResponse(
                result.submission().submissionNumber(),
                result.submission().correct(),
                game.getRemainingSubmissions(),
                game.getStatus(),
                game.getRevealedWeights());
    }
}
