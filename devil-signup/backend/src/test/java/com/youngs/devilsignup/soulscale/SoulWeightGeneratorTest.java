package com.youngs.devilsignup.soulscale;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class SoulWeightGeneratorTest {

    private final SoulWeightGenerator generator = new SoulWeightGenerator(new Random(21));

    @ParameterizedTest
    @ValueSource(ints = {3, 4, 5})
    void 조각마다_1에서_9g이고_합은_항상_21g이다(int pieces) {
        for (int i = 0; i < 300; i++) {
            List<Integer> weights = generator.generate(pieces);

            assertThat(weights).hasSize(pieces);
            assertThat(weights).allSatisfy(w -> assertThat(w).isBetween(1, 9));
            assertThat(weights.stream().mapToInt(Integer::intValue).sum()).isEqualTo(21);
        }
    }

    @Test
    void 매번_같은_무게를_내지_않는다() {
        Set<List<Integer>> results = new HashSet<>();
        for (int i = 0; i < 50; i++) {
            results.add(generator.generate(4));
        }
        assertThat(results).hasSizeGreaterThan(20);
    }
}
