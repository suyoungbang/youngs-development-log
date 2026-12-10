package com.youngs.devilsignup.signup;

/** 비밀번호는 암호화된 값이라도 보내지 않는다. signupId는 숫자 id가 아니라 UUID다. */
public record SignupResponse(String signupId, String username, SignupStep nextStep) {

    static SignupResponse from(Signup signup) {
        return new SignupResponse(signup.getPublicId(), signup.getUsername(), signup.getNextStep());
    }
}
