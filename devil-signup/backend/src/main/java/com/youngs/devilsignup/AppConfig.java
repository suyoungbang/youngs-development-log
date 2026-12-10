package com.youngs.devilsignup;

import java.security.SecureRandom;
import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.youngs.devilsignup.formula.EquationGenerator;
import com.youngs.devilsignup.poker.BoardGenerator;

@Configuration(proxyBeanMethods = false)
public class AppConfig {

    /** 테스트에서는 시계를 바꿔 끼워 시간을 마음대로 옮긴다. */
    @Bean
    Clock clock() {
        return Clock.systemDefaultZone();
    }

    /** SecureRandom은 다음에 나올 값을 예측하기 어려워서, 섞인 판을 미리 알아내기 힘들다. */
    @Bean
    BoardGenerator boardGenerator() {
        return new BoardGenerator(new SecureRandom());
    }

    @Bean
    EquationGenerator equationGenerator() {
        return new EquationGenerator(new SecureRandom());
    }
}
