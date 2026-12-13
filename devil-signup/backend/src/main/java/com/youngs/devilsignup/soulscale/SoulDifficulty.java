package com.youngs.devilsignup.soulscale;

/** 슬라이더 방해는 화면에서만 하므로 여기에는 없다. */
public enum SoulDifficulty {
    EASY(3, 3, 1),
    NORMAL(4, 3, 2),
    HARD(5, 4, 2);

    private final int pieces;
    private final int maxWeighings;
    private final int minPiecesOnScale;

    SoulDifficulty(int pieces, int maxWeighings, int minPiecesOnScale) {
        this.pieces = pieces;
        this.maxWeighings = maxWeighings;
        this.minPiecesOnScale = minPiecesOnScale;
    }

    public int pieces() {
        return pieces;
    }

    public int maxWeighings() {
        return maxWeighings;
    }

    /** 저울에 한 번에 올려야 하는 최소 조각 수. 보통부터 2개라서 하나씩 재는 쉬운 길이 막힌다. */
    public int minPiecesOnScale() {
        return minPiecesOnScale;
    }
}
