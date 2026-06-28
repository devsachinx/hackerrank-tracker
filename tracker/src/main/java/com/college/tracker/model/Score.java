package com.college.tracker.model;

import jakarta.persistence.*;
import java.time.LocalDateTime; // Added missing import for timestamp tracking

@Entity
@Table(name = "scores")
public class Score {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "student_dd_number")
    private String studentDdNumber;

    @Column(name = "subject_name")
    private String subjectName;

    private int points;

    @Column(name = "last_updated") // Maps cleanly to your altered MySQL column
    private LocalDateTime lastUpdated;

    public Score() {}

    // Updated constructor to accept timestamps during initial record creation
    public Score(String studentDdNumber, String subjectName, int points, LocalDateTime lastUpdated) {
        this.studentDdNumber = studentDdNumber;
        this.subjectName = subjectName;
        this.points = points;
        this.lastUpdated = lastUpdated;
    }

    // Getters and Setters
    public Integer getId() { return id; }

    public String getStudentDdNumber() { return studentDdNumber; }
    public void setStudentDdNumber(String studentDdNumber) { this.studentDdNumber = studentDdNumber; }

    public String getSubjectName() { return subjectName; }
    public void setSubjectName(String subjectName) { this.subjectName = subjectName; }

    public int getPoints() { return points; }
    public void setPoints(int points) { this.points = points; }

    public LocalDateTime getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(LocalDateTime lastUpdated) { this.lastUpdated = lastUpdated; }
}