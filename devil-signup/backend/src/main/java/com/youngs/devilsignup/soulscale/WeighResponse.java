package com.youngs.devilsignup.soulscale;

import java.util.List;

public record WeighResponse(int weighingNumber, List<Integer> pieces, int total, int remainingWeighings) {

    static WeighResponse from(SoulScaleService.WeighResult result) {
        SoulWeighing weighing = result.weighing();
        return new WeighResponse(weighing.weighingNumber(), weighing.pieces(), weighing.total(),
                result.game().getRemainingWeighings());
    }
}
