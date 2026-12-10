package com.youngs.devilsignup.formula;

import java.util.ArrayList;
import java.util.List;

/**
 * 참인 등식. parse를 통과한 것만 만들어진다.
 * 규칙: 0~9와 + - * / = 만 쓴다. 등호는 하나, 오른쪽은 숫자 하나, 왼쪽에는 계산이 하나 이상 있다.
 * 곱셈과 나눗셈을 먼저 계산하고, 나눗셈은 나누어떨어져야 한다.
 */
public record Equation(String text) {

    private static final String OPERATORS = "+-*/";

    public static Equation parse(String text) {
        if (text == null || text.isEmpty()) {
            throw new InvalidEquationException("수식을 입력해야 합니다");
        }
        if (!text.matches("[0-9+\\-*/=]+")) {
            throw new InvalidEquationException("0~9, +, -, *, /, = 만 쓸 수 있습니다");
        }
        String[] sides = text.split("=", -1);
        if (sides.length != 2) {
            throw new InvalidEquationException("등호(=)는 하나여야 합니다");
        }
        String left = sides[0];
        String right = sides[1];
        if (!right.matches("[0-9]+")) {
            throw new InvalidEquationException("등호(=) 오른쪽은 숫자만 쓸 수 있습니다");
        }

        List<String> tokens = tokenize(left);
        if (tokens.size() == 1 && isNumber(tokens.getFirst())) {
            throw new InvalidEquationException("등호(=) 왼쪽에 계산이 있어야 합니다");
        }
        checkNoLeadingZero(List.of(right));

        long leftValue = evaluateLeft(tokens);
        if (leftValue != Long.parseLong(right)) {
            throw new InvalidEquationException("등식이 참이 아닙니다. 왼쪽은 " + leftValue + "입니다");
        }
        return new Equation(text);
    }

    /** 등호 왼쪽만 검사하고 계산한다. 정답 생성기도 이걸 쓴다. */
    static long evaluateLeft(String left) {
        return evaluateLeft(tokenize(left));
    }

    private static long evaluateLeft(List<String> tokens) {
        checkShape(tokens);
        checkNoLeadingZero(tokens);
        return evaluate(tokens);
    }

    public int length() {
        return text.length();
    }

    public int operatorCount() {
        return (int) text.chars().filter(c -> OPERATORS.indexOf(c) >= 0).count();
    }

    /** "12+3*4"를 ["12", "+", "3", "*", "4"]로 나눈다. */
    private static List<String> tokenize(String left) {
        List<String> tokens = new ArrayList<>();
        StringBuilder number = new StringBuilder();
        for (char c : left.toCharArray()) {
            if (Character.isDigit(c)) {
                number.append(c);
            } else {
                tokens.add(number.toString());
                tokens.add(String.valueOf(c));
                number.setLength(0);
            }
        }
        tokens.add(number.toString());
        return tokens;
    }

    /** 숫자와 연산자가 번갈아 나와야 한다. 빈 숫자는 연산자가 맨 앞, 맨 뒤, 연달아 있다는 뜻이다. */
    private static void checkShape(List<String> tokens) {
        for (int i = 0; i < tokens.size(); i += 2) {
            if (!isNumber(tokens.get(i))) {
                throw new InvalidEquationException("식의 모양이 올바르지 않습니다");
            }
        }
    }

    private static void checkNoLeadingZero(List<String> tokens) {
        for (String token : tokens) {
            if (isNumber(token) && token.length() > 1 && token.charAt(0) == '0') {
                throw new InvalidEquationException("0으로 시작하는 수는 쓸 수 없습니다");
            }
        }
    }

    /** 곱셈과 나눗셈을 먼저 계산해 항으로 모은 뒤, 덧셈과 뺄셈을 한다. */
    private static long evaluate(List<String> tokens) {
        List<Long> terms = new ArrayList<>();
        List<Character> signs = new ArrayList<>();
        long term = Long.parseLong(tokens.getFirst());
        for (int i = 1; i < tokens.size(); i += 2) {
            char operator = tokens.get(i).charAt(0);
            long number = Long.parseLong(tokens.get(i + 1));
            switch (operator) {
                case '*' -> term *= number;
                case '/' -> term = divide(term, number);
                default -> {
                    terms.add(term);
                    signs.add(operator);
                    term = number;
                }
            }
        }
        terms.add(term);

        long result = terms.getFirst();
        for (int i = 0; i < signs.size(); i++) {
            result = signs.get(i) == '+' ? result + terms.get(i + 1) : result - terms.get(i + 1);
        }
        return result;
    }

    private static long divide(long dividend, long divisor) {
        if (divisor == 0) {
            throw new InvalidEquationException("0으로 나눌 수 없습니다");
        }
        if (dividend % divisor != 0) {
            throw new InvalidEquationException("나누어떨어지지 않는 나눗셈은 쓸 수 없습니다");
        }
        return dividend / divisor;
    }

    private static boolean isNumber(String token) {
        return !token.isEmpty() && Character.isDigit(token.charAt(0));
    }
}
