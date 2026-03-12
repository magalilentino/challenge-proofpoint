package com.challenge.wordfrequency.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class WordFrequencyDTO {
    private String word;
    private Integer frecuency;
}
