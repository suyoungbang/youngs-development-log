package com.youngs.devilsignup.common;

public class GameNotFoundException extends NotFoundException {

    public GameNotFoundException(Long gameId) {
        super("게임을 찾을 수 없습니다: " + gameId);
    }
}
