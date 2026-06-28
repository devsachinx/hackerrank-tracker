package com.college.tracker.repository;

import com.college.tracker.model.ScoreHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ScoreHistoryRepository extends JpaRepository<ScoreHistory, Integer> {

    /**
     * Fetches historical logs grouped day-by-day.
     * It isolates the maximum auto-increment ID recorded on each distinct calendar date
     * and maps it back to pull clean, chronological data coordinates for Chart.js.
     */
    @Query(value = "SELECT sh.* FROM score_history_logs sh " +
            "INNER JOIN (" +
            "  SELECT DATE(recorded_at) as log_date, MAX(id) as max_id " +
            "  FROM score_history_logs " +
            "  WHERE student_dd_number = :ddNumber AND subject_name = :track " +
            "  GROUP BY DATE(recorded_at)" +
            ") group_max ON sh.id = group_max.max_id " +
            "ORDER BY sh.recorded_at ASC", nativeQuery = true)
    List<ScoreHistory> findDailyProgressLog(@Param("ddNumber") String ddNumber, @Param("track") String track);
}