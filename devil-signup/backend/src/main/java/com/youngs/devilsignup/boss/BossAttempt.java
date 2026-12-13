package com.youngs.devilsignup.boss;

/** 카드 3장을 고른 결과. 어떤 숫자였는지는 알려주지 않고 합만 알려준다. */
public record BossAttempt(int attemptNumber, int sum) {
}
