package com.youngs.devilsignup.soulscale;

import java.util.List;

/** 저울을 한 번 쓴 결과 */
public record SoulWeighing(int weighingNumber, List<Integer> pieces, int total) {
}
