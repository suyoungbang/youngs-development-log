package com.youngs.devilsignup.soulscale;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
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

/** HTTP 요청부터 DB까지 전부 띄워서 저울 게임 API가 약속대로 동작하는지 확인한다. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class SoulScaleApiTest {

    private static final String GAMES = "/api/soul-scale/games";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private SoulScaleGameRepository repository;

    @Test
    void 게임을_시작하면_조각_수와_규칙만_알려주고_무게는_주지_않는다() throws Exception {
        start("NORMAL")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.gameId").isNumber())
                .andExpect(jsonPath("$.pieces").value(4))
                .andExpect(jsonPath("$.totalWeight").value(21))
                .andExpect(jsonPath("$.maxWeighings").value(3))
                .andExpect(jsonPath("$.minPiecesOnScale").value(2))
                .andExpect(jsonPath("$.maxSubmissions").value(2))
                .andExpect(jsonPath("$.weights").doesNotExist());
    }

    @Test
    void 저울에_올린_조각의_무게_합을_알려준다() throws Exception {
        long gameId = startedGameId();
        List<Integer> weights = weightsOf(gameId);

        weigh(gameId, "[0,1]")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.weighingNumber").value(1))
                .andExpect(jsonPath("$.total").value(weights.get(0) + weights.get(1)))
                .andExpect(jsonPath("$.remainingWeighings").value(2));
    }

    @Test
    void 보통에서_하나만_올리면_400() throws Exception {
        weigh(startedGameId(), "[0]")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("저울에 조각을 2개 이상 올려야 합니다"));
    }

    @Test
    void 저울을_다_쓰면_409() throws Exception {
        long gameId = startedGameId();
        weigh(gameId, "[0,1]");
        weigh(gameId, "[0,2]");
        weigh(gameId, "[0,3]");

        weigh(gameId, "[1,2]")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("저울을 더 쓸 수 없습니다"));
    }

    @Test
    void 무게를_다_맞히면_통과하고_정답을_알려준다() throws Exception {
        long gameId = startedGameId();
        List<Integer> weights = weightsOf(gameId);

        submit(gameId, weights.toString())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.correct", contains(true, true, true, true)))
                .andExpect(jsonPath("$.status").value("PASSED"))
                .andExpect(jsonPath("$.weights", contains(weights.toArray())));
    }

    @Test
    void 틀리면_조각마다_맞음과_틀림을_알려주고_정답은_숨긴다() throws Exception {
        long gameId = startedGameId();

        submit(gameId, wrongWeights(weightsOf(gameId)).toString())
                .andExpect(jsonPath("$.status").value("PLAYING"))
                .andExpect(jsonPath("$.remainingSubmissions").value(1))
                .andExpect(jsonPath("$.correct", hasItem(false)))
                .andExpect(jsonPath("$.weights").value(nullValue()));
    }

    @Test
    void 합이_21g이_아니면_400이고_기회를_쓰지_않는다() throws Exception {
        long gameId = startedGameId();

        submit(gameId, "[1,1,1,1]")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("무게의 합이 21g이 아닙니다. 지금 합은 4g입니다"));

        submit(gameId, wrongWeights(weightsOf(gameId)).toString())
                .andExpect(jsonPath("$.submissionNumber").value(1));
    }

    @Test
    void 없는_게임은_404() throws Exception {
        weigh(999_999L, "[0,1]").andExpect(status().isNotFound());
    }

    private long startedGameId() throws Exception {
        String body = start("NORMAL").andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.gameId")).longValue();
    }

    private List<Integer> weightsOf(long gameId) {
        return repository.findById(gameId).orElseThrow().getWeights();
    }

    /** 합 21g은 그대로 두고, 1g보다 무거운 조각에서 9g보다 가벼운 다른 조각으로 1g을 옮겨 틀리게 만든다. */
    private static List<Integer> wrongWeights(List<Integer> weights) {
        List<Integer> wrong = new ArrayList<>(weights);
        for (int from = 0; from < wrong.size(); from++) {
            for (int to = 0; to < wrong.size(); to++) {
                if (from != to && wrong.get(from) > 1 && wrong.get(to) < 9) {
                    wrong.set(from, wrong.get(from) - 1);
                    wrong.set(to, wrong.get(to) + 1);
                    return wrong;
                }
            }
        }
        throw new IllegalStateException("틀린 무게를 만들 수 없습니다: " + weights);
    }

    private ResultActions start(String difficulty) throws Exception {
        return mockMvc.perform(post(GAMES)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"difficulty\":\"" + difficulty + "\"}"));
    }

    private ResultActions weigh(long gameId, String pieces) throws Exception {
        return mockMvc.perform(post(GAMES + "/" + gameId + "/weighings")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"pieces\":" + pieces + "}"));
    }

    private ResultActions submit(long gameId, String weights) throws Exception {
        return mockMvc.perform(post(GAMES + "/" + gameId + "/submissions")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"weights\":" + weights.replace(" ", "") + "}"));
    }
}
