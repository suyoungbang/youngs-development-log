package com.youngs.devilsignup.soulscale;

/** 무게는 보내지 않는다. 조각 수, 합(21g), 저울 규칙만 알려준다. */
public record StartSoulScaleResponse(
        Long gameId,
        SoulDifficulty difficulty,
        int pieces,
        int totalWeight,
        int maxWeighings,
        int minPiecesOnScale,
        int maxSubmissions) {

    public static StartSoulScaleResponse from(SoulScaleGame game) {
        SoulDifficulty difficulty = game.getDifficulty();
        return new StartSoulScaleResponse(
                game.getId(),
                difficulty,
                difficulty.pieces(),
                SoulScaleGame.TOTAL_WEIGHT,
                difficulty.maxWeighings(),
                difficulty.minPiecesOnScale(),
                SoulScaleGame.MAX_SUBMISSIONS);
    }
}
