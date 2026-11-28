package com.educonnect.educonnect;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Controller
public class QuizController {

    private final QuizQuestionRepository quizQuestionRepository;
    private final QuizResultRepository quizResultRepository;
    private final QuizSettingsRepository quizSettingsRepository;
    public QuizController(
            QuizQuestionRepository quizQuestionRepository,
            QuizResultRepository quizResultRepository,
            QuizSettingsRepository quizSettingsRepository) {

        this.quizQuestionRepository = quizQuestionRepository;
        this.quizResultRepository = quizResultRepository;
        this.quizSettingsRepository = quizSettingsRepository;
    }

    @GetMapping("/quiz")
    public String showQuiz(Model model) {
        model.addAttribute("questions",
                quizQuestionRepository.findAll());

        model.addAttribute("durationMinutes",
                getQuizSettings().getDurationMinutes());

        return "quiz";
    }

    @GetMapping("/admin/quiz")
    public String showAdminQuiz(
            Model model, HttpSession session) {

        if (!Boolean.TRUE.equals(
                session.getAttribute("adminLoggedIn"))) {
            return "redirect:/admin-login.html";
        }

        model.addAttribute("questions",
                quizQuestionRepository.findAll());


        return "admin-quiz";
    }

    @PostMapping("/admin/quiz/add")
    public String addQuestion(
            @RequestParam String question,
            @RequestParam String optionA,
            @RequestParam String optionB,
            @RequestParam String optionC,
            @RequestParam String optionD,
            @RequestParam String correctAnswer,
            HttpSession session) {

        if (!Boolean.TRUE.equals(
                session.getAttribute("adminLoggedIn"))) {
            return "redirect:/admin-login.html";
        }

        QuizQuestion newQuestion = new QuizQuestion();
        newQuestion.setQuestion(question);
        newQuestion.setOptionA(optionA);
        newQuestion.setOptionB(optionB);
        newQuestion.setOptionC(optionC);
        newQuestion.setOptionD(optionD);
        newQuestion.setCorrectAnswer(correctAnswer);

        quizQuestionRepository.save(newQuestion);

        return "redirect:/admin/quiz";
    }
    @PostMapping("/admin/quiz/timer")
    public String updateQuizTimer(
            @RequestParam int durationMinutes,
            HttpSession session) {

        if (!Boolean.TRUE.equals(
                session.getAttribute("adminLoggedIn"))) {
            return "redirect:/admin-login.html";
        }

        if (durationMinutes < 1 || durationMinutes > 180) {
            return "redirect:/admin/quiz";
        }

        QuizSettings settings = getQuizSettings();
        settings.setDurationMinutes(durationMinutes);
        quizSettingsRepository.save(settings);

        return "redirect:/admin/quiz";
    }
    @PostMapping("/quiz/submit")
    public String submitQuiz(
            @RequestParam Map<String, String> answers,
            @RequestParam(required = false) String studentEmail,
            Model model) {

        List<QuizQuestion> questions =
                quizQuestionRepository.findAll();

        int score = 0;

        for (QuizQuestion question : questions) {
            String selectedAnswer =
                    answers.get("answer_" + question.getId());

            if (selectedAnswer != null &&
                    selectedAnswer.equalsIgnoreCase(
                            question.getCorrectAnswer())) {
                score++;
            }
        }

        if (studentEmail != null &&
                !studentEmail.isBlank()) {

            QuizResult result = new QuizResult();
            result.setStudentEmail(studentEmail);
            result.setScore(score);
            result.setTotal(questions.size());
            result.setAttemptDate(LocalDateTime.now());

            quizResultRepository.save(result);
        }

        model.addAttribute("score", score);
        model.addAttribute("total", questions.size());

        return "quiz-result";
    }

    @GetMapping("/quiz/history")
    public String showQuizHistory(
            @RequestParam String studentEmail,
            Model model) {

        model.addAttribute(
                "results",
                quizResultRepository.findByStudentEmail(studentEmail)
        );

        return "quiz-history";
    }

    @GetMapping("/admin/quiz/results")
    public String showAllQuizResults(
            Model model,
            HttpSession session) {

        if (!Boolean.TRUE.equals(
                session.getAttribute("adminLoggedIn"))) {
            return "redirect:/admin-login.html";
        }

        model.addAttribute(
                "results",
                quizResultRepository.findAll()
        );

        return "admin-quiz-results";
    }
    private QuizSettings getQuizSettings() {
        return quizSettingsRepository.findById(1L)
                .orElseGet(() -> {
                    QuizSettings settings = new QuizSettings();
                    settings.setDurationMinutes(10);
                    return quizSettingsRepository.save(settings);
                });
    }
}

