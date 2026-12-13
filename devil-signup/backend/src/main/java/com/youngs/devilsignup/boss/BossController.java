package com.youngs.devilsignup.boss;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/signups/{signupId}")
public class BossController {

    private final BossService service;

    public BossController(BossService service) {
        this.service = service;
    }

    @PostMapping("/boss/games")
    @ResponseStatus(HttpStatus.CREATED)
    public StartBossResponse start(@PathVariable String signupId) {
        return StartBossResponse.from(service.start(signupId));
    }

    @PostMapping("/boss/games/{gameId}/attempts")
    public BossAttemptResponse attempt(@PathVariable String signupId, @PathVariable Long gameId,
            @Valid @RequestBody BossAttemptRequest request) {
        return service.attempt(signupId, gameId, request.positions());
    }

    @PostMapping("/complete")
    public CompleteSignupResponse complete(@PathVariable String signupId) {
        return service.complete(signupId);
    }
}
