package com.spring.controller;

import com.spring.service.OpenAIService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class TravelGuidanceController {

    @Autowired
    private OpenAIService openAIService;

    @GetMapping("/showTravelGuide")
    public String showTravelGuide() {
        return "travelGuide";
    }
    @PostMapping("/showTravelGuide")
    public String getTravelGuideResPonse(
      @RequestParam("place") String place,
      @RequestParam("month") String month,
      @RequestParam("language") String language,
      @RequestParam("budget") String budget,
      Model model
    ){
        String response = openAIService.getTravelGuidance(place, month, language, budget);
        model.addAttribute("place", place);
        model.addAttribute("month", month);
        model.addAttribute("language", language);
        model.addAttribute("budget", budget);
        model.addAttribute("response", response);

        return "travelGuide";

    }
}


/*
* ┌──────────┐     ┌──────────┐     ┌──────────┐     ┌──────────┐     ┌──────────┐
│  Browser │────▶│Controller│────▶│ Service  │────▶│   AI     │────▶│ Response │
│   (UI)   │◀────│   (MVC)  │◀────│ (OpenAI) │◀────│  Model   │◀────│          │
└──────────┘     └──────────┘     └──────────┘     └──────────┘     └──────────┘
      │                 │                │                │                │
      │ 1. POST Form    │ 2. Call Service│ 3. Build Prompt│ 4. AI Generates│
      │ 5. Return View  │ 6. Add to Model│ 7. Get Response│ 8. Send Back   │
      │ 9. Render HTML  │                │                │                │
*
*
*
* */
