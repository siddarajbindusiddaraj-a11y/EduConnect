package com.educonnect.educonnect;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@Controller
public class AttendanceController {

    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    @GetMapping("/attendance")
    public String showAttendance(Model model) {
        model.addAttribute("attendanceList",
                attendanceService.getAllAttendance());
        return "attendance";
    }

    @PostMapping("/attendance/save")
    public String saveAttendance(
            @RequestParam Long studentId,
            @RequestParam LocalDate date,
            @RequestParam String status) {

        Attendance attendance = new Attendance(studentId, date, status);

        attendanceService.saveAttendance(attendance);

        return "redirect:/attendance";
    }

    @GetMapping("/attendance/student/{studentId}")
    @ResponseBody
    public List<Attendance> getStudentAttendance(
            @PathVariable Long studentId) {

        return attendanceService.getAttendanceByStudentId(studentId);
    }
}