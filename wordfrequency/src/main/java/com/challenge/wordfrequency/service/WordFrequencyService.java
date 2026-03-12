package com.challenge.wordfrequency.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.challenge.wordfrequency.dto.WordFrequencyDTO;

@Service
public class WordFrequencyService {
    
    public List<WordFrequencyDTO> frecuencyAnalysis(String text) {
        Map<String, Integer> frecuencyMap = new HashMap<>();

        String[] words = text
                .toLowerCase()
                .replaceAll("[^a-záéíóúüñ\\s]", " ") 
                .trim()
                .split("\\s+");

        for (String word : words) {
            if (!word.isEmpty()) {
                frecuencyMap.put(word, frecuencyMap.getOrDefault(word, 0) + 1);
            }
        }

        return getTopTen(frecuencyMap);
    }

    public List<WordFrequencyDTO> getTopTen(Map<String, Integer> frecuencyMap) {
        return frecuencyMap.entrySet()
                .stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(10)
                .map(entry -> new WordFrequencyDTO(entry.getKey(), entry.getValue()))
                .toList();

                    
    }
}
