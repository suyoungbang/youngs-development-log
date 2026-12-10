package com.youngs.devilsignup.formula;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/formula/games")
public class FormulaController {

    private final FormulaService service;

    public FormulaController(FormulaService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StartFormulaResponse start(@Valid @RequestBody StartFormulaRequest request) {
        return StartFormulaResponse.from(service.start(request.difficulty()));
    }

    @PostMapping("/{gameId}/guesses")
    public GuessResponse guess(@PathVariable Long gameId, @Valid @RequestBody GuessRequest request) {
        return GuessResponse.from(service.guess(gameId, request.guess()));
    }
}
