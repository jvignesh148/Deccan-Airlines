package com.airline.repository;

import com.airline.entity.UserSecurityAnswer;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserSecurityAnswerRepository extends JpaRepository<UserSecurityAnswer, Long> {
    Optional<UserSecurityAnswer> findByUserIdAndQuestionQuestionId(Long userId, Long questionId);
    Optional<UserSecurityAnswer> findByUserId(Long userId);
    boolean existsByUserId(Long userId);
    void deleteByUserId(Long userId);
}
