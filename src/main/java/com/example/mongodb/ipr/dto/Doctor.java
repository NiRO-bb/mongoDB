package com.example.mongodb.ipr.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Представляет структуру хранимых данных о лечащих врачах пациентов.
 *
 * @author Никита Борисов
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Doctor {

    private String name;

    private String post;

}
