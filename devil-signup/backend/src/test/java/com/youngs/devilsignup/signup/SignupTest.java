package com.youngs.devilsignup.signup;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.youngs.devilsignup.common.GameStateException;

class SignupTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 11, 10, 0);

    private Signup newSignup(String username) {
        return new Signup("6f1c1a52-6c55-4b55-9f39-4b9b2e7e1c11", username, 1L, NOW);
    }

    @Test
    void 아이디로_신청서를_만들면_다음은_비밀번호_단계다() {
        Signup signup = newSignup("devil666");

        assertThat(signup.getUsername()).isEqualTo("devil666");
        assertThat(signup.getStatus()).isEqualTo(SignupStatus.IN_PROGRESS);
        assertThat(signup.getNextStep()).isEqualTo(SignupStep.PASSWORD);
        assertThat(signup.getPasswordHash()).isNull();
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc", "abcdefghijklm", "Devil", "devil_1", "악마아이디", "dev il"})
    void 아이디는_영어_소문자와_숫자_4에서_12자다(String username) {
        assertThatThrownBy(() -> newSignup(username))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("아이디는 영어 소문자와 숫자 4~12자여야 합니다");
    }

    @Test
    void 비밀번호를_정하면_다음은_결제_수단_단계다() {
        Signup signup = newSignup("devil666");

        signup.setPassword("$2a$10$hash", 7L);

        assertThat(signup.getPasswordHash()).isEqualTo("$2a$10$hash");
        assertThat(signup.getFormulaGameId()).isEqualTo(7L);
        assertThat(signup.getNextStep()).isEqualTo(SignupStep.PAYMENT);
    }

    @Test
    void 비밀번호는_한_번만_정할_수_있다() {
        Signup signup = newSignup("devil666");
        signup.setPassword("$2a$10$hash", 7L);

        assertThatThrownBy(() -> signup.setPassword("$2a$10$other", 8L))
                .isInstanceOf(GameStateException.class)
                .hasMessage("이미 비밀번호를 설정했습니다");
    }

    @ParameterizedTest
    @ValueSource(strings = {"short", "1234567", "this-password-is-way-too-long-1"})
    void 비밀번호는_8에서_30자다(String password) {
        assertThatThrownBy(() -> Signup.checkPasswordRule(password))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("비밀번호는 8~30자여야 합니다");
    }

    @Test
    void 규칙에_맞는_비밀번호는_통과한다() {
        assertThatCode(() -> Signup.checkPasswordRule("12345678")).doesNotThrowAnyException();
        assertThatCode(() -> Signup.checkPasswordRule("a".repeat(30))).doesNotThrowAnyException();
    }

    @Test
    void 영혼을_등록하면_다음은_최종_가입_단계다() {
        Signup signup = newSignup("devil666");
        signup.setPassword("$2a$10$hash", 7L);

        signup.registerSoul(9L);

        assertThat(signup.getSoulScaleGameId()).isEqualTo(9L);
        assertThat(signup.getNextStep()).isEqualTo(SignupStep.FINAL);
    }

    @Test
    void 비밀번호를_정하기_전에는_영혼을_등록할_수_없다() {
        Signup signup = newSignup("devil666");

        assertThatThrownBy(() -> signup.registerSoul(9L))
                .isInstanceOf(GameStateException.class)
                .hasMessage("비밀번호를 먼저 정해야 합니다");
    }

    @Test
    void 영혼은_한_번만_등록할_수_있다() {
        Signup signup = newSignup("devil666");
        signup.setPassword("$2a$10$hash", 7L);
        signup.registerSoul(9L);

        assertThatThrownBy(() -> signup.registerSoul(10L))
                .isInstanceOf(GameStateException.class)
                .hasMessage("이미 영혼을 등록했습니다");
    }

    @Test
    void 영혼까지_등록하면_가입을_완료할_수_있다() {
        Signup signup = signupWithSoul();

        signup.complete(NOW.plusMinutes(5));

        assertThat(signup.getStatus()).isEqualTo(SignupStatus.COMPLETED);
        assertThat(signup.getCompletedAt()).isEqualTo(NOW.plusMinutes(5));
    }

    @Test
    void 영혼을_등록하기_전에는_완료할_수_없다() {
        Signup signup = newSignup("devil666");
        signup.setPassword("$2a$10$hash", 7L);

        assertThatThrownBy(() -> signup.complete(NOW))
                .isInstanceOf(GameStateException.class)
                .hasMessage("영혼을 먼저 등록해야 합니다");
    }

    @Test
    void 가입은_한_번만_완료할_수_있다() {
        Signup signup = signupWithSoul();
        signup.complete(NOW);

        assertThatThrownBy(() -> signup.complete(NOW.plusMinutes(1)))
                .isInstanceOf(GameStateException.class)
                .hasMessage("이미 가입을 완료했습니다");
    }

    private Signup signupWithSoul() {
        Signup signup = newSignup("devil666");
        signup.setPassword("$2a$10$hash", 7L);
        signup.registerSoul(9L);
        return signup;
    }
}
