package com.youngs.devilsignup.boss;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.stream.IntStream;

/**
 * 1~9를 하나씩 담은 카드 9장을 섞는다.
 * 3장을 더해 21이 되는 조합은 어떻게 섞어도 9+8+4, 9+7+5, 8+7+6 세 가지라서, 풀 수 없는 판은 나오지 않는다.
 */
public class BossCardGenerator {

    private final Random random;

    public BossCardGenerator(Random random) {
        this.random = random;
    }

    public List<Integer> generate() {
        List<Integer> cards = new ArrayList<>(IntStream.rangeClosed(1, BossGame.CARD_COUNT).boxed().toList());
        Collections.shuffle(cards, random);
        return List.copyOf(cards);
    }
}
