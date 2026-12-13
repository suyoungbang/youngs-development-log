package com.youngs.devilsignup.boss;

import java.time.LocalDateTime;

/** elapsedSeconds: 아이디를 열어 준 1단계 게임을 시작한 때부터 가입 완료까지 걸린 시간(초) */
public record CompleteSignupResponse(String username, LocalDateTime completedAt, long elapsedSeconds) {
}
