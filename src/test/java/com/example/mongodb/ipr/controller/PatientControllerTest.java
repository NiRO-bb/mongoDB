package com.example.mongodb.ipr.controller;

import com.example.mongodb.ipr.dto.Patient;
import com.example.mongodb.ipr.exception.PatientUpdateException;
import com.example.mongodb.ipr.service.PatientService;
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
class PatientControllerTest {

    private PatientService patientService = Mockito.mock(PatientService.class);
    private PatientController patientController = new PatientController(patientService);

    @Test
    @DisplayName("Проверка правильной обработки запроса (получение всех пациентов) - OK status")
    void testGetAllVisits_defaultPerforming_shouldReturnOk() {
        Mockito.when(patientService.getAllNonArchivePatients()).thenReturn(List.of());
        ResponseEntity<?> response = patientController.getAllPatients();
        Assertions.assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    @DisplayName("Проверка правильной обработки запроса (получение пациента по id) - OK status")
    void testGetPatientById_defaultPerforming_shouldReturnOk() {
        Mockito.when(patientService.getPatientById(any(String.class))).thenReturn(Optional.of(new Patient()));
        ResponseEntity<?> response = patientController.getPatientById("test");
        Assertions.assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    @DisplayName("Проверка правильной обработки запроса (получение пациента по id) - NO_CONTENT status")
    void testGetPatientById_emptyResponse_shouldReturnNoContent() {
        Mockito.when(patientService.getPatientById(any(String.class))).thenReturn(Optional.empty());
        ResponseEntity<?> response = patientController.getPatientById("test");
        Assertions.assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
    }

    @Test
    @DisplayName("Проверка правильной обработки запроса (сохранение данных) - OK status")
    void testSave_defaultPerforming_shouldReturnOk() {
        Mockito.when(patientService.save(any(Patient.class))).thenReturn(Optional.of(new Patient()));
        ResponseEntity<?> response = patientController.save(new Patient());
        Assertions.assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    @DisplayName("Проверка правильной обработки запроса (сохранение данных) - BAD_REQUEST status")
    void testSave_emptyResponse_shouldReturnBadRequest() {
        Mockito.when(patientService.save(any(Patient.class))).thenReturn(Optional.empty());
        ResponseEntity<?> response = patientController.save(new Patient());
        Assertions.assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    @DisplayName("Проверка правильной обработки запроса (восстановление данных) - OK status")
    void testRecoverPatientById_defaultPerforming_shouldReturnOk() {
        Mockito.when(patientService.recoverPatientById(any(String.class))).thenReturn(Optional.of(new Patient()));
        ResponseEntity<?> response = patientController.recoverPatientById("test");
        Assertions.assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    @DisplayName("Проверка правильной обработки запроса (восстановление данных) - BAD_REQUEST status")
    void testRecoverPatientById_emptyResponse_shouldReturnBadRequest() {
        Mockito.when(patientService.recoverPatientById(any(String.class))).thenReturn(Optional.empty());
        ResponseEntity<?> response = patientController.recoverPatientById("test");
        Assertions.assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    @DisplayName("Проверка правильной обработки запроса (восстановление данных) - INTERNAL_SERVER_ERROR status")
    void testRecoverPatientById_throwException_shouldReturnInternalServerError() {
        Mockito.when(patientService.recoverPatientById(any(String.class)))
                .thenThrow(PatientUpdateException.class);
        ResponseEntity<?> response = patientController.recoverPatientById("test");
        Assertions.assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    @Test
    @DisplayName("Проверка правильной обработки запроса (архивирование данных) - OK status")
    void testDeletePatientById_defaultPerforming_shouldReturnOk() {
        Mockito.when(patientService.deletePatientById(any(String.class))).thenReturn(Optional.of(new Patient()));
        ResponseEntity<?> response = patientController.deletePatientById("test");
        Assertions.assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    @DisplayName("Проверка правильной обработки запроса (архивирование данных) - BAD_REQUEST status")
    void testDeletePatientById_emptyResponse_shouldReturnBadRequest() {
        Mockito.when(patientService.deletePatientById(any(String.class))).thenReturn(Optional.empty());
        ResponseEntity<?> response = patientController.deletePatientById("test");
        Assertions.assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    @DisplayName("Проверка правильной обработки запроса (архивирование данных) - INTERNAL_SERVER_ERROR status")
    void testDeletePatientById_throwException_shouldReturnInternalServerError() {
        Mockito.when(patientService.deletePatientById(any(String.class)))
                .thenThrow(PatientUpdateException.class);
        ResponseEntity<?> response = patientController.deletePatientById("test");
        Assertions.assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

}
