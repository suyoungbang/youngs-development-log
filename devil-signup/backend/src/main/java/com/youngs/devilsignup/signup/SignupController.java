package com.youngs.devilsignup.signup;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/signups")
public class SignupController {

    private final SignupService service;

    public SignupController(SignupService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SignupResponse start(@Valid @RequestBody StartSignupRequest request) {
        return SignupResponse.from(service.start(request.memoryPokerGameId(), request.username()));
    }

    @PutMapping("/{signupId}/password")
    public SignupResponse setPassword(@PathVariable String signupId, @Valid @RequestBody PasswordRequest request) {
        return SignupResponse.from(service.setPassword(signupId, request.formulaGameId(), request.password()));
    }

    @PutMapping("/{signupId}/soul")
    public SignupResponse registerSoul(@PathVariable String signupId, @Valid @RequestBody SoulRequest request) {
        return SignupResponse.from(service.registerSoul(signupId, request.soulScaleGameId(), request.agreed()));
    }
}
