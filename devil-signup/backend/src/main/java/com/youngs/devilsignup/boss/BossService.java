package com.youngs.devilsignup.boss;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.youngs.devilsignup.common.GameStateException;
import com.youngs.devilsignup.formula.FormulaDifficulty;
import com.youngs.devilsignup.formula.FormulaGame;
import com.youngs.devilsignup.formula.FormulaGameRepository;
import com.youngs.devilsignup.formula.FormulaService;
import com.youngs.devilsignup.formula.FormulaStatus;
import com.youngs.devilsignup.formula.StartFormulaResponse;
import com.youngs.devilsignup.memorypoker.Difficulty;
import com.youngs.devilsignup.memorypoker.GameStatus;
import com.youngs.devilsignup.memorypoker.MemoryPokerGame;
import com.youngs.devilsignup.memorypoker.MemoryPokerGameRepository;
import com.youngs.devilsignup.memorypoker.MemoryPokerService;
import com.youngs.devilsignup.memorypoker.StartGameResponse;
import com.youngs.devilsignup.signup.Signup;
import com.youngs.devilsignup.signup.SignupNotFoundException;
import com.youngs.devilsignup.signup.SignupRepository;
import com.youngs.devilsignup.soulscale.SoulDifficulty;
import com.youngs.devilsignup.soulscale.SoulScaleGame;
import com.youngs.devilsignup.soulscale.SoulScaleGameRepository;
import com.youngs.devilsignup.soulscale.SoulScaleService;
import com.youngs.devilsignup.soulscale.SoulScaleStatus;
import com.youngs.devilsignup.soulscale.StartSoulScaleResponse;

/**
 * 보스(최종 가입). 앞의 세 게임을 쉬움 버전으로 순서대로 내준다.
 * 게임을 풀고 채점하는 일은 각 게임의 API가 그대로 맡고, 여기서는 이겼는지만 확인한다.
 */
@Service
@Transactional
public class BossService {

    private final BossRunRepository bossRunRepository;
    private final SignupRepository signupRepository;
    private final MemoryPokerService memoryPokerService;
    private final MemoryPokerGameRepository memoryPokerGameRepository;
    private final FormulaService formulaService;
    private final FormulaGameRepository formulaGameRepository;
    private final SoulScaleService soulScaleService;
    private final SoulScaleGameRepository soulScaleGameRepository;
    private final Clock clock;

    public BossService(BossRunRepository bossRunRepository, SignupRepository signupRepository,
            MemoryPokerService memoryPokerService, MemoryPokerGameRepository memoryPokerGameRepository,
            FormulaService formulaService, FormulaGameRepository formulaGameRepository,
            SoulScaleService soulScaleService, SoulScaleGameRepository soulScaleGameRepository, Clock clock) {
        this.bossRunRepository = bossRunRepository;
        this.signupRepository = signupRepository;
        this.memoryPokerService = memoryPokerService;
        this.memoryPokerGameRepository = memoryPokerGameRepository;
        this.formulaService = formulaService;
        this.formulaGameRepository = formulaGameRepository;
        this.soulScaleService = soulScaleService;
        this.soulScaleGameRepository = soulScaleGameRepository;
        this.clock = clock;
    }

    /** 앞 게임을 이겼으면 다음 게임을, 졌거나 그만뒀으면 같은 게임의 새 문제를 내준다. */
    public BossGameResponse nextGame(String signupId) {
        Signup signup = find(signupId);
        signup.checkReadyForBoss();
        BossRun run = bossRunRepository.findBySignupId(signup.getId())
                .orElseGet(() -> bossRunRepository.save(new BossRun(signup.getId(), now())));
        if (isCurrentGamePassed(run)) {
            run.advance();
        }
        return startGame(run);
    }

    /** 마지막 게임까지 이겼으면 가입을 완료한다. */
    public CompleteSignupResponse complete(String signupId) {
        Signup signup = find(signupId);
        signup.checkReadyForBoss();
        boolean cleared = bossRunRepository.findBySignupId(signup.getId())
                .filter(run -> run.isLastStage() && isCurrentGamePassed(run))
                .isPresent();
        if (!cleared) {
            throw new GameStateException("보스를 이겨야 가입을 완료할 수 있습니다");
        }
        signup.complete(now());
        return new CompleteSignupResponse(signup.getUsername(), signup.getCompletedAt(), elapsedSeconds(signup));
    }

    private BossGameResponse startGame(BossRun run) {
        return switch (run.getStage()) {
            case MEMORY_POKER -> {
                MemoryPokerGame game = memoryPokerService.start(Difficulty.EASY);
                run.assignGame(game.getId());
                yield new BossGameResponse(run.getStage(), StartGameResponse.from(game));
            }
            case FORMULA -> {
                FormulaGame game = formulaService.start(FormulaDifficulty.EASY);
                run.assignGame(game.getId());
                yield new BossGameResponse(run.getStage(), StartFormulaResponse.from(game));
            }
            case SOUL_SCALE -> {
                SoulScaleGame game = soulScaleService.start(SoulDifficulty.EASY);
                run.assignGame(game.getId());
                yield new BossGameResponse(run.getStage(), StartSoulScaleResponse.from(game));
            }
        };
    }

    private boolean isCurrentGamePassed(BossRun run) {
        Long gameId = run.getCurrentGameId();
        if (gameId == null) {
            return false;
        }
        return switch (run.getStage()) {
            case MEMORY_POKER ->
                memoryPokerGameRepository.findById(gameId).orElseThrow().getStatus() == GameStatus.PASSED;
            case FORMULA -> formulaGameRepository.findById(gameId).orElseThrow().getStatus() == FormulaStatus.PASSED;
            case SOUL_SCALE ->
                soulScaleGameRepository.findById(gameId).orElseThrow().getStatus() == SoulScaleStatus.PASSED;
        };
    }

    private long elapsedSeconds(Signup signup) {
        LocalDateTime startedAt = memoryPokerGameRepository.findById(signup.getMemoryPokerGameId()).orElseThrow()
                .getCreatedAt();
        return Duration.between(startedAt, signup.getCompletedAt()).toSeconds();
    }

    private Signup find(String signupId) {
        return signupRepository.findByPublicId(signupId).orElseThrow(SignupNotFoundException::new);
    }

    private LocalDateTime now() {
        return LocalDateTime.now(clock);
    }
}
