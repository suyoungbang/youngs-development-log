package com.youngs.devilsignup.poker;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.api.Test;

class BoardGeneratorTest {

    private static final int BOARD_COUNT = 1000;

    @ParameterizedTest
    @EnumSource(value = HandRank.class, names = {"ONE_PAIR", "TWO_PAIR"})
    void 만든_판은_모두_통과할_수_있다(HandRank target) {
        BoardGenerator generator = new BoardGenerator(new Random(42));

        for (int i = 0; i < BOARD_COUNT; i++) {
            Board board = generator.generate(target);
            assertThat(board.canMake(target))
                    .as("%d번째 판: %s", i, board)
                    .isTrue();
        }
    }

    @Test
    void 같은_seed면_같은_판이_나온다() {
        Board first = new BoardGenerator(new Random(7)).generate(HandRank.TWO_PAIR);
        Board second = new BoardGenerator(new Random(7)).generate(HandRank.TWO_PAIR);

        assertThat(first).isEqualTo(second);
    }

    @Test
    void 판마다_카드가_다르게_섞인다() {
        BoardGenerator generator = new BoardGenerator(new Random(7));

        assertThat(generator.generate(HandRank.TWO_PAIR))
                .isNotEqualTo(generator.generate(HandRank.TWO_PAIR));
    }
}
