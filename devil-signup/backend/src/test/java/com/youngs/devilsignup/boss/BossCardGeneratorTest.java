package com.youngs.devilsignup.boss;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import org.junit.jupiter.api.Test;

class BossCardGeneratorTest {

    private final BossCardGenerator generator = new BossCardGenerator(new Random(21));

    @Test
    void 카드는_1부터_9까지_하나씩이다() {
        assertThat(generator.generate()).containsExactlyInAnyOrder(1, 2, 3, 4, 5, 6, 7, 8, 9);
    }

    @Test
    void 매번_다르게_섞는다() {
        Set<List<Integer>> results = new HashSet<>();
        for (int i = 0; i < 50; i++) {
            results.add(generator.generate());
        }
        assertThat(results).hasSizeGreaterThan(45);
    }
}
