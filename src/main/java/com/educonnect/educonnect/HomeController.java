package com.educonnect.educonnect;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "redirect:/home.html";
    }

    @GetMapping("/register")
    public String register() {
        return "register";
    }

    @GetMapping("/register.html")
    public String registerHtmlRedirect() {
        return "redirect:/register";
    }
}