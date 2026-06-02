package com.codepulse.api.repository;

import com.codepulse.api.entity.Question;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Long> {

    Page<Question> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    Page<Question> findByUserIdAndStatusOrderByCreatedAtDesc(
            Long userId, Question.Status status, Pageable pageable);

    Page<Question> findByUserIdAndDifficultyOrderByCreatedAtDesc(
            Long userId, Question.Difficulty difficulty, Pageable pageable);

    Optional<Question> findByIdAndUserId(Long id, Long userId);

    long countByUserIdAndStatus(Long userId, Question.Status status);
}
