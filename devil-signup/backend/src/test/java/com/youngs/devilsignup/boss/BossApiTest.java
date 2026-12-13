package com.youngs.devilsignup.boss;

import static com.youngs.devilsignup.poker.TestCards.cards;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.jayway.jsonpath.JsonPath;
import com.youngs.devilsignup.TestcontainersConfiguration;
import com.youngs.devilsignup.formula.Equation;
import com.youngs.devilsignup.formula.FormulaDifficulty;
import com.youngs.devilsignup.formula.FormulaGame;
import com.youngs.devilsignup.formula.FormulaGameRepository;
import com.youngs.devilsignup.memorypoker.Difficulty;
import com.youngs.devilsignup.memorypoker.MemoryPokerGame;
import com.youngs.devilsignup.memorypoker.MemoryPokerGameRepository;
import com.youngs.devilsignup.poker.Board;
import com.youngs.devilsignup.signup.Signup;
import com.youngs.devilsignup.signup.SignupRepository;
import com.youngs.devilsignup.signup.SignupStatus;
import com.youngs.devilsignup.soulscale.SoulDifficulty;
import com.youngs.devilsignup.soulscale.SoulScaleGame;
import com.youngs.devilsignup.soulscale.SoulScaleGameRepository;

/** 보스를 이겨야 가입이 완료되는지 HTTP부터 DB까지 확인한다. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class BossApiTest {

    private static final LocalDateTime T0 = LocalDateTime.of(2026, 12, 13, 10, 0);
    private static final Board BOARD = new Board(
            cards("3S 3H 4S 4H 5S 5H 6S 6H 8S 8H 9S 9H 10S 10H 7D KC"),
            cards("2S 7H KD"));

    /** 0번 9, 1번 8, 2번 4 → 21 */
    private static final List<Integer> CARDS = List.of(9, 8, 4, 1, 2, 3, 5, 6, 7);
    private static final String WIN = "[0,1,2]";
    private static final String LOSE = "[0,1,3]";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BossGameRepository bossGameRepository;

    @Autowired
    private SignupRepository signupRepository;

    @Autowired
    private MemoryPokerGameRepository memoryPokerGameRepository;

    @Autowired
    private FormulaGameRepository formulaGameRepository;

    @Autowired
    private SoulScaleGameRepository soulScaleGameRepository;

    @Test
    void 보스를_시작하면_외울_카드_9장과_규칙을_준다() throws Exception {
        start(signupWithSoul().getPublicId())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.gameId").isNumber())
                .andExpect(jsonPath("$.cards.length()").value(9))
                .andExpect(jsonPath("$.memorizeSeconds").value(10))
                .andExpect(jsonPath("$.pickCount").value(3))
                .andExpect(jsonPath("$.target").value(21))
                .andExpect(jsonPath("$.maxAttempts").value(3));
    }

    @Test
    void 외우는_시간에_고르면_409() throws Exception {
        String signupId = signupWithSoul().getPublicId();
        String body = start(signupId).andReturn().getResponse().getContentAsString();
        long gameId = ((Number) JsonPath.read(body, "$.gameId")).longValue();

        attempt(signupId, gameId, WIN)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("아직 외우는 시간입니다"));
    }

    @Test
    void 틀리면_합과_남은_기회만_알려준다() throws Exception {
        Signup signup = signupWithSoul();

        attempt(signup.getPublicId(), memorizedGame(signup), LOSE)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.attemptNumber").value(1))
                .andExpect(jsonPath("$.sum").value(18))
                .andExpect(jsonPath("$.remainingAttempts").value(2))
                .andExpect(jsonPath("$.status").value("PLAYING"))
                .andExpect(jsonPath("$.cards").doesNotExist());
    }

    @Test
    void 이기면_가입이_완료되고_걸린_시간을_알려준다() throws Exception {
        Signup signup = signupWithSoul();
        attempt(signup.getPublicId(), memorizedGame(signup), WIN)
                .andExpect(jsonPath("$.status").value("PASSED"));

        complete(signup.getPublicId())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value(signup.getUsername()))
                .andExpect(jsonPath("$.elapsedSeconds").isNumber());

        Signup saved = signupRepository.findByPublicId(signup.getPublicId()).orElseThrow();
        assertThat(saved.getStatus()).isEqualTo(SignupStatus.COMPLETED);
        assertThat(saved.getCompletedAt()).isNotNull();
    }

    @Test
    void 이기기_전에는_가입을_완료할_수_없다() throws Exception {
        Signup signup = signupWithSoul();
        expectNotWon(complete(signup.getPublicId()));

        attempt(signup.getPublicId(), memorizedGame(signup), LOSE);
        expectNotWon(complete(signup.getPublicId()));
    }

    @Test
    void 세_번_틀려도_새_판으로_다시_도전할_수_있다() throws Exception {
        Signup signup = signupWithSoul();
        long lost = memorizedGame(signup);
        attempt(signup.getPublicId(), lost, LOSE);
        attempt(signup.getPublicId(), lost, LOSE);
        attempt(signup.getPublicId(), lost, LOSE).andExpect(jsonPath("$.status").value("FAILED"));

        start(signup.getPublicId()).andExpect(status().isCreated());
        attempt(signup.getPublicId(), memorizedGame(signup), WIN).andExpect(jsonPath("$.status").value("PASSED"));
        complete(signup.getPublicId()).andExpect(status().isOk());
    }

    @Test
    void 남의_보스_게임은_쓸_수_없다() throws Exception {
        long othersGame = memorizedGame(signupWithSoul());

        attempt(signupWithSoul().getPublicId(), othersGame, WIN).andExpect(status().isNotFound());
    }

    @Test
    void 영혼을_등록하기_전에는_보스에_도전할_수_없다() throws Exception {
        Signup signup = newSignup();
        signup.setPassword("$2a$10$hash", passedFormula());
        signupRepository.save(signup);

        start(signup.getPublicId())
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("영혼을 먼저 등록해야 합니다"));
    }

    @Test
    void 가입을_완료한_뒤에는_다시_도전하거나_완료할_수_없다() throws Exception {
        Signup signup = signupWithSoul();
        attempt(signup.getPublicId(), memorizedGame(signup), WIN);
        complete(signup.getPublicId()).andExpect(status().isOk());

        complete(signup.getPublicId())
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("이미 가입을 완료했습니다"));
        start(signup.getPublicId())
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("이미 가입을 완료했습니다"));
    }

    @Test
    void 없는_신청서는_404() throws Exception {
        start(UUID.randomUUID().toString()).andExpect(status().isNotFound());
        complete(UUID.randomUUID().toString()).andExpect(status().isNotFound());
    }

    private void expectNotWon(ResultActions result) throws Exception {
        result.andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("보스를 이겨야 가입을 완료할 수 있습니다"));
    }

    /** 외우는 시간이 이미 지난 게임. 테스트에서 10초를 기다리지 않으려고 직접 저장한다. */
    private long memorizedGame(Signup signup) {
        return bossGameRepository.save(new BossGame(signup.getId(), CARDS, LocalDateTime.now().minusMinutes(1))).getId();
    }

    private Signup signupWithSoul() {
        Signup signup = newSignup();
        signup.setPassword("$2a$10$hash", passedFormula());
        SoulScaleGame soul = new SoulScaleGame(SoulDifficulty.EASY, List.of(5, 7, 9), T0);
        soul.submit(List.of(5, 7, 9));
        signup.registerSoul(soulScaleGameRepository.save(soul).getId());
        return signupRepository.save(signup);
    }

    private Signup newSignup() {
        MemoryPokerGame game = new MemoryPokerGame(Difficulty.EASY, BOARD, T0);
        game.reveal(T0.plusSeconds(20));
        game.attempt(0, 1, T0.plusSeconds(25));
        String publicId = UUID.randomUUID().toString();
        // 테스트끼리 DB를 같이 쓰므로 UUID 앞부분으로 겹치지 않는 아이디를 만든다.
        String username = "boss" + publicId.substring(0, 8);
        return new Signup(publicId, username, memoryPokerGameRepository.save(game).getId(), T0.plusSeconds(30));
    }

    private long passedFormula() {
        FormulaGame game = new FormulaGame(FormulaDifficulty.NORMAL, Equation.parse("3*4=12"), T0);
        game.guess("3*4=12");
        return formulaGameRepository.save(game).getId();
    }

    private ResultActions start(String signupId) throws Exception {
        return mockMvc.perform(post("/api/signups/" + signupId + "/boss/games"));
    }

    private ResultActions attempt(String signupId, long gameId, String positions) throws Exception {
        return mockMvc.perform(post("/api/signups/" + signupId + "/boss/games/" + gameId + "/attempts")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"positions\":" + positions + "}"));
    }

    private ResultActions complete(String signupId) throws Exception {
        return mockMvc.perform(post("/api/signups/" + signupId + "/complete"));
    }
}
