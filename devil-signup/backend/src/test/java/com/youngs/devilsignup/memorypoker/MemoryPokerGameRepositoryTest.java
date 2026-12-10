package com.youngs.devilsignup.memorypoker;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import java.time.LocalDateTime;
import java.util.Random;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import com.youngs.devilsignup.TestcontainersConfiguration;
import com.youngs.devilsignup.poker.Board;
import com.youngs.devilsignup.poker.BoardGenerator;
import com.youngs.devilsignup.poker.HandRank;

import jakarta.persistence.EntityManager;

@DataJpaTest
@Import(TestcontainersConfiguration.class)
class MemoryPokerGameRepositoryTest {

    private static final LocalDateTime CREATED_AT = LocalDateTime.of(2026, 12, 8, 12, 0, 0, 123_456_000);

    @Autowired
    private MemoryPokerGameRepository repository;

    @Autowired
    private EntityManager entityManager;

    private final Board board = new BoardGenerator(new Random(1)).generate(HandRank.TWO_PAIR);

    @Test
    void 게임을_저장하고_다시_읽으면_판과_상태가_그대로다() {
        MemoryPokerGame game = repository.save(new MemoryPokerGame(Difficulty.NORMAL, board, CREATED_AT));

        MemoryPokerGame found = reload(game);

        assertThat(found.getDifficulty()).isEqualTo(Difficulty.NORMAL);
        assertThat(found.getStatus()).isEqualTo(GameStatus.MEMORIZING);
        assertThat(found.getBoard()).isEqualTo(board);
        assertThat(found.getCreatedAt()).isEqualTo(CREATED_AT);
        assertThat(found.getRevealedAt()).isNull();
        assertThat(found.getAttempts()).isEmpty();
    }

    @Test
    void 시도_기록과_진행_상태가_게임과_함께_저장되고_순서대로_읽힌다() {
        // 0번 3S + 1번 3H → 원페어(투페어에 못 미침), 14번 7D + 15번 KC → 투페어
        MemoryPokerGame game = new MemoryPokerGame(Difficulty.NORMAL, MemoryPokerGameTest.BOARD, CREATED_AT);
        game.reveal(CREATED_AT.plusSeconds(20));
        game.attempt(0, 1, CREATED_AT.plusSeconds(25));
        game.attempt(14, 15, CREATED_AT.plusSeconds(30));
        repository.save(game);

        MemoryPokerGame found = reload(game);

        assertThat(found.getStatus()).isEqualTo(GameStatus.PASSED);
        assertThat(found.getRevealedAt()).isEqualTo(CREATED_AT.plusSeconds(20));
        assertThat(found.getAttempts())
                .extracting(
                        MemoryPokerAttempt::getAttemptNumber,
                        MemoryPokerAttempt::getFirstPosition,
                        MemoryPokerAttempt::getSecondPosition,
                        MemoryPokerAttempt::getHandRank,
                        MemoryPokerAttempt::isPassed)
                .containsExactly(
                        tuple(1, 0, 1, HandRank.ONE_PAIR, false),
                        tuple(2, 14, 15, HandRank.TWO_PAIR, true));
    }

    /** DB에 반영하고 1차 캐시를 비운 뒤 다시 읽는다. 그래야 메모리가 아니라 DB에서 읽은 값을 확인한다. */
    private MemoryPokerGame reload(MemoryPokerGame game) {
        entityManager.flush();
        entityManager.clear();
        return repository.findById(game.getId()).orElseThrow();
    }
}
