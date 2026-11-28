package com.educonnect.educonnect;

import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping
    public List<Student> getAllStudents() {
        return studentService.getAllStudents();
    }

    @PostMapping
    public Student addStudent(@RequestBody Student student) {
        return studentService.addStudent(student);
    }
    @PutMapping("/{id}")
    public Student updateStudent(@PathVariable Integer id,
                                 @RequestBody Student student) {
        return studentService.updateStudent(id, student);
    }@DeleteMapping("/{id}")
    public String deleteStudent(@PathVariable Integer id) {
        studentService.deleteStudent(id);
        return "Student deleted successfully";
    }@PostMapping("/login")
    public String loginStudent(@RequestBody Student student) {

        boolean isValid = studentService.loginStudent(
                student.getEmail(),
                student.getPassword()
        );

        if (isValid) {
            return "Login successful! Welcome to EduConnect.";
        } else {
            return "Invalid email or password.";
        }
    }@GetMapping("/profile")
    public Student getStudentProfile(@RequestParam String email) {
        return studentService.getStudentByEmail(email);
    }}