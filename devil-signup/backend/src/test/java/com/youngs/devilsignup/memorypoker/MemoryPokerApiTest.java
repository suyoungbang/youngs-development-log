package com.youngs.devilsignup.memorypoker;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Duration;
import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.jayway.jsonpath.JsonPath;
import com.youngs.devilsignup.TestcontainersConfiguration;
import com.youngs.devilsignup.poker.Board;
import com.youngs.devilsignup.poker.HandEvaluator;

/** HTTP 요청부터 DB까지 전부 띄워서 API가 약속대로 동작하는지 확인한다. */
@SpringBootTest
@AutoConfigureMockMvc
@Import({TestcontainersConfiguration.class, MemoryPokerApiTest.ClockConfig.class})
class MemoryPokerApiTest {

    private static final String GAMES = "/api/memory-poker/games";

    @TestConfiguration(proxyBeanMethods = false)
    static class ClockConfig {

        /** 진짜 시계 대신 이 시계를 쓴다(@Primary). */
        @Bean
        @Primary
        MovableClock movableClock() {
            return new MovableClock(Instant.parse("2026-12-10T03:00:00Z"));
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MovableClock clock;

    @Autowired
    private MemoryPokerGameRepository repository;

    @Test
    void 게임을_시작하면_외울_카드_16장을_주고_공개_카드는_주지_않는다() throws Exception {
        start("NORMAL")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.gameId").isNumber())
                .andExpect(jsonPath("$.difficulty").value("NORMAL"))
                .andExpect(jsonPath("$.target").value("TWO_PAIR"))
                .andExpect(jsonPath("$.cards", hasSize(16)))
                .andExpect(jsonPath("$.cards[0].rank").isString())
                .andExpect(jsonPath("$.cards[0].suit").isString())
                .andExpect(jsonPath("$.memorizeSeconds").value(20))
                .andExpect(jsonPath("$.maxAttempts").value(3))
                .andExpect(jsonPath("$.previewCard.rank").isString())
                .andExpect(jsonPath("$.publicCards").doesNotExist());
    }

    @Test
    void 쉬움과_어려움은_미리보기_카드가_없다() throws Exception {
        start("EASY").andExpect(jsonPath("$.previewCard").value(nullValue()));
        start("HARD").andExpect(jsonPath("$.previewCard").value(nullValue()));
    }

    @Test
    void 없는_난이도면_400() throws Exception {
        mockMvc.perform(post(GAMES).contentType(MediaType.APPLICATION_JSON).content("{\"difficulty\":\"DEVIL\"}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post(GAMES).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void 외우는_시간이_끝나기_전에_공개_카드를_달라고_하면_409() throws Exception {
        long gameId = startAndGetId("EASY");
        clock.advance(Duration.ofSeconds(19));

        reveal(gameId)
                .andExpect(status().isConflict())
                .andExpect(header().string("Content-Type", MediaType.APPLICATION_PROBLEM_JSON_VALUE))
                .andExpect(jsonPath("$.detail").value("아직 외우는 시간입니다"));
    }

    @Test
    void 외우는_시간이_끝나면_공개_카드_3장을_준다() throws Exception {
        long gameId = startAndGetId("NORMAL");
        clock.advance(Duration.ofSeconds(20));

        reveal(gameId)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.publicCards", hasSize(3)));
    }

    @Test
    void 공개_카드를_받기_전에_고르면_409() throws Exception {
        long gameId = startAndGetId("EASY");

        attempt(gameId, "[0, 1]").andExpect(status().isConflict());
    }

    @Test
    void 고르면_그_자리의_카드와_족보와_남은_기회를_준다() throws Exception {
        long gameId = revealedGame("EASY");

        attempt(gameId, "[0, 1]")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.attemptNumber").value(1))
                .andExpect(jsonPath("$.positions[0]").value(0))
                .andExpect(jsonPath("$.positions[1]").value(1))
                .andExpect(jsonPath("$.cards", hasSize(2)))
                .andExpect(jsonPath("$.handRank").isString())
                .andExpect(jsonPath("$.passed").isBoolean())
                .andExpect(jsonPath("$.remainingAttempts").value(2))
                .andExpect(jsonPath("$.status").isString());
    }

    @Test
    void 통과하는_조합을_고르면_PASSED이고_그_뒤에는_더_고를_수_없다() throws Exception {
        long gameId = revealedGame("NORMAL");
        int[] pair = passingPair(gameId);

        attempt(gameId, "[" + pair[0] + ", " + pair[1] + "]")
                .andExpect(jsonPath("$.passed").value(true))
                .andExpect(jsonPath("$.status").value("PASSED"));
        attempt(gameId, "[" + pair[0] + ", " + pair[1] + "]")
                .andExpect(status().isConflict());
    }

    @Test
    void 위치가_2개가_아니거나_판_밖이거나_같은_자리면_400() throws Exception {
        long gameId = revealedGame("EASY");

        attempt(gameId, "[0]").andExpect(status().isBadRequest());
        attempt(gameId, "[0, 16]").andExpect(status().isBadRequest());
        attempt(gameId, "[-1, 3]").andExpect(status().isBadRequest());
        attempt(gameId, "[3, 3]").andExpect(status().isBadRequest());
        attempt(gameId, "[0, 1]").andExpect(jsonPath("$.remainingAttempts").value(2));
    }

    @Test
    void 없는_게임이면_404() throws Exception {
        reveal(999_999L)
                .andExpect(status().isNotFound())
                .andExpect(header().string("Content-Type", MediaType.APPLICATION_PROBLEM_JSON_VALUE));
        attempt(999_999L, "[0, 1]").andExpect(status().isNotFound());
    }

    private ResultActions start(String difficulty) throws Exception {
        return mockMvc.perform(post(GAMES)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"difficulty\":\"" + difficulty + "\"}"));
    }

    private long startAndGetId(String difficulty) throws Exception {
        String body = start(difficulty).andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.gameId")).longValue();
    }

    private long revealedGame(String difficulty) throws Exception {
        long gameId = startAndGetId(difficulty);
        clock.advance(Duration.ofSeconds(20));
        reveal(gameId).andExpect(status().isOk());
        return gameId;
    }

    private ResultActions reveal(long gameId) throws Exception {
        return mockMvc.perform(post(GAMES + "/" + gameId + "/reveal"));
    }

    private ResultActions attempt(long gameId, String positions) throws Exception {
        return mockMvc.perform(post(GAMES + "/" + gameId + "/attempts")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"positions\":" + positions + "}"));
    }

    /** DB에 저장된 판을 보고 통과하는 두 자리를 찾는다. 판은 항상 통과할 수 있게 만들어진다. */
    private int[] passingPair(long gameId) {
        MemoryPokerGame game = repository.findById(gameId).orElseThrow();
        Board board = game.getBoard();
        for (int i = 0; i < Board.CARD_COUNT; i++) {
            for (int j = i + 1; j < Board.CARD_COUNT; j++) {
                if (HandEvaluator.evaluate(board.hand(i, j)).compareTo(game.getDifficulty().target()) >= 0) {
                    return new int[] {i, j};
                }
            }
        }
        throw new AssertionError("통과할 수 없는 판: " + board);
    }
}
