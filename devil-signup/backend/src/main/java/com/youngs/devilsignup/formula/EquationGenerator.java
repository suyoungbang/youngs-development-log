package com.youngs.devilsignup.formula;

import java.util.Random;

/**
 * 정답 등식을 무작위로 만든다.
 * 왼쪽(숫자 2~3개, 연산자 1~2개)을 뽑아 계산하고, 결과까지 합친 길이가 맞을 때까지 다시 뽑는다.
 */
public class EquationGenerator {

    private static final char[] OPERATORS = {'+', '-', '*', '/'};

    private final Random random;

    public EquationGenerator(Random random) {
        this.random = random;
    }

    public Equation generate(int length) {
        while (true) {
            String left = randomLeft();
            try {
                long value = Equation.evaluateLeft(left);
                String text = left + "=" + value;
                if (value >= 0 && text.length() == length) {
                    return Equation.parse(text);
                }
            } catch (InvalidEquationException e) {
                // 0으로 나누기, 나누어떨어지지 않는 나눗셈 등은 버리고 다시 뽑는다.
            }
        }
    }

    private String randomLeft() {
        int operatorCount = 1 + random.nextInt(2);
        StringBuilder left = new StringBuilder(randomNumber());
        for (int i = 0; i < operatorCount; i++) {
            left.append(OPERATORS[random.nextInt(OPERATORS.length)]).append(randomNumber());
        }
        return left.toString();
    }

    /** 1~99. 0을 빼서 0+5=5 같은 너무 쉬운 문제를 막는다. */
    private String randomNumber() {
        int digits = 1 + random.nextInt(2);
        int number = digits == 1 ? 1 + random.nextInt(9) : 10 + random.nextInt(90);
        if (String.valueOf(number).contains("0")) {
            return String.valueOf(1 + random.nextInt(9));
        }
        return String.valueOf(number);
    }
}
