package com.example.plantuml.controller;

import com.example.plantuml.service.PlantUmlService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class PlantUmlController {

    @Autowired
    private PlantUmlService plantUmlService;

    private String cachedUml;

    @GetMapping("/")
    public String showForm() {
        return "form";
    }

    // Add Chatgpt and Gemini and Llama and Mistral
    @PostMapping("/generate-script")
    public String generateScript(
            @RequestParam("text") String text,
            @RequestParam(value = "model", required = false, defaultValue = "mistral") String modelChoice,
            Model model
    ) {
        String uml = "";
        model.addAttribute("inputText", text);
        model.addAttribute("selectedModel", modelChoice);

        try {
            switch (modelChoice.toLowerCase()) {
                case "gemini":
                    uml = plantUmlService.generateUmlWithGemini(text);
                    break;
                case "llama":
                    uml = plantUmlService.generateUmlWithLlama(text);
                    break;
                case "openrouter":
                    uml = plantUmlService.generateUmlWithOpenRouter(text);
                    break;
                case "mistral":
                default:
                    uml = plantUmlService.generateUmlFromText(text);
                    break;
            }

            // Izdvoji @startuml do @enduml
            int start = uml.indexOf("@startuml");
            int end = (start != -1) ? uml.indexOf("@enduml", start) : -1;
            if (start != -1 && end != -1) {
                uml = uml.substring(start, end + "@enduml".length()).trim();
            }

            cachedUml = uml;
            model.addAttribute("umlText", uml);

            if (uml.startsWith("@startuml")) {
                String encoded = plantUmlService.encodePlantUml(uml);
                model.addAttribute("encodedUml", encoded);
            }
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Error: " + e.getMessage());
        }

        return "form";
    }
}
