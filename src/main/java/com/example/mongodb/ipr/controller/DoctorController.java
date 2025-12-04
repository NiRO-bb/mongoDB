package com.example.mongodb.ipr.controller;

import com.example.mongodb.ipr.dto.Doctor;
import com.example.mongodb.ipr.service.DoctorService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Optional;

/**
 * Предоставляет эндпоинты для взаимодействия с хранимыми данными о лечащих врачах:
 * 1. Просмотр данных обо всех лечащих врачах пациента;
 * 2. Просмотр данных обо всех лечащих врачах пациента за историю текущей болезни;
 *
 * @author Никита Борисов
 */
@RestController
@RequestMapping("/api/doctor")
@Slf4j
public class DoctorController {

    private final DoctorService doctorService;

    public DoctorController(DoctorService doctorService) {
        this.doctorService = doctorService;
    }

    /**
     * Возвращает список всех лечащих врачей пациента.
     *
     * @param patientId значение поля _id пациента
     * @return список всех лечащих врачей пациента
     */
    @GetMapping("/all/{patientId}")
    public ResponseEntity<?> getAllDoctorsByPatientId(@PathVariable("patientId") String patientId) {
        Optional<List<Doctor>> optionalDoctors = doctorService.getAllDoctorsByPatientId(patientId);
        if (optionalDoctors.isPresent()) {
            List<Doctor> doctors = optionalDoctors.get();
            log.info("/api/doctor/all/{} returns {} doctor(-s)", patientId, doctors.size());
            return new ResponseEntity<>(doctors, HttpStatus.OK);
        }
        log.debug("/api/doctor/all/{} do nothing - patient not exists", patientId);
        return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    }

    /**
     * Возвращает список всех лечащих врачей пациента за историю текущей болезни.
     *
     * @param patientId значение поля _id пациента
     * @return список всех лечащих врачей пациента за историю текущей болезни
     */
    @GetMapping("/recent/{patientId}")
    public ResponseEntity<?> getRecentDoctorsByPatientId(@PathVariable("patientId") String patientId) {
        Optional<List<Doctor>> optionalDoctors = doctorService.getRecentDoctorsByPatientId(patientId);
        if (optionalDoctors.isPresent()) {
            List<Doctor> doctors = optionalDoctors.get();
            log.info("/api/doctor/recent/{} returns {} doctor(-s)", patientId, doctors.size());
            return new ResponseEntity<>(doctors, HttpStatus.OK);
        }
        log.debug("/api/doctor/recent/{} do nothing - patient not exists", patientId);
        return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    }

}
