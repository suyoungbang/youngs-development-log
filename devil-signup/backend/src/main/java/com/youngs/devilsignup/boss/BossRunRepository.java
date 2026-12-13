package com.youngs.devilsignup.boss;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface BossRunRepository extends JpaRepository<BossRun, Long> {

    Optional<BossRun> findBySignupId(Long signupId);
}
