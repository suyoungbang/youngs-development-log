package com.youngs.devilsignup.boss;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface BossGameRepository extends JpaRepository<BossGame, Long> {

    /** 게임 번호만으로 찾으면 남의 게임도 쓸 수 있어서 신청서까지 함께 확인한다. */
    Optional<BossGame> findByIdAndSignupId(Long id, Long signupId);

    boolean existsBySignupIdAndStatus(Long signupId, BossStatus status);
}
