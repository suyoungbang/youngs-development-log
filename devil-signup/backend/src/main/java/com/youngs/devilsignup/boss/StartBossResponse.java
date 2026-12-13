package com.youngs.devilsignup.boss;

import java.util.List;

/** 외울 카드를 보여줘야 해서 cards를 보낸다. 외우는 시간이 지났는지와 합은 서버가 확인한다. */
public record StartBossResponse(
        Long gameId,
        List<Integer> cards,
        int memorizeSeconds,
        int pickCount,
        int target,
        int maxAttempts) {

    static StartBossResponse from(BossGame game) {
        return new StartBossResponse(game.getId(), game.getCards(), BossGame.MEMORIZE_SECONDS, BossGame.PICK_COUNT,
                BossGame.TARGET, BossGame.MAX_ATTEMPTS);
    }
}
