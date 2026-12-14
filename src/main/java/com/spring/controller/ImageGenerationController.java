package com.spring.controller;

import com.spring.service.OpenAIService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ImageGenerationController {

    @Autowired
    private OpenAIService openAIService;

    @GetMapping("/imageGenerator")
    public String showImageGenerationPage(Model model) {
        model.addAttribute("isImageEnabled", openAIService.isImageGenerationSupported());
        return "imageGenerator";
    }

    @PostMapping("/imageGenerator")
    public String generateImage(@RequestParam String prompt, Model model) {
        model.addAttribute("isImageEnabled", openAIService.isImageGenerationSupported());
        try {
            String imageUrl = openAIService.generateImage(prompt);
            model.addAttribute("imageUrl", imageUrl);
            model.addAttribute("prompt", prompt);
        } catch (UnsupportedOperationException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("prompt", prompt);
        } catch (Exception e) {
            model.addAttribute("error", "Failed to generate image: " + e.getMessage());
            model.addAttribute("prompt", prompt);
            System.err.println("[DEBUG_LOG] Image generation failed: " + e.getMessage());
            e.printStackTrace();
        }
        return "imageGenerator";
    }
}
