package com.educonnect.educonnect;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/admin")
public class AdminController {

    @Value("${admin.username}")
    private String adminUsername;

    @Value("${admin.password}")
    private String adminPassword;

    private final StudentRepository studentRepository;
    private final AttendanceRepository attendanceRepository;
    private final MarksRepository marksRepository;

    public AdminController(
            StudentRepository studentRepository,
            AttendanceRepository attendanceRepository,
            MarksRepository marksRepository) {

        this.studentRepository = studentRepository;
        this.attendanceRepository = attendanceRepository;
        this.marksRepository = marksRepository;
    }

    @PostMapping("/login")
    public String adminLogin(
            @RequestBody Map<String, String> details,
            HttpSession session) {

        String username = details.get("username");
        String password = details.get("password");

        if (adminUsername.equals(username)
                && adminPassword.equals(password)) {

            session.setAttribute("adminLoggedIn", true);
            return "Admin login successful";
        }

        return "Invalid admin username or password";
    }

    @GetMapping("/dashboard")
    public Map<String, Long> getDashboardStats(HttpSession session) {

        if (!Boolean.TRUE.equals(session.getAttribute("adminLoggedIn"))) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Admin login required"
            );
        }

        return Map.of(
                "totalStudents", studentRepository.count(),
                "totalAttendance", attendanceRepository.count(),
                "totalMarks", marksRepository.count()
        );
    }

    @GetMapping("/logout")
    public String adminLogout(HttpSession session) {
        session.invalidate();
        return "Admin logged out successfully";
    }
}