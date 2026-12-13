package com.youngs.devilsignup.memorypoker;

import java.util.List;

import com.youngs.devilsignup.poker.Card;
import com.youngs.devilsignup.poker.HandRank;

/**
 * 게임 시작 응답. 외울 카드 16장만 주고 공개 카드 3장은 주지 않는다.
 * 보통 난이도만 공개 카드 1장을 미리 보여준다(previewCard).
 */
public record StartGameResponse(
        Long gameId,
        Difficulty difficulty,
        HandRank target,
        List<Card> cards,
        int memorizeSeconds,
        int maxAttempts,
        Card previewCard) {

    public static StartGameResponse from(MemoryPokerGame game) {
        return new StartGameResponse(
                game.getId(),
                game.getDifficulty(),
                game.getDifficulty().target(),
                game.getBoard().cards(),
                MemoryPokerGame.MEMORIZE_SECONDS,
                MemoryPokerGame.MAX_ATTEMPTS,
                game.getPreviewCard());
    }
}
