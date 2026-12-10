package com.youngs.devilsignup.memorypoker;

import java.time.Clock;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.youngs.devilsignup.common.GameNotFoundException;
import com.youngs.devilsignup.poker.Board;
import com.youngs.devilsignup.poker.BoardGenerator;

/** 게임 규칙은 MemoryPokerGame이 갖고, 서비스는 판 만들기, 서버 시각, 저장을 묶는다. */
@Service
@Transactional
public class MemoryPokerService {

    private final MemoryPokerGameRepository repository;
    private final BoardGenerator boardGenerator;
    private final Clock clock;

    public MemoryPokerService(MemoryPokerGameRepository repository, BoardGenerator boardGenerator, Clock clock) {
        this.repository = repository;
        this.boardGenerator = boardGenerator;
        this.clock = clock;
    }

    public MemoryPokerGame start(Difficulty difficulty) {
        Board board = boardGenerator.generate(difficulty.target());
        return repository.save(new MemoryPokerGame(difficulty, board, now()));
    }

    public MemoryPokerGame reveal(Long gameId) {
        MemoryPokerGame game = find(gameId);
        game.reveal(now());
        return game;
    }

    public MemoryPokerAttempt attempt(Long gameId, int firstPosition, int secondPosition) {
        return find(gameId).attempt(firstPosition, secondPosition, now());
    }

    private MemoryPokerGame find(Long gameId) {
        return repository.findById(gameId).orElseThrow(() -> new GameNotFoundException(gameId));
    }

    private LocalDateTime now() {
        return LocalDateTime.now(clock);
    }
}
