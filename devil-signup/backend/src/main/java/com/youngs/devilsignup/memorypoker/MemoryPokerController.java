package com.youngs.devilsignup.memorypoker;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/memory-poker/games")
public class MemoryPokerController {

    private final MemoryPokerService service;

    public MemoryPokerController(MemoryPokerService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StartGameResponse start(@Valid @RequestBody StartGameRequest request) {
        return StartGameResponse.from(service.start(request.difficulty()));
    }

    @PostMapping("/{gameId}/reveal")
    public RevealResponse reveal(@PathVariable Long gameId) {
        return RevealResponse.from(service.reveal(gameId));
    }

    @PostMapping("/{gameId}/attempts")
    public AttemptResponse attempt(@PathVariable Long gameId, @Valid @RequestBody AttemptRequest request) {
        return AttemptResponse.from(service.attempt(gameId, request.firstPosition(), request.secondPosition()));
    }
}
