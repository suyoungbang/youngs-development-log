package com.youngs.devilsignup.signup;

import jakarta.validation.constraints.NotNull;

/** agreed: "영혼을 결제 수단으로 등록합니다"에 동의했는지. 실제 결제 정보는 받지 않는다. */
public record SoulRequest(@NotNull Long soulScaleGameId, @NotNull Boolean agreed) {
}
