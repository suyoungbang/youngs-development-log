package com.youngs.devilsignup.formula;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** 추측한 수식의 칸마다 신호등 색을 매긴다. */
public final class SignalJudge {

    private SignalJudge() {
    }

    /**
     * 1. 자리까지 맞은 칸을 먼저 초록으로 매긴다.
     * 2. 초록이 쓰고 남은 정답 글자 개수만큼만 노랑을 준다. 나머지는 회색이다.
     * 그래서 정답에 한 번 나온 글자를 두 번 넣으면 하나만 색이 켜진다.
     */
    public static List<Signal> judge(String answer, String guess) {
        if (answer.length() != guess.length()) {
            throw new IllegalArgumentException("정답과 추측의 길이가 다릅니다");
        }
        List<Signal> signals = new ArrayList<>();
        Map<Character, Integer> remaining = new HashMap<>();
        for (int i = 0; i < answer.length(); i++) {
            if (answer.charAt(i) == guess.charAt(i)) {
                signals.add(Signal.GREEN);
            } else {
                signals.add(Signal.GRAY);
                remaining.merge(answer.charAt(i), 1, Integer::sum);
            }
        }
        for (int i = 0; i < guess.length(); i++) {
            char c = guess.charAt(i);
            if (signals.get(i) == Signal.GRAY && remaining.getOrDefault(c, 0) > 0) {
                signals.set(i, Signal.YELLOW);
                remaining.merge(c, -1, Integer::sum);
            }
        }
        return signals;
    }
}
