package com.bigramsuggester.backend.controller;

import com.bigramsuggester.backend.model.BigramModel;
import com.bigramsuggester.backend.model.BigramModel.Suggestion;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/predict")
@CrossOrigin(origins = "*")  // Allow frontend to call this
public class SuggestionController {
    private final BigramModel model;

    public SuggestionController(BigramModel model) {
        this.model = model;
    }

    @GetMapping
    public List<Suggestion> getSuggestions(@RequestParam String word) {
        return model.predict(word, 5);
    }
}
