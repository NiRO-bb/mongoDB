package com.example.mongodb.ipr.service;

import com.example.mongodb.ipr.AbstractContainer;
import com.example.mongodb.ipr.dto.Doctor;
import com.example.mongodb.ipr.util.TestUtil;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Optional;

@SpringBootTest
class DoctorServiceTest extends AbstractContainer {

    private final int id = 0;
    private final String name = "NAME";

    @Autowired
    private DoctorService doctorService;

    @Autowired
    private TestUtil util;

    @Test
    @DisplayName("Проверка корректного получения данных о лечащих врачах пациента")
    void testGetAllDoctorsByPatientId_defaultPerforming_shouldReturnDoctors() {

        util.deleteAllAndSaveIntoPatients(
                List.of(
                        util.getPatient(id, name, List.of(
                                util.getVisit(
                                        String.valueOf(id),
                                        String.valueOf(id),
                                        util.getDoctor("doctor_1")
                                )
                        ))
                )
        );
        util.saveIntoVisits(List.of(
                util.getVisit(
                        String.valueOf(id + 1),
                        String.valueOf(id),
                        util.getDoctor("doctor_2")
                )
        ));

        Optional<List<Doctor>> optionalDoctors = doctorService.getAllDoctorsByPatientId(
                String.valueOf(id)
        );
        Assertions.assertEquals(2, optionalDoctors.get().size());
    }

    @Test
    @DisplayName("Проверка корректного получения данных о лечащих врачах пациента - неправильный id")
    void testGetAllDoctorsByPatientId_invalidId_shouldReturnEmpty() {

        util.deleteAllAndSaveIntoPatients();

        Optional<List<Doctor>> optionalDoctors = doctorService.getAllDoctorsByPatientId("0");
        Assertions.assertTrue(optionalDoctors.isEmpty());
    }

    @Test
    @DisplayName("Проверка корректного получения данных о лечащих врачах за последние приемы")
    void testGetRecentDoctorsByPatientId_defaultPerforming_shouldReturnRecentDoctors() {

        String doctorName = "doctor_1";

        util.deleteAllAndSaveIntoPatients(
                List.of(
                        util.getPatient(id, name, List.of(
                                util.getVisit(
                                        String.valueOf(id),
                                        String.valueOf(id),
                                        util.getDoctor(doctorName)
                                )
                        ))
                )
        );
        util.saveIntoVisits(List.of(
                util.getVisit(
                        String.valueOf(id + 1),
                        String.valueOf(id),
                        util.getDoctor("doctor_2")
                )
        ));

        Optional<List<Doctor>> optionalDoctors = doctorService.getRecentDoctorsByPatientId(
                String.valueOf(id)
        );
        Assertions.assertEquals(1, optionalDoctors.get().size());
        Assertions.assertEquals(doctorName, optionalDoctors.get().getFirst().getName());
    }

    @Test
    @DisplayName("Проверка корректного получения данных о лечащих врачах за последние приемы - неправильный id")
    void testGetRecentDoctorsByPatientId_invalidId_shouldReturnEmpty() {

        util.deleteAllAndSaveIntoPatients();

        Optional<List<Doctor>> optionalDoctors = doctorService.getRecentDoctorsByPatientId("0");
        Assertions.assertTrue(optionalDoctors.isEmpty());
    }

}
