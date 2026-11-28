package com.educonnect.educonnect;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Controller
public class MarksController {

    private final MarksService marksService;

    public MarksController(MarksService marksService) {
        this.marksService = marksService;
    }

    @GetMapping("/marks")
    public String showMarks(Model model) {
        model.addAttribute("marksList",
                marksService.getAllMarks());
        return "marks";
    }

    @PostMapping("/marks/save")
    public String saveMarks(
            @RequestParam Long studentId,
            @RequestParam String subject,
            @RequestParam double totalMarks,
            @RequestParam double marksObtained,
            Model model) {

        Marks marks = new Marks(
                studentId,
                subject,
                totalMarks,
                marksObtained
        );

        try {
            marksService.saveMarks(marks);
            return "redirect:/marks";

        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("marksList",
                    marksService.getAllMarks());
            return "marks";
        }
    }

    @GetMapping("/marks/student/{studentId}")
    @ResponseBody
    public List<Marks> getStudentMarks(
            @PathVariable Long studentId) {

        return marksService.getMarksByStudentId(studentId);
    }
}