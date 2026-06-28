package com.college.tracker.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

@Entity
@Table(name = "students")
public class Student {

    @Id
    private String ddNumber;
    private String name;
    private String hackerrankId;

    @Transient // Tells Hibernate to ignore this field during MySQL operations
    private String score;

    @Transient // NEW: Tracks the formatted subject refresh timestamp for the Thymeleaf view
    private String lastUpdatedText;

    public Student() {}

    public Student(String ddNumber, String name, String hackerrankId) {
        this.ddNumber = ddNumber;
        this.name = name;
        this.hackerrankId = hackerrankId;
    }

    // Getters and Setters
    public String getDdNumber() { return ddNumber; }
    public void setDdNumber(String ddNumber) { this.ddNumber = ddNumber; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getHackerrankId() { return hackerrankId; }
    public void setHackerrankId(String hackerrankId) { this.hackerrankId = hackerrankId; }

    public String getScore() { return score; }
    public void setScore(String score) { this.score = score; }

    // NEW: Getters and Setters for the Last Updated display string
    public String getLastUpdatedText() { return lastUpdatedText; }
    public void setLastUpdatedText(String lastUpdatedText) { this.lastUpdatedText = lastUpdatedText; }
}