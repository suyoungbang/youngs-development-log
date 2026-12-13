package com.youngs.devilsignup.boss;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.youngs.devilsignup.common.GameNotFoundException;
import com.youngs.devilsignup.common.GameStateException;
import com.youngs.devilsignup.memorypoker.MemoryPokerGameRepository;
import com.youngs.devilsignup.signup.Signup;
import com.youngs.devilsignup.signup.SignupNotFoundException;
import com.youngs.devilsignup.signup.SignupRepository;

/** 보스와 가입 완료. 게임 규칙은 BossGame이 갖고, 서비스는 신청서 확인, 판 만들기, 서버 시각, 저장을 묶는다. */
@Service
@Transactional
public class BossService {

    private final BossGameRepository bossGameRepository;
    private final SignupRepository signupRepository;
    private final MemoryPokerGameRepository memoryPokerGameRepository;
    private final BossCardGenerator generator;
    private final Clock clock;

    public BossService(BossGameRepository bossGameRepository, SignupRepository signupRepository,
            MemoryPokerGameRepository memoryPokerGameRepository, BossCardGenerator generator, Clock clock) {
        this.bossGameRepository = bossGameRepository;
        this.signupRepository = signupRepository;
        this.memoryPokerGameRepository = memoryPokerGameRepository;
        this.generator = generator;
        this.clock = clock;
    }

    /** 새로 섞은 판을 만든다. 졌을 때도 이걸로 다시 도전한다. */
    public BossGame start(String signupId) {
        Signup signup = findReady(signupId);
        return bossGameRepository.save(new BossGame(signup.getId(), generator.generate(), now()));
    }

    public BossAttemptResponse attempt(String signupId, Long gameId, List<Integer> positions) {
        Signup signup = findReady(signupId);
        BossGame game = bossGameRepository.findByIdAndSignupId(gameId, signup.getId())
                .orElseThrow(() -> new GameNotFoundException(gameId));
        BossAttempt attempt = game.attempt(positions, now());
        return new BossAttemptResponse(attempt.attemptNumber(), attempt.sum(), game.getRemainingAttempts(),
                game.getStatus());
    }

    /** 보스를 한 번이라도 이겼으면 가입을 완료한다. */
    public CompleteSignupResponse complete(String signupId) {
        Signup signup = findReady(signupId);
        if (!bossGameRepository.existsBySignupIdAndStatus(signup.getId(), BossStatus.PASSED)) {
            throw new GameStateException("보스를 이겨야 가입을 완료할 수 있습니다");
        }
        signup.complete(now());
        return new CompleteSignupResponse(signup.getUsername(), signup.getCompletedAt(), elapsedSeconds(signup));
    }

    private Signup findReady(String signupId) {
        Signup signup = signupRepository.findByPublicId(signupId).orElseThrow(SignupNotFoundException::new);
        signup.checkReadyForBoss();
        return signup;
    }

    private long elapsedSeconds(Signup signup) {
        LocalDateTime startedAt = memoryPokerGameRepository.findById(signup.getMemoryPokerGameId()).orElseThrow()
                .getCreatedAt();
        return Duration.between(startedAt, signup.getCompletedAt()).toSeconds();
    }

    private LocalDateTime now() {
        return LocalDateTime.now(clock);
    }
}
