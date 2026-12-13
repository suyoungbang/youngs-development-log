package com.youngs.devilsignup.boss;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/signups/{signupId}")
public class BossController {

    private final BossService service;

    public BossController(BossService service) {
        this.service = service;
    }

    /** 지금 해야 할 보스 게임을 새로 받는다. 앞 게임을 이겼으면 다음 게임, 아니면 같은 게임의 새 문제다. */
    @PostMapping("/boss/games")
    @ResponseStatus(HttpStatus.CREATED)
    public BossGameResponse nextGame(@PathVariable String signupId) {
        return service.nextGame(signupId);
    }

    @PostMapping("/complete")
    public CompleteSignupResponse complete(@PathVariable String signupId) {
        return service.complete(signupId);
    }
}
