package com.youngs.devilsignup.memorypoker;

import com.youngs.devilsignup.poker.HandRank;

/** 쿠키 팝업 방해(어려움)는 화면에서만 하므로 여기에는 없다. */
public enum Difficulty {
    EASY(HandRank.ONE_PAIR, false),
    NORMAL(HandRank.TWO_PAIR, true),
    HARD(HandRank.TWO_PAIR, false);

    private final HandRank target;
    private final boolean previewsPublicCard;

    Difficulty(HandRank target, boolean previewsPublicCard) {
        this.target = target;
        this.previewsPublicCard = previewsPublicCard;
    }

    /** 통과 조건. 이 족보 이상이면 통과 */
    public HandRank target() {
        return target;
    }

    /** 외우는 동안 공개 카드 1장을 미리 보여주는지 */
    public boolean previewsPublicCard() {
        return previewsPublicCard;
    }
}
