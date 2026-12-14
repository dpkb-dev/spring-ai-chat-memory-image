package com.spring.controller;

import com.spring.service.OpenAIService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AskAnythingController {

    @Autowired
    private OpenAIService openAIService;

    @GetMapping("/")
    public String showAskAnythingPage(Model model) {
        return "askAnything";
    }

    @PostMapping("/askAnything")
    public String handleAskAnythingPage(@RequestParam String question, Model model, HttpSession session) {
        // one chat memory per browser session
        String answer = openAIService.askAnything(question, session.getId());
        model.addAttribute("question", question);
        model.addAttribute("answer", answer);
        return "askAnything";
    }
}
