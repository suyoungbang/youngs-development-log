package com.youngs.devilsignup.formula;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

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

/** HTTP 요청부터 DB까지 전부 띄워서 수식 신호등 API가 약속대로 동작하는지 확인한다. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class FormulaApiTest {

    private static final String GAMES = "/api/formula/games";

    /** 보통 난이도(6칸)의 참인 등식들. 정답과 다른 것을 골라 일부러 틀린다. */
    private static final List<String> SIX_CELL_EQUATIONS = List.of("3*4=12", "12/2=6", "2*9=18");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private FormulaGameRepository repository;

    @Test
    void 게임을_시작하면_칸_수와_기회만_알려주고_정답은_주지_않는다() throws Exception {
        start("NORMAL")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.gameId").isNumber())
                .andExpect(jsonPath("$.difficulty").value("NORMAL"))
                .andExpect(jsonPath("$.length").value(6))
                .andExpect(jsonPath("$.maxGuesses").value(6))
                .andExpect(jsonPath("$.answer").doesNotExist());
    }

    @Test
    void 난이도마다_칸_수가_다르다() throws Exception {
        start("EASY").andExpect(jsonPath("$.length").value(5));
        start("HARD").andExpect(jsonPath("$.length").value(7));
    }

    @Test
    void 틀리면_색과_남은_기회를_알려주고_정답은_숨긴다() throws Exception {
        long gameId = startedGameId();

        guess(gameId, wrongGuess(gameId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.guessNumber").value(1))
                .andExpect(jsonPath("$.signals", hasSize(6)))
                .andExpect(jsonPath("$.remainingGuesses").value(5))
                .andExpect(jsonPath("$.status").value("PLAYING"))
                .andExpect(jsonPath("$.answer").value(nullValue()));
    }

    @Test
    void 정답을_맞히면_통과하고_정답을_알려준다() throws Exception {
        long gameId = startedGameId();
        String answer = repository.findById(gameId).orElseThrow().getAnswer();

        guess(gameId, answer)
                .andExpect(jsonPath("$.signals", contains("GREEN", "GREEN", "GREEN", "GREEN", "GREEN", "GREEN")))
                .andExpect(jsonPath("$.status").value("PASSED"))
                .andExpect(jsonPath("$.answer").value(answer));
    }

    @Test
    void 참이_아닌_등식은_400과_이유를_주고_기회를_쓰지_않는다() throws Exception {
        long gameId = startedGameId();

        guess(gameId, "3*4=13")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("등식이 참이 아닙니다. 왼쪽은 12입니다"));

        guess(gameId, wrongGuess(gameId)).andExpect(jsonPath("$.guessNumber").value(1));
    }

    @Test
    void 여섯_번_틀리면_실패하고_정답을_알려주며_더는_추측할_수_없다() throws Exception {
        long gameId = startedGameId();
        String wrong = wrongGuess(gameId);
        for (int i = 0; i < 5; i++) {
            guess(gameId, wrong);
        }

        guess(gameId, wrong)
                .andExpect(jsonPath("$.status").value("FAILED"))
                .andExpect(jsonPath("$.remainingGuesses").value(0))
                .andExpect(jsonPath("$.answer").isString());

        guess(gameId, wrong)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("이미 끝난 게임입니다"));
    }

    @Test
    void 없는_게임은_404() throws Exception {
        guess(999_999L, "3*4=12").andExpect(status().isNotFound());
    }

    @Test
    void 없는_난이도나_빈_추측은_400() throws Exception {
        start("IMPOSSIBLE").andExpect(status().isBadRequest());
        guess(startedGameId(), "").andExpect(status().isBadRequest());
    }

    private long startedGameId() throws Exception {
        String body = start("NORMAL").andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.gameId")).longValue();
    }

    private String wrongGuess(long gameId) {
        String answer = repository.findById(gameId).orElseThrow().getAnswer();
        return SIX_CELL_EQUATIONS.stream().filter(e -> !e.equals(answer)).findFirst().orElseThrow();
    }

    private ResultActions start(String difficulty) throws Exception {
        return mockMvc.perform(post(GAMES)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"difficulty\":\"" + difficulty + "\"}"));
    }

    private ResultActions guess(long gameId, String guess) throws Exception {
        return mockMvc.perform(post(GAMES + "/" + gameId + "/guesses")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"guess\":\"" + guess + "\"}"));
    }
}
