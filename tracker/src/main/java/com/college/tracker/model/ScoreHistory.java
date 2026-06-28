package com.college.tracker.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "score_history_logs")
public class ScoreHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "student_dd_number")
    private String studentDdNumber;

    @Column(name = "subject_name")
    private String subjectName;

    private int points;

    @Column(name = "recorded_at")
    private LocalDateTime recordedAt;

    public ScoreHistory() {}

    public ScoreHistory(String studentDdNumber, String subjectName, int points, LocalDateTime recordedAt) {
        this.studentDdNumber = studentDdNumber;
        this.subjectName = subjectName;
        this.points = points;
        this.recordedAt = recordedAt;
    }

    public Integer getId() { return id; }
    public String getStudentDdNumber() { return studentDdNumber; }
    public void setStudentDdNumber(String studentDdNumber) { this.studentDdNumber = studentDdNumber; }
    public String getSubjectName() { return subjectName; }
    public void setSubjectName(String subjectName) { this.subjectName = subjectName; }
    public int getPoints() { return points; }
    public void setPoints(int points) { this.points = points; }
    public LocalDateTime getRecordedAt() { return recordedAt; }
    public void setRecordedAt(LocalDateTime recordedAt) { this.recordedAt = recordedAt; }
}
