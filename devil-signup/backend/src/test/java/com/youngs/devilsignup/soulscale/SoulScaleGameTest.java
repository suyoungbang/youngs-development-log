package com.youngs.devilsignup.soulscale;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.youngs.devilsignup.common.GameStateException;

class SoulScaleGameTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 11, 10, 0);

    /** 보통: 조각 4개(A=8, B=4, C=6, D=3), 저울 3번, 2개 이상 올리기 */
    private final SoulScaleGame normal = new SoulScaleGame(SoulDifficulty.NORMAL, List.of(8, 4, 6, 3), NOW);

    @Test
    void 처음에는_저울_3번과_제출_2번이_남아_있다() {
        assertThat(normal.getStatus()).isEqualTo(SoulScaleStatus.PLAYING);
        assertThat(normal.getPieceCount()).isEqualTo(4);
        assertThat(normal.getRemainingWeighings()).isEqualTo(3);
        assertThat(normal.getRemainingSubmissions()).isEqualTo(2);
    }

    @Test
    void 저울에_올린_조각들의_무게_합을_알려준다() {
        SoulWeighing weighing = normal.weigh(List.of(0, 1));

        assertThat(weighing.weighingNumber()).isEqualTo(1);
        assertThat(weighing.pieces()).containsExactly(0, 1);
        assertThat(weighing.total()).isEqualTo(12);
        assertThat(normal.getRemainingWeighings()).isEqualTo(2);
    }

    @Test
    void 보통부터는_조각을_2개_이상_올려야_한다() {
        assertThatThrownBy(() -> normal.weigh(List.of(0)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("저울에 조각을 2개 이상 올려야 합니다");
        assertThat(normal.getRemainingWeighings()).isEqualTo(3);
    }

    @Test
    void 쉬움은_하나씩_올려도_된다() {
        SoulScaleGame easy = new SoulScaleGame(SoulDifficulty.EASY, List.of(5, 7, 9), NOW);

        assertThat(easy.weigh(List.of(2)).total()).isEqualTo(9);
    }

    @Test
    void 없는_조각이나_같은_조각을_두_번_올릴_수_없다() {
        assertThatThrownBy(() -> normal.weigh(List.of(0, 4)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("없는 조각입니다");
        assertThatThrownBy(() -> normal.weigh(List.of(1, 1)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("같은 조각을 두 번 올릴 수 없습니다");
    }

    @Test
    void 저울을_다_쓰면_더_잴_수_없다() {
        normal.weigh(List.of(0, 1));
        normal.weigh(List.of(0, 2));
        normal.weigh(List.of(0, 3));

        assertThatThrownBy(() -> normal.weigh(List.of(1, 2)))
                .isInstanceOf(GameStateException.class)
                .hasMessage("저울을 더 쓸 수 없습니다");
    }

    @Test
    void 무게가_모두_맞으면_통과한다() {
        SoulSubmission submission = normal.submit(List.of(8, 4, 6, 3));

        assertThat(submission.submissionNumber()).isEqualTo(1);
        assertThat(submission.correct()).containsExactly(true, true, true, true);
        assertThat(normal.getStatus()).isEqualTo(SoulScaleStatus.PASSED);
    }

    @Test
    void 틀리면_조각마다_맞음과_틀림을_알려준다() {
        SoulSubmission submission = normal.submit(List.of(8, 6, 4, 3));

        assertThat(submission.correct()).containsExactly(true, false, false, true);
        assertThat(normal.getStatus()).isEqualTo(SoulScaleStatus.PLAYING);
        assertThat(normal.getRemainingSubmissions()).isEqualTo(1);
    }

    @Test
    void 두_번_틀리면_실패하고_정답을_알려준다() {
        normal.submit(List.of(8, 6, 4, 3));
        assertThat(normal.getRevealedWeights()).isNull();

        normal.submit(List.of(7, 5, 6, 3));

        assertThat(normal.getStatus()).isEqualTo(SoulScaleStatus.FAILED);
        assertThat(normal.getRevealedWeights()).containsExactly(8, 4, 6, 3);
    }

    @Test
    void 합이_21g이_아니면_기회를_쓰지_않는다() {
        assertThatThrownBy(() -> normal.submit(List.of(8, 4, 6, 4)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("무게의 합이 21g이 아닙니다. 지금 합은 22g입니다");
        assertThat(normal.getRemainingSubmissions()).isEqualTo(2);
    }

    @Test
    void 조각_수와_무게_범위가_맞아야_한다() {
        assertThatThrownBy(() -> normal.submit(List.of(8, 4, 9)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("조각 4개의 무게를 모두 입력해야 합니다");
        assertThatThrownBy(() -> normal.submit(List.of(10, 4, 4, 3)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("무게는 1~9g입니다");
    }

    @Test
    void 끝난_게임은_저울도_제출도_할_수_없다() {
        normal.submit(List.of(8, 4, 6, 3));

        assertThatThrownBy(() -> normal.weigh(List.of(0, 1)))
                .isInstanceOf(GameStateException.class)
                .hasMessage("이미 끝난 게임입니다");
        assertThatThrownBy(() -> normal.submit(List.of(8, 4, 6, 3)))
                .isInstanceOf(GameStateException.class)
                .hasMessage("이미 끝난 게임입니다");
    }
}
