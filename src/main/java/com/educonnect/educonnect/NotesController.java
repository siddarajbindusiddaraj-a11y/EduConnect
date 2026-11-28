package com.educonnect.educonnect;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.core.io.Resource;
import org.springframework.core.io.FileSystemResource;

import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDateTime;

@Controller
public class NotesController {

    private final NoteRepository noteRepository;

    private final Path uploadDir =
            Paths.get("uploads").toAbsolutePath().normalize();

    public NotesController(NoteRepository noteRepository) {
        this.noteRepository = noteRepository;
    }

    @GetMapping("/notes")
    public String showNotes(Model model, HttpSession session) {

        model.addAttribute("notes", noteRepository.findAll());

        model.addAttribute("isAdmin",
                Boolean.TRUE.equals(
                        session.getAttribute("adminLoggedIn")));

        return "notes";
    }
    @PostMapping(value = "/admin/notes/upload",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public String uploadNote(
            @RequestParam String title,
            @RequestParam String description,
            @RequestParam MultipartFile file,
            HttpSession session) throws IOException {

        if (!Boolean.TRUE.equals(
                session.getAttribute("adminLoggedIn"))) {
            return "redirect:/admin-login.html";
        }

        if (file.isEmpty()) {
            throw new IllegalArgumentException(
                    "Please select a file.");
        }

        String originalName = Paths.get(
                file.getOriginalFilename()).getFileName().toString();

        String extension = originalName.contains(".")
                ? originalName.substring(
                originalName.lastIndexOf(".")).toLowerCase()
                : "";

        if (!extension.matches(
                "\\.(pdf|doc|docx|ppt|pptx|xls|xlsx|txt|csv|jpg|jpeg|png|gif)")) {
            throw new IllegalArgumentException(
                    "File type not supported.");
        }

        Files.createDirectories(uploadDir);

        String storedName =
                java.util.UUID.randomUUID() + extension;

        Path destination =
                uploadDir.resolve(storedName).normalize();

        if (!destination.startsWith(uploadDir)) {
            throw new IllegalArgumentException(
                    "Invalid file path.");
        }

        Files.copy(file.getInputStream(), destination,
                StandardCopyOption.REPLACE_EXISTING);

        Note note = new Note();
        note.setTitle(title);
        note.setDescription(description);
        note.setFileName(storedName);
        note.setFileType(extension);
        note.setUploadDate(LocalDateTime.now());

        noteRepository.save(note);

        return "redirect:/notes";
    }

    @GetMapping("/notes/download/{id}")
    @ResponseBody
    public ResponseEntity<Resource> downloadNote(
            @PathVariable Long id) {

        Note note = noteRepository.findById(id).orElse(null);

        if (note == null) {
            return ResponseEntity.notFound().build();
        }

        Path filePath =
                uploadDir.resolve(note.getFileName()).normalize();

        if (!filePath.startsWith(uploadDir)
                || !Files.exists(filePath)) {
            return ResponseEntity.notFound().build();
        }

        Resource resource = new FileSystemResource(filePath);

        String downloadName =
                note.getTitle() + note.getFileType();

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + downloadName + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(resource);
    }
}