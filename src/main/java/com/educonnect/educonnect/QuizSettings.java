package com.educonnect.educonnect;

import jakarta.persistence.*;

@Entity
@Table(name = "quiz_settings")
public class QuizSettings {

    @Id
    private Long id = 1L;

    private int durationMinutes = 10;

    public QuizSettings() {
    }

    public Long getId() {
        return id;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
    }
}