package com.challenge.wordfrequency.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.challenge.wordfrequency.dto.WordFrequencyDTO;
import com.challenge.wordfrequency.service.TextReaderService;
import com.challenge.wordfrequency.service.WordFrequencyService;

@RestController
@RequestMapping("/word")
public class WordFrequencyController {
    
    @Autowired
    private TextReaderService textReaderService;

    @Autowired
    private WordFrequencyService wordFrecuencyService;

    @PostMapping("frecuency")
    public ResponseEntity<List<WordFrequencyDTO>> wordFrecuencyAnalysis(@RequestParam MultipartFile file) {
        try {
            String text = textReaderService.readFile(file);
            List<WordFrequencyDTO> frecuencyMap =  wordFrecuencyService.frecuencyAnalysis(text);
            
            return ResponseEntity.ok(frecuencyMap);
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
