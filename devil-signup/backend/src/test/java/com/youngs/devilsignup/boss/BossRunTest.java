package com.youngs.devilsignup.boss;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import com.youngs.devilsignup.common.GameStateException;

class BossRunTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 13, 10, 0);

    private final BossRun run = new BossRun(1L, NOW);

    @Test
    void 보스는_메모리_포커부터_시작한다() {
        assertThat(run.getStage()).isEqualTo(BossStage.MEMORY_POKER);
        assertThat(run.getCurrentGameId()).isNull();
        assertThat(run.getStartedAt()).isEqualTo(NOW);
    }

    @Test
    void 메모리_포커_수식_신호등_저울_순서로_넘어간다() {
        run.advance();
        assertThat(run.getStage()).isEqualTo(BossStage.FORMULA);

        run.advance();
        assertThat(run.getStage()).isEqualTo(BossStage.SOUL_SCALE);
    }

    @Test
    void 다음_게임으로_넘어가면_새_게임을_받아야_한다() {
        run.assignGame(10L);
        assertThat(run.getCurrentGameId()).isEqualTo(10L);

        run.advance();

        assertThat(run.getCurrentGameId()).isNull();
    }

    @Test
    void 실패하면_같은_단계에서_새_게임으로_바꾼다() {
        run.advance();
        run.assignGame(20L);

        run.assignGame(21L);

        assertThat(run.getStage()).isEqualTo(BossStage.FORMULA);
        assertThat(run.getCurrentGameId()).isEqualTo(21L);
    }

    @Test
    void 마지막_저울_다음은_없다() {
        run.advance();
        run.advance();

        assertThatThrownBy(run::advance)
                .isInstanceOf(GameStateException.class)
                .hasMessage("보스를 이미 이겼습니다");
    }
}
