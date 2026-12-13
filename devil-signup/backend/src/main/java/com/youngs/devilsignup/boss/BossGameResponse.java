package com.youngs.devilsignup.boss;

/** game은 stage에 따라 모양이 다르다. 각 게임의 시작 API 응답과 똑같아서 화면이 게임을 그대로 다시 쓸 수 있다. */
public record BossGameResponse(BossStage stage, Object game) {
}
