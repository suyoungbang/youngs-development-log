package com.youngs.devilsignup.formula;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class EquationTest {

    @ParameterizedTest
    @ValueSource(strings = {"2+3=5", "3*4=12", "12/2=6", "9-9=0", "12+35=47", "2+3*4=14", "8-6/2=5"})
    void 참인_등식은_통과한다(String text) {
        assertThat(Equation.parse(text).text()).isEqualTo(text);
    }

    @Test
    void 곱셈과_나눗셈을_먼저_계산한다() {
        assertThat(Equation.parse("2+3*4=14").text()).isEqualTo("2+3*4=14");
        assertThatThrownBy(() -> Equation.parse("2+3*4=20"))
                .isInstanceOf(InvalidEquationException.class)
                .hasMessage("등식이 참이 아닙니다. 왼쪽은 14입니다");
    }

    @Test
    void 길이를_알려준다() {
        assertThat(Equation.parse("3*4=12").length()).isEqualTo(6);
    }

    @Test
    void 연산자_개수를_알려준다() {
        assertThat(Equation.parse("2+3=5").operatorCount()).isEqualTo(1);
        assertThat(Equation.parse("2+3*4=14").operatorCount()).isEqualTo(2);
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "2+3=6      | 등식이 참이 아닙니다. 왼쪽은 5입니다",
            "2+a=5      | 0~9, +, -, *, /, = 만 쓸 수 있습니다",
            "2+3        | 등호(=)는 하나여야 합니다",
            "2=2=2      | 등호(=)는 하나여야 합니다",
            "5=2+3      | 등호(=) 오른쪽은 숫자만 쓸 수 있습니다",
            "2+3=       | 등호(=) 오른쪽은 숫자만 쓸 수 있습니다",
            "12=12      | 등호(=) 왼쪽에 계산이 있어야 합니다",
            "+2+3=5     | 식의 모양이 올바르지 않습니다",
            "2++3=5     | 식의 모양이 올바르지 않습니다",
            "2+3+=5     | 식의 모양이 올바르지 않습니다",
            "05+1=6     | 0으로 시작하는 수는 쓸 수 없습니다",
            "5+1=06     | 0으로 시작하는 수는 쓸 수 없습니다",
            "5/0=0      | 0으로 나눌 수 없습니다",
            "7/2=3      | 나누어떨어지지 않는 나눗셈은 쓸 수 없습니다",
    })
    void 틀린_등식은_이유를_알려준다(String text, String message) {
        assertThatThrownBy(() -> Equation.parse(text))
                .isInstanceOf(InvalidEquationException.class)
                .hasMessage(message);
    }

    @Test
    void 숫자_0_하나는_쓸_수_있다() {
        assertThat(Equation.parse("0+5=5").text()).isEqualTo("0+5=5");
        assertThat(Equation.parse("5-5=0").text()).isEqualTo("5-5=0");
    }

    @Test
    void 빈_입력은_틀린_등식이다() {
        assertThatThrownBy(() -> Equation.parse(""))
                .isInstanceOf(InvalidEquationException.class);
        assertThatThrownBy(() -> Equation.parse(null))
                .isInstanceOf(InvalidEquationException.class);
    }
}
