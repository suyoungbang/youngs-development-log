package com.youngs.devilsignup.soulscale;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * 합이 21g인 조각 무게를 만든다.
 * 앞의 조각들을 1~9g에서 뽑고 마지막 조각은 21g에서 뺀 나머지로 정한다. 나머지가 1~9g이 아니면 다시 뽑는다.
 * 앞의 뽑기 한 가지마다 맞는 조합이 딱 하나라서, 가능한 조합이 모두 같은 확률로 나온다.
 */
public class SoulWeightGenerator {

    private final Random random;

    public SoulWeightGenerator(Random random) {
        this.random = random;
    }

    public List<Integer> generate(int pieces) {
        while (true) {
            List<Integer> weights = new ArrayList<>();
            int sum = 0;
            for (int i = 0; i < pieces - 1; i++) {
                int weight = SoulScaleGame.MIN_WEIGHT + random.nextInt(SoulScaleGame.MAX_WEIGHT);
                weights.add(weight);
                sum += weight;
            }
            int last = SoulScaleGame.TOTAL_WEIGHT - sum;
            if (last >= SoulScaleGame.MIN_WEIGHT && last <= SoulScaleGame.MAX_WEIGHT) {
                weights.add(last);
                return List.copyOf(weights);
            }
        }
    }
}
