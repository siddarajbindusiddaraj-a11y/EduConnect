package com.educonnect.educonnect;

import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class MarksService {

    private final MarksRepository marksRepository;

    public MarksService(MarksRepository marksRepository) {
        this.marksRepository = marksRepository;
    }

    public Marks saveMarks(Marks marks) {

        if (marks.getStudentId() == null || marks.getStudentId() <= 0) {
            throw new IllegalArgumentException("Invalid Student ID");
        }

        if (marks.getSubject() == null || marks.getSubject().trim().isEmpty()) {
            throw new IllegalArgumentException("Subject cannot be empty");
        }

        if (marks.getTotalMarks() <= 0) {
            throw new IllegalArgumentException("Total marks must be greater than zero");
        }

        if (marks.getMarksObtained() < 0) {
            throw new IllegalArgumentException("Marks cannot be negative");
        }

        if (marks.getMarksObtained() > marks.getTotalMarks()) {
            throw new IllegalArgumentException("Marks obtained cannot exceed total marks");
        }

        return marksRepository.save(marks);
    }

    public List<Marks> getAllMarks() {
        return marksRepository.findAll();
    }
    public List<Marks> getMarksByStudentId(Long studentId) {
        return marksRepository.findByStudentId(studentId);
    }
    public void deleteMarks(Long id) {
        marksRepository.deleteById(id);
    }
}