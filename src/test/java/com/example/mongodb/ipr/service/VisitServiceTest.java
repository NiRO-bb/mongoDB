package com.example.mongodb.ipr.service;

import com.example.mongodb.ipr.AbstractContainer;
import com.example.mongodb.ipr.dto.Visit;
import com.example.mongodb.ipr.util.TestUtil;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Optional;

@SpringBootTest
class VisitServiceTest extends AbstractContainer {

    private final int id = 1;
    private final String name = "NAME";

    @Autowired
    private VisitService visitService;

    @Autowired
    private TestUtil util;

    @Test
    @DisplayName("Проверка корректного поиска данных о приемах пациентов - только \"активные\" данные")
    void testGetAllNonArchiveVisits_onlyActivePatients_shouldReturnVisits() {

        util.deleteAllAndSaveIntoPatients(
                List.of(
                        util.getPatient(id, name, List.of(
                                util.getVisit(String.valueOf(id), String.valueOf(id))
                        )),
                        util.getPatient(id + 1, name, List.of(
                                util.getVisit(String.valueOf(id + 1), String.valueOf(id + 1))
                        ))
                )
        );

        List<Visit> visits = visitService.getAllNonArchiveVisits();
        Assertions.assertEquals(2, visits.size());
    }

    @Test
    @DisplayName("Проверка корректного поиска данных о приемах пациентов - есть архивные данные")
    void testGetAllNonArchiveVisits_withArchivePatients_shouldReturnOnlyActive() {

        util.deleteAllAndSaveIntoPatients(
                List.of(
                        util.getPatient(id, name, List.of(
                                util.getVisit(String.valueOf(id), String.valueOf(id)))
                        )
                ),
                List.of(
                        util.getPatient(id + 1, name, List.of(
                                util.getVisit(String.valueOf(id + 1), String.valueOf(id + 1)))
                        )
                )
        );

        List<Visit> visits = visitService.getAllNonArchiveVisits();
        Assertions.assertEquals(1, visits.size());
    }

    @Test
    @DisplayName("Проверка корректного поиска данных о приемах конкретного пациента")
    void testGetAllVisitsByPatientId_defaultPerforming_shouldReturnVisits() {

        util.deleteAllAndSaveIntoPatients(
                List.of(
                        util.getPatient(id, name, List.of(
                                util.getVisit(String.valueOf(id), String.valueOf(id))
                        )),
                        util.getPatient(id + 1, name, List.of(
                                util.getVisit(String.valueOf(id + 1), String.valueOf(id + 1)),
                                util.getVisit(String.valueOf(id + 2), String.valueOf(id + 1))
                        ))
                )
        );

        Optional<List<Visit>> optionalVisits = visitService.getAllVisitsByPatientId(
                String.valueOf(id)
        );
        Assertions.assertEquals(1, optionalVisits.get().size());
    }

    @Test
    @DisplayName("Проверка корректного поиска данных о приемах конкретного пациента - неправильный id")
    void testGetAllVisitsByPatientId_invalidId_shouldReturnEmpty() {

        util.deleteAllAndSaveIntoPatients();

        Optional<List<Visit>> optionalVisits = visitService.getAllVisitsByPatientId("0");
        Assertions.assertTrue(optionalVisits.isEmpty());
    }

    @Test
    @DisplayName("Проверка корректного поиска данных о последних приемах конкретного пациента")
    void testGetRecentVisitsByPatientId_defaultPerforming_shouldReturnVisits() {

        util.deleteAllAndSaveIntoPatients(
                List.of(
                        util.getPatient(id, name, List.of(
                                util.getVisit(String.valueOf(id), String.valueOf(id)))
                        )
                )
        );
        util.saveIntoVisits(
                List.of(
                        util.getVisit(String.valueOf(id + 1), String.valueOf(id))
                )
        );

        Optional<List<Visit>> optionalVisits = visitService.getRecentVisitsByPatientId(
                String.valueOf(id)
        );
        Assertions.assertEquals(1, optionalVisits.get().size());
    }

    @Test
    @DisplayName("Проверка корректного поиска данных о последних приемах конкретного пациента - неправильный id")
    void testGetRecentVisitsByPatientId_invalidId_shouldReturnEmpty() {

        util.deleteAllAndSaveIntoPatients();

        Optional<List<Visit>> optionalVisits = visitService.getRecentVisitsByPatientId("0");
        Assertions.assertTrue(optionalVisits.isEmpty());
    }

    @Test
    @DisplayName("Проверка очистки последних приемов пациента")
    void testDeleteRecentVisitsByPatientId_defaultPerforming_shouldReturnTrue() {

        util.deleteAllAndSaveIntoPatients(
                List.of(
                        util.getPatient(id, name, List.of(
                                util.getVisit(String.valueOf(id), String.valueOf(id)))
                        )
                )
        );
        Optional<List<Visit>> optionalVisits = visitService.getRecentVisitsByPatientId(
                String.valueOf(id)
        );
        Assertions.assertEquals(1, optionalVisits.get().size());

        boolean isDeleted = visitService.deleteRecentVisitsByPatientId(String.valueOf(id));
        Assertions.assertTrue(isDeleted);
        optionalVisits = visitService.getRecentVisitsByPatientId(
                String.valueOf(id)
        );
        Assertions.assertEquals(0, optionalVisits.get().size());
    }

    @Test
    @DisplayName("Проверка очистки последних приемов пациента - неправильный id")
    void testDeleteRecentVisitsByPatientId_invalidId_shouldReturnFalse() {

        util.deleteAllAndSaveIntoPatients();

        boolean isDeleted = visitService.deleteRecentVisitsByPatientId("0");
        Assertions.assertFalse(isDeleted);
    }

    @Test
    @DisplayName("Проверка сохранения данных о приеме пациента")
    void testSave_defaultPerforming_shouldReturnSavedVisit() {

        util.deleteAllAndSaveIntoPatients(
                List.of(
                        util.getPatient(id, name, List.of())
                )
        );

        Optional<Visit> optionalVisit = visitService.save(
                util.getVisit(
                        String.valueOf(id), String.valueOf(id)
                )
        );
        Assertions.assertTrue(optionalVisit.isPresent());

        Optional<List<Visit>> optionalAllVisits =
                visitService.getAllVisitsByPatientId(String.valueOf(id));
        Optional<List<Visit>> optionalRecentVisits =
                visitService.getRecentVisitsByPatientId(String.valueOf(id));
        Assertions.assertEquals(optionalAllVisits.get(), optionalRecentVisits.get());
    }

}
