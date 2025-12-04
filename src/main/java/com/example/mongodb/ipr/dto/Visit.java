package com.example.mongodb.ipr.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * Представляет структуру хранимых данных о приемах пациентов.
 *
 * @author Никита Борисов
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Visit {

    private String id;

    private String patientId;

    private Doctor doctor;

    private LocalDateTime time = LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES);

}
