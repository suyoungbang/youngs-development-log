package com.youngs.devilsignup.signup;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SignupRepository extends JpaRepository<Signup, Long> {

    Optional<Signup> findByPublicId(String publicId);

    boolean existsByUsername(String username);

    boolean existsByMemoryPokerGameId(Long memoryPokerGameId);

    boolean existsByFormulaGameId(Long formulaGameId);

    boolean existsBySoulScaleGameId(Long soulScaleGameId);
}
