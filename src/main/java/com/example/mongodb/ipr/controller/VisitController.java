package com.example.mongodb.ipr.controller;

import com.example.mongodb.ipr.dto.Visit;
import com.example.mongodb.ipr.service.VisitService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Optional;

/**
 * Предоставляет эндпоинты для взаимодействия с хранимыми данными о приемах:
 * 1. Просмотр данных обо всех приемах;
 * 2. Просмотр данных обо всех приемах конкретного пациента;
 * 3. Просмотр данных о последних приемах пациента;
 * 4. Добавление данных о новом приеме;
 * 5. Очистка списка последних приемов пациента.
 *
 * @author Никита Борисов
 */
@RestController
@RequestMapping("/api/visit")
@Slf4j
public class VisitController {

    private final VisitService visitService;

    public VisitController(VisitService visitService) {
        this.visitService = visitService;
    }

    /**
     * Возвращает список всех приемов всех пациентов.
     *
     * @return
     */
    @GetMapping("/all")
    public ResponseEntity<?> getAllVisits() {
        List<Visit> visits = visitService.getAllNonArchiveVisits();
        log.info("/api/visit/all returns {} visits(-s)", visits.size());
        return new ResponseEntity<>(visits, HttpStatus.OK);
    }

    /**
     * Возвращает список всех приемов конкретного пациента по его id.
     *
     * @param patientId значение поля _id пациента
     * @return список приемов
     */
    @GetMapping("/all/{patientId}")
    public ResponseEntity<?> getAllVisitsForPatientById(@PathVariable("patientId") String patientId) {
        Optional<List<Visit>> optionalVisits = visitService.getAllVisitsByPatientId(patientId);
        if (optionalVisits.isPresent()) {
            log.info("/api/visit/{} returns visit's data", patientId);
            return new ResponseEntity<>(optionalVisits.get(), HttpStatus.OK);
        }
        log.debug("/api/visit/{} do nothing - patient not exists", patientId);
        return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    }

    /**
     * Возвращает список последних приемов (приемов, совершенных в рамках текущей болезни)
     * конкретного пациента по его id.
     *
     * @param patientId значение поля _id пациента
     * @return список приемов
     */
    @GetMapping("/recent/{patientId}")
    public ResponseEntity<?> getRecentVisitsForPatientById(@PathVariable("patientId") String patientId) {
        Optional<List<Visit>> optionalVisits = visitService.getRecentVisitsByPatientId(patientId);
        if (optionalVisits.isPresent()) {
            List<Visit> visits = optionalVisits.get();
            log.info("/api/visit/recent/{} returns {} visit(-s)", patientId, visits.size());
            return new ResponseEntity<>(visits, HttpStatus.OK);
        }
        log.debug("/api/visit/recent/{} do nothing - patient not exists", patientId);
        return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    }

    /**
     * Добавление данных о новом приеме.
     * Дата и время приема заполняются автоматически.
     *
     * @param visit данные о приеме, которые будут сохранены
     * @return данные о приеме
     */
    @PutMapping("/save")
    public ResponseEntity<?> save(@RequestBody Visit visit) {
        Optional<Visit> optionalVisit = visitService.save(visit);
        if (optionalVisit.isPresent()) {
            Visit savedVisit = optionalVisit.get();
            log.info("/api/visit/save save visit (id = {}) successfully", savedVisit.getId());
            return new ResponseEntity<>(savedVisit, HttpStatus.OK);
        }
        log.debug("/api/visit/save do nothing - visit with id={} already written", visit.getId());
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    /**
     * Очищает список последних приемов (приемов, совершенных в рамках текущей болезни)
     * пациента по его id.
     * Очистка списка равнозначна окончанию лечения пациента.
     *
     * @param patientId значение поля _id пациента
     * @return подтверждение удаления (NO_CONTENT) или сообщение об ошибке (BAD_REQUEST)
     */
    @DeleteMapping("/delete/recent/{patientId}")
    public ResponseEntity<?> deleteRecentVisitsForPatientById(@PathVariable("patientId") String patientId) {
        boolean isDeleted = visitService.deleteRecentVisitsByPatientId(patientId);
        if (isDeleted) {
            log.info("/api/visit/delete/recent/{} delete recent visits successfully", patientId);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        log.debug("/api/visit/delete/recent/{} do nothing - patient not exists", patientId);
        return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    }
    
}
