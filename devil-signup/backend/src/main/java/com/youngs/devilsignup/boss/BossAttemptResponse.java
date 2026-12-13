package com.youngs.devilsignup.boss;

public record BossAttemptResponse(int attemptNumber, int sum, int remainingAttempts, BossStatus status) {
}
