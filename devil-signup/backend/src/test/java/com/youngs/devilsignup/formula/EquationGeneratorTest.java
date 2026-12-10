package com.youngs.devilsignup.formula;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.Test;

class EquationGeneratorTest {

    private final EquationGenerator generator = new EquationGenerator(new Random(42));

    @ParameterizedTest
    @ValueSource(ints = {5, 6, 7})
    void 정해진_칸_수의_참인_등식을_만든다(int length) {
        for (int i = 0; i < 300; i++) {
            Equation equation = generator.generate(length);
            assertThat(equation.length()).isEqualTo(length);
            // 다시 검사해도 통과해야 한다. 0으로 시작하는 수나 나머지 있는 나눗셈이 없다는 뜻이다.
            assertThat(Equation.parse(equation.text())).isEqualTo(equation);
        }
    }

    @Test
    void 숫자_0을_왼쪽에_쓰지_않는다() {
        // 0+5=5, 0*7=0 같은 너무 쉬운 문제를 막는다.
        for (int i = 0; i < 300; i++) {
            String left = generator.generate(6).text().split("=")[0];
            assertThat(left).doesNotContain("0");
        }
    }

    @Test
    void 일곱_칸은_연산자가_1개인_문제와_2개인_문제가_섞여_나온다() {
        Set<Integer> operatorCounts = new HashSet<>();
        for (int i = 0; i < 300; i++) {
            operatorCounts.add(generator.generate(7).operatorCount());
        }
        assertThat(operatorCounts).containsExactlyInAnyOrder(1, 2);
    }

    @Test
    void 매번_같은_문제를_내지_않는다() {
        Set<String> answers = new HashSet<>();
        for (int i = 0; i < 50; i++) {
            answers.add(generator.generate(6).text());
        }
        assertThat(answers).hasSizeGreaterThan(20);
    }
}
