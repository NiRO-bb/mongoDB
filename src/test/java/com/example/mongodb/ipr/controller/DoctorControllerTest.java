package com.example.mongodb.ipr.controller;

import com.example.mongodb.ipr.service.DoctorService;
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
class DoctorControllerTest {

    private DoctorService doctorService = Mockito.mock(DoctorService.class);
    private DoctorController doctorController = new DoctorController(doctorService);

    @Test
    @DisplayName("Проверка корректной обработки запроса (получение списка лечащих врачей) - OK status")
    void testGetAllDoctorsByPatientId_defaultPerforming_shouldReturnOk() {
        Mockito.when(doctorService.getAllDoctorsByPatientId(any(String.class)))
                .thenReturn(Optional.of(List.of()));
        ResponseEntity<?> response = doctorController.getAllDoctorsByPatientId("test");
        Assertions.assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    @DisplayName("Проверка корректной обработки запроса (получение списка лечащих врачей) - BAD_REQUEST status")
    void testGetAllDoctorsByPatientId_emptyResponse_shouldReturnBabRequest() {
        Mockito.when(doctorService.getAllDoctorsByPatientId(any(String.class)))
                .thenReturn(Optional.empty());
        ResponseEntity<?> response = doctorController.getAllDoctorsByPatientId("test");
        Assertions.assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    @DisplayName("Проверка корректной обработки запроса (получение списка текущих лечащих врачей) - OK status")
    void testGetRecentDoctorsByPatientId_defaultPerforming_shouldReturnOk() {
        Mockito.when(doctorService.getRecentDoctorsByPatientId(any(String.class)))
                .thenReturn(Optional.of(List.of()));
        ResponseEntity<?> response = doctorController.getRecentDoctorsByPatientId("test");
        Assertions.assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    @DisplayName("Проверка корректной обработки запроса (получение списка текущих лечащих врачей) - BAD_REQUEST status")
    void testGetRecentDoctorsByPatientId_emptyResponse_shouldReturnBabRequest() {
        Mockito.when(doctorService.getRecentDoctorsByPatientId(any(String.class)))
                .thenReturn(Optional.empty());
        ResponseEntity<?> response = doctorController.getRecentDoctorsByPatientId("test");
        Assertions.assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

}
