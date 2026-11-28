package com.educonnect.educonnect;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    public Student addStudent(Student student) {
        return studentRepository.save(student);
    }
    public Student updateStudent(Integer id, Student updatedStudent) {
        Student existingStudent = studentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        existingStudent.setName(updatedStudent.getName());
        existingStudent.setEmail(updatedStudent.getEmail());
        if (updatedStudent.getPassword() != null &&
                !updatedStudent.getPassword().isBlank()) {
            existingStudent.setPassword(updatedStudent.getPassword());
        }
        existingStudent.setCourse(updatedStudent.getCourse());

        return studentRepository.save(existingStudent);
    }public void deleteStudent(Integer id) {
        studentRepository.deleteById(id);
    }public boolean loginStudent(String email, String password) {
        return studentRepository
                .findByEmailAndPassword(email, password)
                .isPresent();
    }public Student getStudentByEmail(String email) {
        return studentRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Student not found"));
    }
    }

