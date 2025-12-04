package com.example.mongodb.ipr.controller;

import com.example.mongodb.ipr.dto.Visit;
import com.example.mongodb.ipr.service.VisitService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class VisitControllerTest {

    private VisitService visitService = Mockito.mock(VisitService.class);
    private VisitController visitController = new VisitController(visitService);

    @Test
    @DisplayName("Проверка правильной обработки запроса (получение всех приемов) - OK status")
    void testGetAllVisits_defaultPerforming_shouldReturnOk() {
        Mockito.when(visitService.getAllNonArchiveVisits()).thenReturn(List.of());
        ResponseEntity<?> response = visitController.getAllVisits();
        Assertions.assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    @DisplayName("Проверка правильной обработки запроса (получение всех приемов пациента) - OK status")
    void testGetAllVisitsForPatientById_defaultPerforming_shouldReturnOk() {
        Mockito.when(visitService.getAllVisitsByPatientId(any(String.class)))
                .thenReturn(Optional.of(List.of()));
        ResponseEntity<?> response = visitController.getAllVisitsForPatientById("test");
        Assertions.assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    @DisplayName("Проверка правильной обработки запроса (получение всех приемов пациента) - BAD_REQUEST status")
    void testGetAllVisitsForPatientById_emptyResponse_shouldReturnBadRequest() {
        Mockito.when(visitService.getAllVisitsByPatientId(any(String.class)))
                .thenReturn(Optional.empty());
        ResponseEntity<?> response = visitController.getAllVisitsForPatientById("test");
        Assertions.assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    @DisplayName("Проверка правильной обработки запроса (получение всех недавних приемов пациента) - OK status")
    void testGetRecentVisitsForPatientById_defaultPerforming_shouldReturnOk() {
        Mockito.when(visitService.getRecentVisitsByPatientId(any(String.class)))
                .thenReturn(Optional.of(List.of()));
        ResponseEntity<?> response = visitController.getRecentVisitsForPatientById("test");
        Assertions.assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    @DisplayName("Проверка правильной обработки запроса (получение всех недавних приемов пациента) - BAD_REQUEST status")
    void testGetRecentVisitsForPatientById_emptyResponse_shouldReturnBadRequest() {
        Mockito.when(visitService.getRecentVisitsByPatientId(any(String.class)))
                .thenReturn(Optional.empty());
        ResponseEntity<?> response = visitController.getRecentVisitsForPatientById("test");
        Assertions.assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    @DisplayName("Проверка правильной обработки запроса (сохранение данных) - OK status")
    void testSave_defaultPerforming_shouldReturnOk() {
        Mockito.when(visitService.save(any(Visit.class))).thenReturn(Optional.of(new Visit()));
        ResponseEntity<?> response = visitController.save(new Visit());
        Assertions.assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    @DisplayName("Проверка правильной обработки запроса (сохранение данных) - NO_CONTENT status")
    void testSave_emptyResponse_shouldReturnNoContent() {
        Mockito.when(visitService.save(any(Visit.class))).thenReturn(Optional.empty());
        ResponseEntity<?> response = visitController.save(new Visit());
        Assertions.assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
    }

    @Test
    @DisplayName("Проверка правильной обработки запроса (очистка списка недавних приемов) - NO_CONTENT status")
    void testDeleteRecentVisitsForPatientById_defaultPerforming_shouldReturnNoContent() {
        Mockito.when(visitService.deleteRecentVisitsByPatientId(any(String.class))).thenReturn(true);
        ResponseEntity<?> response = visitController.deleteRecentVisitsForPatientById("test");
        Assertions.assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
    }

    @Test
    @DisplayName("Проверка правильной обработки запроса (очистка списка недавних приемов) - BAD_REQUEST status")
    void testDeleteRecentVisitsForPatientById_falseResponse_shouldReturnBadRequest() {
        Mockito.when(visitService.deleteRecentVisitsByPatientId(any(String.class))).thenReturn(false);
        ResponseEntity<?> response = visitController.deleteRecentVisitsForPatientById("test");
        Assertions.assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

}
