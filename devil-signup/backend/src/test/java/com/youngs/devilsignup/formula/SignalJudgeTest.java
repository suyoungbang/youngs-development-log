package com.youngs.devilsignup.formula;

import static com.youngs.devilsignup.formula.Signal.GRAY;
import static com.youngs.devilsignup.formula.Signal.GREEN;
import static com.youngs.devilsignup.formula.Signal.YELLOW;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class SignalJudgeTest {

    @Test
    void 정답과_같으면_모두_초록() {
        assertThat(SignalJudge.judge("3*4=12", "3*4=12"))
                .containsExactly(GREEN, GREEN, GREEN, GREEN, GREEN, GREEN);
    }

    @Test
    void 있는데_자리가_틀리면_노랑_없으면_회색() {
        assertThat(SignalJudge.judge("3*4=12", "4*3=12"))
                .containsExactly(YELLOW, GREEN, YELLOW, GREEN, GREEN, GREEN);
    }

    @Test
    void 같은_글자가_정답보다_많으면_남는_만큼은_회색() {
        // 정답에 2는 하나뿐이다. 앞의 2가 노랑을 가져가서 뒤의 2는 회색이다.
        assertThat(SignalJudge.judge("3*4=12", "12/2=6"))
                .containsExactly(YELLOW, YELLOW, GRAY, GRAY, YELLOW, GRAY);
    }

    @Test
    void 초록을_먼저_매기고_남은_개수로_노랑을_매긴다() {
        // 정답의 1은 하나이고 맨 끝 자리에서 초록이 된다. 그래서 앞의 1은 노랑이 될 수 없다.
        assertThat(SignalJudge.judge("3+9=12", "1+9=10"))
                .containsExactly(GRAY, GREEN, GREEN, GREEN, GREEN, GRAY);
    }

    @Test
    void 길이가_다르면_판정할_수_없다() {
        assertThatThrownBy(() -> SignalJudge.judge("2+3=5", "3*4=12"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
