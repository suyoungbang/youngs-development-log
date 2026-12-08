package com.youngs.devilsignup.memorypoker;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Random;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import com.youngs.devilsignup.TestcontainersConfiguration;
import com.youngs.devilsignup.poker.BoardGenerator;

import jakarta.persistence.EntityManager;

/** 서비스가 시계, 판 생성기, DB를 묶어서 규칙대로 동작하는지 진짜 MySQL로 확인한다. */
@DataJpaTest
@Import(TestcontainersConfiguration.class)
class MemoryPokerServiceTest {

    @Autowired
    private MemoryPokerGameRepository repository;

    @Autowired
    private EntityManager entityManager;

    private MovableClock clock;
    private MemoryPokerService service;

    @BeforeEach
    void setUp() {
        clock = new MovableClock(Instant.parse("2026-12-08T03:00:00Z"));
        service = new MemoryPokerService(repository, new BoardGenerator(new Random(1)), clock);
    }

    @Test
    void 게임을_시작하면_난이도에_맞게_통과할_수_있는_판을_저장한다() {
        MemoryPokerGame game = service.start(Difficulty.NORMAL);

        MemoryPokerGame saved = reload(game.getId());
        assertThat(saved.getStatus()).isEqualTo(GameStatus.MEMORIZING);
        assertThat(saved.getBoard().canMake(Difficulty.NORMAL.target())).isTrue();
        assertThat(saved.getCreatedAt()).isEqualTo(clock.now());
    }

    @Test
    void 서버_시계로_20초가_지났는지_확인하고_공개_카드를_준다() {
        Long gameId = service.start(Difficulty.EASY).getId();

        clock.advance(Duration.ofSeconds(19));
        assertThatThrownBy(() -> service.reveal(gameId)).isInstanceOf(GameStateException.class);

        clock.advance(Duration.ofSeconds(1));
        service.reveal(gameId);

        assertThat(reload(gameId).getStatus()).isEqualTo(GameStatus.PLAYING);
    }

    @Test
    void 고른_결과와_상태가_DB에_저장된다() {
        Long gameId = service.start(Difficulty.EASY).getId();
        clock.advance(Duration.ofSeconds(20));
        service.reveal(gameId);

        MemoryPokerAttempt attempt = service.attempt(gameId, 0, 1);

        MemoryPokerGame saved = reload(gameId);
        assertThat(saved.getAttempts()).hasSize(1);
        assertThat(saved.getAttempts().getFirst().getHandRank()).isEqualTo(attempt.getHandRank());
        assertThat(saved.getStatus()).isEqualTo(attempt.isPassed() ? GameStatus.PASSED : GameStatus.PLAYING);
    }

    @Test
    void 없는_게임이면_에러() {
        assertThatThrownBy(() -> service.reveal(999L)).isInstanceOf(GameNotFoundException.class);
        assertThatThrownBy(() -> service.attempt(999L, 0, 1)).isInstanceOf(GameNotFoundException.class);
    }

    private MemoryPokerGame reload(Long gameId) {
        entityManager.flush();
        entityManager.clear();
        return repository.findById(gameId).orElseThrow();
    }

    /** 테스트에서 시간을 마음대로 앞으로 돌리는 시계 */
    static final class MovableClock extends Clock {

        private Instant instant;

        MovableClock(Instant instant) {
            this.instant = instant;
        }

        void advance(Duration duration) {
            instant = instant.plus(duration);
        }

        LocalDateTime now() {
            return LocalDateTime.ofInstant(instant, getZone());
        }

        @Override
        public ZoneId getZone() {
            return ZoneId.of("Asia/Seoul");
        }

        @Override
        public Clock withZone(ZoneId zone) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Instant instant() {
            return instant;
        }
    }
}
