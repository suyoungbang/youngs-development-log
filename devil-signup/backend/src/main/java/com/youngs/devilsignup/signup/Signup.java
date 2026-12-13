package com.youngs.devilsignup.signup;

import java.time.LocalDateTime;
import java.util.regex.Pattern;

import com.youngs.devilsignup.common.GameStateException;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * 가입 신청서. 아이디 단계에서 만들어지고, 게임을 통과할 때마다 칸이 하나씩 채워진다.
 * 게임 번호를 같이 저장해서 한 게임으로 두 번 칸을 열지 못하게 한다.
 */
@Entity
@Table(name = "signups")
public class Signup {

    private static final Pattern USERNAME = Pattern.compile("[a-z0-9]{4,12}");
    private static final int MIN_PASSWORD = 8;
    private static final int MAX_PASSWORD = 30;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "public_id", nullable = false, length = 36)
    private String publicId;

    @Column(nullable = false, length = 12)
    private String username;

    @Column(name = "password_hash", length = 60)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    private SignupStatus status;

    @Column(name = "memory_poker_game_id", nullable = false)
    private Long memoryPokerGameId;

    @Column(name = "formula_game_id")
    private Long formulaGameId;

    @Column(name = "soul_scale_game_id")
    private Long soulScaleGameId;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    protected Signup() {
    }

    public Signup(String publicId, String username, Long memoryPokerGameId, LocalDateTime createdAt) {
        if (username == null || !USERNAME.matcher(username).matches()) {
            throw new IllegalArgumentException("아이디는 영어 소문자와 숫자 4~12자여야 합니다");
        }
        this.publicId = publicId;
        this.username = username;
        this.status = SignupStatus.IN_PROGRESS;
        this.memoryPokerGameId = memoryPokerGameId;
        this.createdAt = createdAt;
    }

    /** 비밀번호 규칙을 확인한다. 암호화하기 전의 원래 비밀번호로 확인해야 해서 따로 둔다. */
    public static void checkPasswordRule(String rawPassword) {
        if (rawPassword == null || rawPassword.length() < MIN_PASSWORD || rawPassword.length() > MAX_PASSWORD) {
            throw new IllegalArgumentException("비밀번호는 " + MIN_PASSWORD + "~" + MAX_PASSWORD + "자여야 합니다");
        }
    }

    public void setPassword(String passwordHash, Long formulaGameId) {
        if (this.passwordHash != null) {
            throw new GameStateException("이미 비밀번호를 설정했습니다");
        }
        this.passwordHash = passwordHash;
        this.formulaGameId = formulaGameId;
    }

    /** 결제 수단으로 영혼을 등록한다. 비밀번호를 정한 뒤에만 할 수 있다. */
    public void registerSoul(Long soulScaleGameId) {
        if (passwordHash == null) {
            throw new GameStateException("비밀번호를 먼저 정해야 합니다");
        }
        if (this.soulScaleGameId != null) {
            throw new GameStateException("이미 영혼을 등록했습니다");
        }
        this.soulScaleGameId = soulScaleGameId;
    }

    /** 보스에 도전할 수 있는지 확인한다. 영혼까지 등록했고 아직 완료하지 않은 신청서만 된다. */
    public void checkReadyForBoss() {
        if (status == SignupStatus.COMPLETED) {
            throw new GameStateException("이미 가입을 완료했습니다");
        }
        if (soulScaleGameId == null) {
            throw new GameStateException("영혼을 먼저 등록해야 합니다");
        }
    }

    /** 보스를 이긴 뒤 가입을 완료한다. */
    public void complete(LocalDateTime now) {
        checkReadyForBoss();
        status = SignupStatus.COMPLETED;
        completedAt = now;
    }

    public SignupStep getNextStep() {
        if (passwordHash == null) {
            return SignupStep.PASSWORD;
        }
        return soulScaleGameId == null ? SignupStep.PAYMENT : SignupStep.FINAL;
    }

    public Long getId() {
        return id;
    }

    public String getPublicId() {
        return publicId;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public SignupStatus getStatus() {
        return status;
    }

    public Long getMemoryPokerGameId() {
        return memoryPokerGameId;
    }

    public Long getFormulaGameId() {
        return formulaGameId;
    }

    public Long getSoulScaleGameId() {
        return soulScaleGameId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }
}
