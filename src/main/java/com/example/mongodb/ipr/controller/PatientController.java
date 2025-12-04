package com.example.mongodb.ipr.controller;

import com.example.mongodb.ipr.dto.Patient;
import com.example.mongodb.ipr.exception.PatientUpdateException;
import com.example.mongodb.ipr.service.PatientService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Optional;

/**
 * Предоставляет эндпоинты для взаимодействия с хранимыми данными о пациентах:
 * 1. Просмотр всех активных (не архивированных) данных о пациентах;
 * 2. Просмотр данных о конкретном пациенте по его id;
 * 3. Добавление/обновление информации о пациенте;
 * 4. "Архивирование" данных о пациенте - данные будут скрыты при просмотре всех пациентов;
 * 5. Восстановление данных о пациенте - отмена архивирования
 *
 * @author Никита Борисов
 */
@RestController
@RequestMapping("/api/patient")
@Slf4j
public class PatientController {

    private final PatientService patientService;

    public PatientController(PatientService patientService) {
        this.patientService = patientService;
    }

    /**
     * Возвращает список всех активных (не архивированных) данных о пациентах.
     *
     * @return список пациентов
     */
    @GetMapping("/all")
    public ResponseEntity<?> getAllPatients() {
        List<Patient> patients = patientService.getAllNonArchivePatients();
        log.info("/api/patient/all returns {} patient(-s)", patients.size());
        return new ResponseEntity<>(patients, HttpStatus.OK);
    }

    /**
     * Возвращает информацию о пациенте по его id.
     *
     * @param patientId значение поля _id пациента
     * @return данные о пациенте
     */
    @GetMapping("/{patientId}")
    public ResponseEntity<?> getPatientById(@PathVariable("patientId") String patientId) {
        Optional<Patient> optionalPatient = patientService.getPatientById(patientId);
        if (optionalPatient.isPresent()) {
            log.info("/api/patient/{} returns patient's data", patientId);
            return new ResponseEntity<>(optionalPatient.get(), HttpStatus.OK);
        }
        log.debug("/api/patient/{} do nothing - patient not exists", patientId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    /**
     * Сохранение/обновление информации о пациенте.
     * По умолчанию, данные о новом пациент будут считаться активными.
     * Список приемов будет пуст.
     *
     * @param patient данные о пациенте, которые будут сохранены
     * @return сохраненный объект Patient
     */
    @PutMapping("/save")
    public ResponseEntity<?> save(@RequestBody Patient patient) {
        Optional<Patient> optionalPatient = patientService.save(patient);
        if (optionalPatient.isPresent()) {
            Patient savedPatient = optionalPatient.get();
            log.info("/api/patient/save save patient (id = {}) successfully", savedPatient.getId());
            return new ResponseEntity<>(savedPatient, HttpStatus.OK);
        }
        log.debug("/api/patient/save do nothing - patient (id = {}) is archived", patient.getId());
        return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    }

    /**
     * Восстанавливает данные о пациенте по id пациента.
     *
     * @param patientId значение поля _id пациента
     * @return данные о пациенте
     */
    @PatchMapping("/recover/{patientId}")
    public ResponseEntity<?> recoverPatientById(@PathVariable("patientId") String patientId) {
        try {
            Optional<Patient> optionalPatient = patientService.recoverPatientById(patientId);
            if (optionalPatient.isPresent()) {
                log.info("/api/patient/recover/{} recover patient successfully", patientId);
                return new ResponseEntity<>(optionalPatient.get(), HttpStatus.OK);
            }
            log.debug("/api/patient/recover/{} do nothing - patient not exists", patientId);
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        } catch (PatientUpdateException updateException) {
            log.warn("/api/patient/recover/{} failed patient recovery", patientId);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Архивирует данные о пациенте по его id
     *
     * @param patientId значение поля _id пациента
     * @return данные о пациенте
     */
    @DeleteMapping("/delete/{patientId}")
    public ResponseEntity<?> deletePatientById(@PathVariable("patientId") String patientId) {
        try {
            Optional<Patient> optionalPatient = patientService.deletePatientById(patientId);
            if (optionalPatient.isPresent()) {
                log.info("/api/patient/delete/{} delete patient successfully", patientId);
                return new ResponseEntity<>(optionalPatient.get(), HttpStatus.OK);
            }
            log.debug("/api/patient/delete/{} do nothing - patient not exists", patientId);
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        } catch (PatientUpdateException updateException) {
            log.warn("/api/patient/delete/{} failed patient deleting", patientId);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

}
