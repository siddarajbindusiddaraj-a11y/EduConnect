package com.educonnect.educonnect;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.regex.Pattern;

@Service
public class StudentService {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    public Student addStudent(Student student) {
        return registerStudent(student);
    }

    public Student registerStudent(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Student registration data is required.");
        }

        String name = normalizeText(student.getName());
        String email = normalizeEmail(student.getEmail());
        String password = student.getPassword();
        String course = normalizeText(student.getCourse());

        if (name == null || email == null || password == null || password.isBlank() || course == null) {
            throw new IllegalArgumentException("Full Name, Email, Password, and Course are all required.");
        }

        if (!EMAIL_PATTERN.matcher(email).matches()) {
            throw new IllegalArgumentException("Please enter a valid email address.");
        }

        if (studentRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateEmailException("A student with this email is already registered.");
        }

        Student newStudent = new Student();
        newStudent.setName(name);
        newStudent.setEmail(email);
        newStudent.setPassword(password);
        newStudent.setCourse(course);

        return studentRepository.save(newStudent);
    }

    public Student updateStudent(Integer id, Student updatedStudent) {
        Student existingStudent = studentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        if (updatedStudent.getName() != null && !updatedStudent.getName().isBlank()) {
            existingStudent.setName(updatedStudent.getName().trim());
        }

        if (updatedStudent.getEmail() != null && !updatedStudent.getEmail().isBlank()) {
            String normalizedEmail = updatedStudent.getEmail().trim().toLowerCase();
            studentRepository.findByEmailIgnoreCase(normalizedEmail)
                    .filter(other -> !other.getId().equals(id))
                    .ifPresent(other -> {
                        throw new DuplicateEmailException("A student with this email is already registered.");
                    });
            existingStudent.setEmail(normalizedEmail);
        }

        if (updatedStudent.getPassword() != null &&
                !updatedStudent.getPassword().isBlank()) {
            existingStudent.setPassword(updatedStudent.getPassword());
        }

        if (updatedStudent.getCourse() != null && !updatedStudent.getCourse().isBlank()) {
            existingStudent.setCourse(updatedStudent.getCourse().trim());
        }

        return studentRepository.save(existingStudent);
    }

    public void deleteStudent(Integer id) {
        studentRepository.deleteById(id);
    }

    public boolean loginStudent(String email, String password) {
        String normalizedEmail = normalizeEmail(email);
        if (normalizedEmail == null || password == null || password.isBlank()) {
            return false;
        }
        return studentRepository
                .findByEmailIgnoreCase(normalizedEmail)
                .map(student -> password.equals(student.getPassword()))
                .orElse(false);
    }

    public Student getStudentByEmail(String email) {
        String normalizedEmail = normalizeEmail(email);
        if (normalizedEmail == null) {
            throw new RuntimeException("Student not found");
        }
        return studentRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(() -> new RuntimeException("Student not found"));
    }

    private String normalizeText(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private String normalizeEmail(String email) {
        String trimmed = normalizeText(email);
        return trimmed == null ? null : trimmed.toLowerCase();
    }
}

