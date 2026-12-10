package com.youngs.devilsignup.soulscale;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.youngs.devilsignup.common.GameNotFoundException;

/** 게임 규칙은 SoulScaleGame이 갖고, 서비스는 무게 만들기, 서버 시각, 저장을 묶는다. */
@Service
@Transactional
public class SoulScaleService {

    private final SoulScaleGameRepository repository;
    private final SoulWeightGenerator generator;
    private final Clock clock;

    public SoulScaleService(SoulScaleGameRepository repository, SoulWeightGenerator generator, Clock clock) {
        this.repository = repository;
        this.generator = generator;
        this.clock = clock;
    }

    public SoulScaleGame start(SoulDifficulty difficulty) {
        List<Integer> weights = generator.generate(difficulty.pieces());
        return repository.save(new SoulScaleGame(difficulty, weights, LocalDateTime.now(clock)));
    }

    public WeighResult weigh(Long gameId, List<Integer> pieces) {
        SoulScaleGame game = find(gameId);
        return new WeighResult(game, game.weigh(pieces));
    }

    public SubmitResult submit(Long gameId, List<Integer> weights) {
        SoulScaleGame game = find(gameId);
        return new SubmitResult(game, game.submit(weights));
    }

    private SoulScaleGame find(Long gameId) {
        return repository.findById(gameId).orElseThrow(() -> new GameNotFoundException(gameId));
    }

    public record WeighResult(SoulScaleGame game, SoulWeighing weighing) {
    }

    public record SubmitResult(SoulScaleGame game, SoulSubmission submission) {
    }
}
