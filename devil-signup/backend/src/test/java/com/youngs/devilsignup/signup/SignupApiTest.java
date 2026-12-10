package com.youngs.devilsignup.signup;

import static com.youngs.devilsignup.poker.TestCards.cards;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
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
import com.youngs.devilsignup.soulscale.SoulDifficulty;
import com.youngs.devilsignup.soulscale.SoulScaleGame;
import com.youngs.devilsignup.soulscale.SoulScaleGameRepository;

/** 게임을 통과해야 신청서 칸이 열리는지, HTTP부터 DB까지 확인한다. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class SignupApiTest {

    private static final LocalDateTime T0 = LocalDateTime.of(2026, 12, 11, 10, 0);

    /** 0번 3S + 1번 3H → 원페어. 쉬움은 원페어면 통과다. */
    private static final Board BOARD = new Board(
            cards("3S 3H 4S 4H 5S 5H 6S 6H 8S 8H 9S 9H 10S 10H 7D KC"),
            cards("2S 7H KD"));

    /** 테스트끼리 DB를 같이 쓰므로 아이디가 겹치지 않게 번호를 붙인다. */
    private static final AtomicInteger SEQUENCE = new AtomicInteger((int) (System.nanoTime() % 100_000));

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private SignupRepository signupRepository;

    @Autowired
    private MemoryPokerGameRepository memoryPokerGameRepository;

    @Autowired
    private FormulaGameRepository formulaGameRepository;

    @Autowired
    private SoulScaleGameRepository soulScaleGameRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void 메모리_포커를_통과하면_아이디를_저장하고_신청서_번호를_준다() throws Exception {
        String username = uniqueUsername();

        start(passedMemoryPoker(), username)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.signupId").value(org.hamcrest.Matchers.hasLength(36)))
                .andExpect(jsonPath("$.username").value(username))
                .andExpect(jsonPath("$.nextStep").value("PASSWORD"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void 통과하지_않은_게임으로는_아이디를_정할_수_없다() throws Exception {
        MemoryPokerGame playing = memoryPokerGameRepository.save(new MemoryPokerGame(Difficulty.EASY, BOARD, T0));

        start(playing.getId(), uniqueUsername())
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("메모리 포커를 통과해야 아이디를 정할 수 있습니다"));
    }

    @Test
    void 한_게임으로_두_번_가입할_수_없다() throws Exception {
        long gameId = passedMemoryPoker();
        start(gameId, uniqueUsername()).andExpect(status().isCreated());

        start(gameId, uniqueUsername())
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("이미 사용한 게임입니다"));
    }

    @Test
    void 이미_있는_아이디는_쓸_수_없다() throws Exception {
        String username = uniqueUsername();
        start(passedMemoryPoker(), username).andExpect(status().isCreated());

        start(passedMemoryPoker(), username)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("이미 사용 중인 아이디입니다"));
    }

    @Test
    void 아이디_형식이_틀리면_400() throws Exception {
        start(passedMemoryPoker(), "Devil!")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("아이디는 영어 소문자와 숫자 4~12자여야 합니다"));
    }

    @Test
    void 없는_게임은_404() throws Exception {
        start(999_999L, uniqueUsername()).andExpect(status().isNotFound());
    }

    @Test
    void 수식_신호등을_통과하면_비밀번호를_암호화해서_저장한다() throws Exception {
        String signupId = startedSignupId();

        setPassword(signupId, passedFormula(), "devil-pass-123")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nextStep").value("PAYMENT"))
                .andExpect(jsonPath("$.password").doesNotExist());

        String hash = signupRepository.findByPublicId(signupId).orElseThrow().getPasswordHash();
        assertThat(hash).isNotEqualTo("devil-pass-123").startsWith("$2");
        assertThat(passwordEncoder.matches("devil-pass-123", hash)).isTrue();
    }

    @Test
    void 비밀번호_규칙이_틀리면_400() throws Exception {
        setPassword(startedSignupId(), passedFormula(), "short")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("비밀번호는 8~30자여야 합니다"));
    }

    @Test
    void 통과하지_않은_수식_신호등으로는_비밀번호를_정할_수_없다() throws Exception {
        FormulaGame playing = formulaGameRepository.save(
                new FormulaGame(FormulaDifficulty.NORMAL, Equation.parse("3*4=12"), T0));

        setPassword(startedSignupId(), playing.getId(), "devil-pass-123")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("수식 신호등을 통과해야 비밀번호를 정할 수 있습니다"));
    }

    @Test
    void 비밀번호는_한_번만_정할_수_있다() throws Exception {
        String signupId = startedSignupId();
        setPassword(signupId, passedFormula(), "devil-pass-123").andExpect(status().isOk());

        setPassword(signupId, passedFormula(), "another-pass-1")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("이미 비밀번호를 설정했습니다"));
    }

    @Test
    void 없는_신청서는_404() throws Exception {
        setPassword("00000000-0000-0000-0000-000000000000", passedFormula(), "devil-pass-123")
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("가입 신청서를 찾을 수 없습니다"));
    }

    @Test
    void 저울_게임을_통과하고_동의하면_영혼을_등록한다() throws Exception {
        String signupId = signupWithPassword();

        registerSoul(signupId, passedSoulScale(), true)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nextStep").value("FINAL"));
    }

    @Test
    void 동의하지_않으면_영혼을_등록할_수_없다() throws Exception {
        registerSoul(signupWithPassword(), passedSoulScale(), false)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("영혼 등록에 동의해야 합니다"));
    }

    @Test
    void 통과하지_않은_저울_게임으로는_영혼을_등록할_수_없다() throws Exception {
        SoulScaleGame playing = soulScaleGameRepository.save(
                new SoulScaleGame(SoulDifficulty.EASY, List.of(5, 7, 9), T0));

        registerSoul(signupWithPassword(), playing.getId(), true)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("저울 게임을 통과해야 영혼을 등록할 수 있습니다"));
    }

    @Test
    void 비밀번호_없이_영혼을_등록할_수_없다() throws Exception {
        registerSoul(startedSignupId(), passedSoulScale(), true)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("비밀번호를 먼저 정해야 합니다"));
    }

    private long passedMemoryPoker() {
        MemoryPokerGame game = new MemoryPokerGame(Difficulty.EASY, BOARD, T0);
        game.reveal(T0.plusSeconds(20));
        game.attempt(0, 1, T0.plusSeconds(25));
        return memoryPokerGameRepository.save(game).getId();
    }

    private long passedFormula() {
        FormulaGame game = new FormulaGame(FormulaDifficulty.NORMAL, Equation.parse("3*4=12"), T0);
        game.guess("3*4=12");
        return formulaGameRepository.save(game).getId();
    }

    private long passedSoulScale() {
        SoulScaleGame game = new SoulScaleGame(SoulDifficulty.EASY, List.of(5, 7, 9), T0);
        game.submit(List.of(5, 7, 9));
        return soulScaleGameRepository.save(game).getId();
    }

    private String signupWithPassword() throws Exception {
        String signupId = startedSignupId();
        setPassword(signupId, passedFormula(), "devil-pass-123").andExpect(status().isOk());
        return signupId;
    }

    private String startedSignupId() throws Exception {
        String body = start(passedMemoryPoker(), uniqueUsername()).andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.signupId");
    }

    private static String uniqueUsername() {
        return "user" + SEQUENCE.incrementAndGet();
    }

    private ResultActions start(long memoryPokerGameId, String username) throws Exception {
        return mockMvc.perform(post("/api/signups")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"memoryPokerGameId\":" + memoryPokerGameId + ",\"username\":\"" + username + "\"}"));
    }

    private ResultActions registerSoul(String signupId, long soulScaleGameId, boolean agreed) throws Exception {
        return mockMvc.perform(put("/api/signups/" + signupId + "/soul")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"soulScaleGameId\":" + soulScaleGameId + ",\"agreed\":" + agreed + "}"));
    }

    private ResultActions setPassword(String signupId, long formulaGameId, String password) throws Exception {
        return mockMvc.perform(put("/api/signups/" + signupId + "/password")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"formulaGameId\":" + formulaGameId + ",\"password\":\"" + password + "\"}"));
    }
}
