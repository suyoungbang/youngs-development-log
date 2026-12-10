package com.youngs.devilsignup.soulscale;

import java.util.List;

/** 무게 제출 한 번의 결과. correct는 조각마다 맞았는지 */
public record SoulSubmission(int submissionNumber, List<Boolean> correct) {
}
