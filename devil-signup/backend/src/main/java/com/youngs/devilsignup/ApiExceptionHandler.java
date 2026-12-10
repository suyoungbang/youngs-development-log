package com.youngs.devilsignup;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import com.youngs.devilsignup.memorypoker.GameNotFoundException;
import com.youngs.devilsignup.memorypoker.GameStateException;

/**
 * 에러를 ProblemDetail(RFC 9457) 형식으로 보낸다.
 * 요청 형식이 틀린 경우(없는 난이도, 검증 실패)는 부모 클래스가 400으로 처리한다.
 */
@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(GameNotFoundException.class)
    ProblemDetail handleNotFound(GameNotFoundException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }

    /** 지금 상태에서 할 수 없는 동작. 예: 외우는 시간이 안 끝났는데 공개 카드를 달라고 함 */
    @ExceptionHandler(GameStateException.class)
    ProblemDetail handleGameState(GameStateException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
    }

    /** 게임 규칙이 막은 잘못된 입력. 예: 같은 자리를 두 번 고름 */
    @ExceptionHandler(IllegalArgumentException.class)
    ProblemDetail handleIllegalArgument(IllegalArgumentException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
    }
}
