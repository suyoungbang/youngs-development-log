package com.youngs.devilsignup.memorypoker;

/** 지금 게임 상태에서는 할 수 없는 동작. 예: 외우는 시간이 안 끝났는데 공개 카드를 달라고 함 */
public class GameStateException extends RuntimeException {

    public GameStateException(String message) {
        super(message);
    }
}
