package com.youngs.devilsignup.boss;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.youngs.devilsignup.common.GameStateException;

class BossGameTest {

    private static final LocalDateTime T0 = LocalDateTime.of(2026, 12, 13, 10, 0);
    private static final LocalDateTime AFTER_MEMORIZING = T0.plusSeconds(10);

    /** 0번 9, 1번 8, 2번 4 → 21 */
    private final BossGame game = new BossGame(1L, List.of(9, 8, 4, 1, 2, 3, 5, 6, 7), T0);

    @Test
    void 세_장의_합이_21이면_이긴다() {
        BossAttempt attempt = game.attempt(List.of(2, 0, 1), AFTER_MEMORIZING);

        assertThat(attempt.attemptNumber()).isEqualTo(1);
        assertThat(attempt.sum()).isEqualTo(21);
        assertThat(game.getStatus()).isEqualTo(BossStatus.PASSED);
    }

    @Test
    void 합이_21이_아니면_합을_알려주고_기회를_하나_쓴다() {
        BossAttempt attempt = game.attempt(List.of(0, 1, 3), AFTER_MEMORIZING);

        assertThat(attempt.sum()).isEqualTo(18);
        assertThat(game.getStatus()).isEqualTo(BossStatus.PLAYING);
        assertThat(game.getRemainingAttempts()).isEqualTo(2);
    }

    @Test
    void 세_번_틀리면_진다() {
        game.attempt(List.of(0, 1, 3), AFTER_MEMORIZING);
        game.attempt(List.of(0, 1, 4), AFTER_MEMORIZING);
        game.attempt(List.of(0, 1, 5), AFTER_MEMORIZING);

        assertThat(game.getStatus()).isEqualTo(BossStatus.FAILED);
        assertThatThrownBy(() -> game.attempt(List.of(0, 1, 2), AFTER_MEMORIZING))
                .isInstanceOf(GameStateException.class)
                .hasMessage("이미 끝난 게임입니다");
    }

    @Test
    void 외우는_시간에는_고를_수_없다() {
        assertThatThrownBy(() -> game.attempt(List.of(0, 1, 2), T0.plusSeconds(9)))
                .isInstanceOf(GameStateException.class)
                .hasMessage("아직 외우는 시간입니다");
        assertThat(game.getRemainingAttempts()).isEqualTo(3);
    }

    @Test
    void 서로_다른_카드_3장을_골라야_한다() {
        assertThatThrownBy(() -> game.attempt(List.of(0, 1), AFTER_MEMORIZING))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("카드를 3장 골라야 합니다");
        assertThatThrownBy(() -> game.attempt(List.of(0, 0, 1), AFTER_MEMORIZING))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("같은 카드를 두 번 고를 수 없습니다");
        assertThatThrownBy(() -> game.attempt(List.of(0, 1, 9), AFTER_MEMORIZING))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("없는 카드입니다");
        assertThat(game.getRemainingAttempts()).isEqualTo(3);
    }
}
