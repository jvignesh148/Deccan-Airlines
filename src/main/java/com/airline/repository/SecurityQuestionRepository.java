package com.airline.repository;

import com.airline.entity.SecurityQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SecurityQuestionRepository extends JpaRepository<SecurityQuestion, Long> {
    List<SecurityQuestion> findByIsActiveTrue();
}
