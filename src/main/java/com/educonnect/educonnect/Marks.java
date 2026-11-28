package com.educonnect.educonnect;

import jakarta.persistence.*;

@Entity
@Table(name = "marks")
public class Marks {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long studentId;

    private String subject;

    private double totalMarks;

    private double marksObtained;

    public Marks() {
    }

    public Marks(Long studentId, String subject,
                 double totalMarks, double marksObtained) {
        this.studentId = studentId;
        this.subject = subject;
        this.totalMarks = totalMarks;
        this.marksObtained = marksObtained;
    }

    public Long getId() {
        return id;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public double getTotalMarks() {
        return totalMarks;
    }

    public void setTotalMarks(double totalMarks) {
        this.totalMarks = totalMarks;
    }

    public double getMarksObtained() {
        return marksObtained;
    }

    public void setMarksObtained(double marksObtained) {
        this.marksObtained = marksObtained;
    }

    public double getPercentage() {
        if (totalMarks <= 0) {
            return 0;
        }
        return (marksObtained / totalMarks) * 100;
    }
    public String getStatus() {
        return getPercentage() >= 35 ? "PASS" : "FAIL";
    }
}