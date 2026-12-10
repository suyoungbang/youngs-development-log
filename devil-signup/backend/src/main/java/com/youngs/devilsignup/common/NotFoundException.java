package com.youngs.devilsignup.common;

/** 찾는 대상이 없음. 404로 보낸다. */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
