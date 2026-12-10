package com.youngs.devilsignup.signup;

import com.youngs.devilsignup.common.NotFoundException;

public class SignupNotFoundException extends NotFoundException {

    public SignupNotFoundException() {
        super("가입 신청서를 찾을 수 없습니다");
    }
}
