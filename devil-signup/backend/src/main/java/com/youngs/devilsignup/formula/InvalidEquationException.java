package com.youngs.devilsignup.formula;

/** 참인 등식이 아닌 입력. 기회를 쓰지 않고 400으로 이유를 알려준다. */
public class InvalidEquationException extends IllegalArgumentException {

    public InvalidEquationException(String message) {
        super(message);
    }
}
