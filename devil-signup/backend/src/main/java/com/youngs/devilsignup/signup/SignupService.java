package com.youngs.devilsignup.signup;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.youngs.devilsignup.common.GameNotFoundException;
import com.youngs.devilsignup.common.GameStateException;
import com.youngs.devilsignup.formula.FormulaGame;
import com.youngs.devilsignup.formula.FormulaGameRepository;
import com.youngs.devilsignup.formula.FormulaStatus;
import com.youngs.devilsignup.memorypoker.GameStatus;
import com.youngs.devilsignup.memorypoker.MemoryPokerGame;
import com.youngs.devilsignup.memorypoker.MemoryPokerGameRepository;
import com.youngs.devilsignup.soulscale.SoulScaleGame;
import com.youngs.devilsignup.soulscale.SoulScaleGameRepository;
import com.youngs.devilsignup.soulscale.SoulScaleStatus;

/** 게임을 통과했는지 확인하고 신청서의 칸을 채운다. */
@Service
@Transactional
public class SignupService {

    private final SignupRepository signupRepository;
    private final MemoryPokerGameRepository memoryPokerGameRepository;
    private final FormulaGameRepository formulaGameRepository;
    private final SoulScaleGameRepository soulScaleGameRepository;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;

    public SignupService(SignupRepository signupRepository, MemoryPokerGameRepository memoryPokerGameRepository,
            FormulaGameRepository formulaGameRepository, SoulScaleGameRepository soulScaleGameRepository,
            PasswordEncoder passwordEncoder, Clock clock) {
        this.signupRepository = signupRepository;
        this.memoryPokerGameRepository = memoryPokerGameRepository;
        this.formulaGameRepository = formulaGameRepository;
        this.soulScaleGameRepository = soulScaleGameRepository;
        this.passwordEncoder = passwordEncoder;
        this.clock = clock;
    }

    /** 1단계를 통과한 게임으로 아이디를 정하고 신청서를 만든다. */
    public Signup start(Long memoryPokerGameId, String username) {
        MemoryPokerGame game = memoryPokerGameRepository.findById(memoryPokerGameId)
                .orElseThrow(() -> new GameNotFoundException(memoryPokerGameId));
        if (game.getStatus() != GameStatus.PASSED) {
            throw new GameStateException("메모리 포커를 통과해야 아이디를 정할 수 있습니다");
        }
        if (signupRepository.existsByMemoryPokerGameId(memoryPokerGameId)) {
            throw new GameStateException("이미 사용한 게임입니다");
        }
        // 형식을 먼저 확인해서, 틀린 아이디로 중복 검사를 하지 않게 한다.
        Signup signup = new Signup(UUID.randomUUID().toString(), username, memoryPokerGameId, LocalDateTime.now(clock));
        if (signupRepository.existsByUsername(username)) {
            throw new GameStateException("이미 사용 중인 아이디입니다");
        }
        return signupRepository.save(signup);
    }

    /** 2단계를 통과한 게임으로 비밀번호를 정한다. */
    public Signup setPassword(String signupId, Long formulaGameId, String rawPassword) {
        Signup signup = signupRepository.findByPublicId(signupId).orElseThrow(SignupNotFoundException::new);
        FormulaGame game = formulaGameRepository.findById(formulaGameId)
                .orElseThrow(() -> new GameNotFoundException(formulaGameId));
        if (game.getStatus() != FormulaStatus.PASSED) {
            throw new GameStateException("수식 신호등을 통과해야 비밀번호를 정할 수 있습니다");
        }
        if (signupRepository.existsByFormulaGameId(formulaGameId)) {
            throw new GameStateException("이미 사용한 게임입니다");
        }
        Signup.checkPasswordRule(rawPassword);
        signup.setPassword(passwordEncoder.encode(rawPassword), formulaGameId);
        return signup;
    }

    /** 3단계를 통과한 게임으로 영혼을 결제 수단으로 등록한다. 동의해야 등록된다. */
    public Signup registerSoul(String signupId, Long soulScaleGameId, boolean agreed) {
        if (!agreed) {
            throw new IllegalArgumentException("영혼 등록에 동의해야 합니다");
        }
        Signup signup = signupRepository.findByPublicId(signupId).orElseThrow(SignupNotFoundException::new);
        SoulScaleGame game = soulScaleGameRepository.findById(soulScaleGameId)
                .orElseThrow(() -> new GameNotFoundException(soulScaleGameId));
        if (game.getStatus() != SoulScaleStatus.PASSED) {
            throw new GameStateException("저울 게임을 통과해야 영혼을 등록할 수 있습니다");
        }
        if (signupRepository.existsBySoulScaleGameId(soulScaleGameId)) {
            throw new GameStateException("이미 사용한 게임입니다");
        }
        signup.registerSoul(soulScaleGameId);
        return signup;
    }
}
