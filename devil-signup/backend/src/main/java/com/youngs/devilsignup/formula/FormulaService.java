package com.youngs.devilsignup.formula;

import java.time.Clock;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.youngs.devilsignup.common.GameNotFoundException;

/** 게임 규칙은 FormulaGame이 갖고, 서비스는 정답 만들기, 서버 시각, 저장을 묶는다. */
@Service
@Transactional
public class FormulaService {

    private final FormulaGameRepository repository;
    private final EquationGenerator generator;
    private final Clock clock;

    public FormulaService(FormulaGameRepository repository, EquationGenerator generator, Clock clock) {
        this.repository = repository;
        this.generator = generator;
        this.clock = clock;
    }

    public FormulaGame start(FormulaDifficulty difficulty) {
        Equation answer = generator.generate(difficulty.length());
        return repository.save(new FormulaGame(difficulty, answer, LocalDateTime.now(clock)));
    }

    public GuessResult guess(Long gameId, String text) {
        FormulaGame game = repository.findById(gameId).orElseThrow(() -> new GameNotFoundException(gameId));
        return new GuessResult(game, game.guess(text));
    }

    /** 추측 결과와, 그 결과가 반영된 게임 상태를 함께 돌려준다. */
    public record GuessResult(FormulaGame game, FormulaGuess guess) {
    }
}
