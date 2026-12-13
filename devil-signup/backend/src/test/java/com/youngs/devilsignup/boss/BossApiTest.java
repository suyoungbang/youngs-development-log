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
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.support.TransactionTemplate;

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
import com.youngs.devilsignup.poker.HandEvaluator;
import com.youngs.devilsignup.signup.Signup;
import com.youngs.devilsignup.signup.SignupRepository;
import com.youngs.devilsignup.signup.SignupStatus;
import com.youngs.devilsignup.soulscale.SoulDifficulty;
import com.youngs.devilsignup.soulscale.SoulScaleGame;
import com.youngs.devilsignup.soulscale.SoulScaleGameRepository;

/** 보스가 게임을 순서대로 내주고, 다 이겨야 가입이 완료되는지 HTTP부터 DB까지 확인한다. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class BossApiTest {

    private static final LocalDateTime T0 = LocalDateTime.of(2026, 12, 13, 10, 0);
    private static final Board BOARD = new Board(
            cards("3S 3H 4S 4H 5S 5H 6S 6H 8S 8H 9S 9H 10S 10H 7D KC"),
            cards("2S 7H KD"));

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TransactionTemplate transaction;

    @Autowired
    private SignupRepository signupRepository;

    @Autowired
    private MemoryPokerGameRepository memoryPokerGameRepository;

    @Autowired
    private FormulaGameRepository formulaGameRepository;

    @Autowired
    private SoulScaleGameRepository soulScaleGameRepository;

    @Test
    void 처음에는_쉬움_메모리_포커를_내준다() throws Exception {
        nextGame(signupWithSoul())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.stage").value("MEMORY_POKER"))
                .andExpect(jsonPath("$.game.gameId").isNumber())
                .andExpect(jsonPath("$.game.difficulty").value("EASY"))
                .andExpect(jsonPath("$.game.cards.length()").value(16));
    }

    @Test
    void 이길_때마다_다음_게임을_내주고_정답은_보내지_않는다() throws Exception {
        String signupId = signupWithSoul();

        passMemoryPoker(gameId(nextGame(signupId)));

        ResultActions formula = nextGame(signupId)
                .andExpect(jsonPath("$.stage").value("FORMULA"))
                .andExpect(jsonPath("$.game.difficulty").value("EASY"))
                .andExpect(jsonPath("$.game.length").value(5))
                .andExpect(jsonPath("$.game.answer").doesNotExist());
        passFormula(gameId(formula));

        nextGame(signupId)
                .andExpect(jsonPath("$.stage").value("SOUL_SCALE"))
                .andExpect(jsonPath("$.game.difficulty").value("EASY"))
                .andExpect(jsonPath("$.game.pieces").value(3))
                .andExpect(jsonPath("$.game.weights").doesNotExist());
    }

    @Test
    void 실패하면_그_게임만_새_문제로_다시_내준다() throws Exception {
        String signupId = signupWithSoul();
        passMemoryPoker(gameId(nextGame(signupId)));
        long failed = gameId(nextGame(signupId));
        failFormula(failed);

        ResultActions retry = nextGame(signupId).andExpect(jsonPath("$.stage").value("FORMULA"));

        assertThat(gameId(retry)).isNotEqualTo(failed);
    }

    @Test
    void 세_게임을_다_이기면_가입이_완료되고_걸린_시간을_알려준다() throws Exception {
        String signupId = signupWithSoul();
        winAll(signupId);

        complete(signupId)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value(find(signupId).getUsername()))
                .andExpect(jsonPath("$.elapsedSeconds").isNumber());

        Signup signup = find(signupId);
        assertThat(signup.getStatus()).isEqualTo(SignupStatus.COMPLETED);
        assertThat(signup.getCompletedAt()).isNotNull();
    }

    @Test
    void 보스를_다_이기기_전에는_가입을_완료할_수_없다() throws Exception {
        String signupId = signupWithSoul();
        expectNotCleared(complete(signupId));

        passMemoryPoker(gameId(nextGame(signupId)));
        expectNotCleared(complete(signupId));

        passFormula(gameId(nextGame(signupId)));
        nextGame(signupId);
        expectNotCleared(complete(signupId));
    }

    @Test
    void 영혼을_등록하기_전에는_보스에_도전할_수_없다() throws Exception {
        Signup signup = newSignup();
        signup.setPassword("$2a$10$hash", passedFormula());
        signupRepository.save(signup);

        nextGame(signup.getPublicId())
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("영혼을 먼저 등록해야 합니다"));
    }

    @Test
    void 다_이긴_뒤에는_새_게임을_내주지_않는다() throws Exception {
        String signupId = signupWithSoul();
        winAll(signupId);

        nextGame(signupId)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("보스를 이미 이겼습니다"));
    }

    @Test
    void 가입은_한_번만_완료할_수_있다() throws Exception {
        String signupId = signupWithSoul();
        winAll(signupId);
        complete(signupId).andExpect(status().isOk());

        complete(signupId)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("이미 가입을 완료했습니다"));
        nextGame(signupId)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("이미 가입을 완료했습니다"));
    }

    @Test
    void 없는_신청서는_404() throws Exception {
        nextGame(UUID.randomUUID().toString()).andExpect(status().isNotFound());
        complete(UUID.randomUUID().toString()).andExpect(status().isNotFound());
    }

    private void expectNotCleared(ResultActions result) throws Exception {
        result.andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("보스를 이겨야 가입을 완료할 수 있습니다"));
    }

    private void winAll(String signupId) throws Exception {
        passMemoryPoker(gameId(nextGame(signupId)));
        passFormula(gameId(nextGame(signupId)));
        passSoulScale(gameId(nextGame(signupId)));
    }

    private void passMemoryPoker(long gameId) {
        transaction.executeWithoutResult(tx -> {
            MemoryPokerGame game = memoryPokerGameRepository.findById(gameId).orElseThrow();
            LocalDateTime afterMemorizing = game.getCreatedAt().plusSeconds(MemoryPokerGame.MEMORIZE_SECONDS);
            game.reveal(afterMemorizing);
            int[] pair = winningPair(game);
            game.attempt(pair[0], pair[1], afterMemorizing);
        });
    }

    /** 모든 판에는 통과할 수 있는 조합이 있으므로 하나씩 판정해서 찾는다. */
    private static int[] winningPair(MemoryPokerGame game) {
        for (int i = 0; i < 16; i++) {
            for (int j = i + 1; j < 16; j++) {
                if (HandEvaluator.evaluate(game.getBoard().hand(i, j)).compareTo(game.getDifficulty().target()) >= 0) {
                    return new int[] {i, j};
                }
            }
        }
        throw new IllegalStateException("통과할 수 있는 조합이 없습니다");
    }

    private void passFormula(long gameId) {
        transaction.executeWithoutResult(tx -> {
            FormulaGame game = formulaGameRepository.findById(gameId).orElseThrow();
            game.guess(game.getAnswer());
        });
    }

    private void failFormula(long gameId) {
        transaction.executeWithoutResult(tx -> {
            FormulaGame game = formulaGameRepository.findById(gameId).orElseThrow();
            String wrong = game.getAnswer().equals("1+2=3") ? "2+1=3" : "1+2=3";
            for (int i = 0; i < FormulaGame.MAX_GUESSES; i++) {
                game.guess(wrong);
            }
        });
    }

    private void passSoulScale(long gameId) {
        transaction.executeWithoutResult(tx -> {
            SoulScaleGame game = soulScaleGameRepository.findById(gameId).orElseThrow();
            game.submit(game.getWeights());
        });
    }

    private String signupWithSoul() {
        Signup signup = newSignup();
        signup.setPassword("$2a$10$hash", passedFormula());
        SoulScaleGame soul = new SoulScaleGame(SoulDifficulty.EASY, List.of(5, 7, 9), T0);
        soul.submit(List.of(5, 7, 9));
        signup.registerSoul(soulScaleGameRepository.save(soul).getId());
        return signupRepository.save(signup).getPublicId();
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

    private Signup find(String signupId) {
        return signupRepository.findByPublicId(signupId).orElseThrow();
    }

    private ResultActions nextGame(String signupId) throws Exception {
        return mockMvc.perform(post("/api/signups/" + signupId + "/boss/games"));
    }

    private ResultActions complete(String signupId) throws Exception {
        return mockMvc.perform(post("/api/signups/" + signupId + "/complete"));
    }

    private static long gameId(ResultActions result) throws Exception {
        String body = result.andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.game.gameId")).longValue();
    }
}
