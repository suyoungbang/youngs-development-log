package com.youngs.devilsignup.soulscale;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/soul-scale/games")
public class SoulScaleController {

    private final SoulScaleService service;

    public SoulScaleController(SoulScaleService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StartSoulScaleResponse start(@Valid @RequestBody StartSoulScaleRequest request) {
        return StartSoulScaleResponse.from(service.start(request.difficulty()));
    }

    @PostMapping("/{gameId}/weighings")
    public WeighResponse weigh(@PathVariable Long gameId, @Valid @RequestBody WeighRequest request) {
        return WeighResponse.from(service.weigh(gameId, request.pieces()));
    }

    @PostMapping("/{gameId}/submissions")
    public SubmitResponse submit(@PathVariable Long gameId, @Valid @RequestBody SubmitRequest request) {
        return SubmitResponse.from(service.submit(gameId, request.weights()));
    }
}
