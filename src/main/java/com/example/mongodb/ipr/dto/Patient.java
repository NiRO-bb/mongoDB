package com.example.mongodb.ipr.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

/**
 * Представляет структуру хранимых данных о пациентах.
 *
 * @author Никита Борисов
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Patient {

    private String id;

    private String name;

    private LocalDate birthDate;

    private List<Visit> lastVisits;

}
