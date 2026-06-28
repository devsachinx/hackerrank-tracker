package com.college.tracker.repository;

import com.college.tracker.model.Score;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface ScoreRepository extends JpaRepository<Score, Integer> {

    // Finds a specific student's score record for a specific subject track
    Optional<Score> findByStudentDdNumberAndSubjectName(String studentDdNumber, String subjectName);
}