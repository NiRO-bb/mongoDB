package com.example.mongodb.ipr.service;

import com.example.mongodb.ipr.AbstractContainer;
import com.example.mongodb.ipr.dto.Patient;
import com.example.mongodb.ipr.util.TestUtil;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Optional;

@SpringBootTest
class PatientServiceTest extends AbstractContainer {

    @Autowired
    private PatientService patientService;

    @Autowired
    private TestUtil util;

    @Test
    @DisplayName("Проверка получения данных о клиентах - нет архивированных данных")
    void testGetAllNonArchivePatients_noArchivePatients_shouldReturnAll() {

        int patientAmount = 5;

        util.deleteAllAndSaveIntoPatients(
                util.getPatients(patientAmount)
        );

        var patients = patientService.getAllNonArchivePatients();

        Assertions.assertEquals(patientAmount, patients.size());
    }

    @Test
    @DisplayName("Проверка получения данных о клиентах - есть архивированные данные")
    void testGetAllNonArchivePatients_withArchivePatients_shouldReturnJustActive() {

        int patientAmount = 3;

        util.deleteAllAndSaveIntoPatients(
                util.getPatients(patientAmount),
                util.getPatients(patientAmount, patientAmount)
        );

        var patients = patientService.getAllNonArchivePatients();

        Assertions.assertEquals(patientAmount, patients.size());
    }

    @Test
    @DisplayName("Проверка получения данных о клиентах - только архивированные данные")
    void testGetAllNonArchivePatients_onlyArchivePatients_shouldReturnEmpty() {

        int patientAmount = 3;

        util.deleteAllAndSaveIntoPatients(
                List.of(),
                util.getPatients(patientAmount)
        );

        var patients = patientService.getAllNonArchivePatients();

        Assertions.assertEquals(0, patients.size());
    }

    @Test
    @DisplayName("Проверка поиска пациента по его id")
    void testGetPatientById_defaultPerforming_shouldReturnPatient() {

        int id = 100;
        String name = "NAME";

        util.deleteAllAndSaveIntoPatients(
                List.of(util.getPatient(id, name, null))
        );

        Optional<Patient> optionalPatient = patientService.getPatientById(String.valueOf(id));

        Assertions.assertTrue(optionalPatient.isPresent());

        Assertions.assertEquals(name, optionalPatient.get().getName());
    }

    @Test
    @DisplayName("Проверка поиска пациента по его id - пациент отсутствует/неправильный id")
    void testGetPatientById_invalidId_shouldReturnEmpty() {

        util.deleteAllAndSaveIntoPatients();

        Optional<Patient> optionalPatient = patientService.getPatientById(String.valueOf("1"));

        Assertions.assertTrue(optionalPatient.isEmpty());
    }

    @Test
    @DisplayName("Проверка статуса данных пациента - активные")
    void testIsPatientArchived_activePatient_shouldReturnFalse() {

        util.deleteAllAndSaveIntoPatients(
                util.getPatients(1)
        );

        boolean isArchived = patientService.isPatientArchived("1");

        Assertions.assertFalse(isArchived);
    }

    @Test
    @DisplayName("Проверка статуса данных пациента - архивированы")
    void testIsPatientArchived_archivePatient_shouldReturnTrue() {

        int id = 1;

        util.deleteAllAndSaveIntoPatients(
                List.of(),
                List.of(util.getPatient(id, "test", null))
        );

        boolean isArchived = patientService.isPatientArchived(String.valueOf(id));

        Assertions.assertTrue(isArchived);
    }

    @Test
    @DisplayName("Проверка корректного обновления данных пациента - новый пациент")
    void testSave_newPatient_shouldSave() {

        int id = 1;
        String name = "NAME";

        util.deleteAllAndSaveIntoPatients();

        Optional<Patient> savedPatient = patientService.save(util.getPatient(id, name, null));

        Optional<Patient> foundedPatient = patientService.getPatientById(String.valueOf(id));

        if (savedPatient.isEmpty() || foundedPatient.isEmpty()) {
            Assertions.fail();
        }

        Assertions.assertEquals(
                savedPatient.get(),
                foundedPatient.get()
        );
        Assertions.assertEquals(name, foundedPatient.get().getName());
    }

    @Test
    @DisplayName("Проверка корректного обновления данных пациента - архивированные данные")
    void testSave_archivePatient_shouldReturnEmpty() {

        int id = 1;
        String name = "NAME";
        Patient patient = util.getPatient(id, name, null);

        util.deleteAllAndSaveIntoPatients(
                List.of(),
                List.of(patient)
        );

        Optional<Patient> savedPatient = patientService.save(patient);

        Assertions.assertTrue(savedPatient.isEmpty());
    }

    @Test
    @DisplayName("Проверка корректного сохранения данных о приеме")
    void testAddVisit_defaultPerforming_shouldSaveVisit() {

        int id = 1;

        util.deleteAllAndSaveIntoPatients(
                List.of(util.getPatient(id, "test", null))
        );

        boolean isAdded = patientService.addVisit(
                util.getVisit("1", String.valueOf(id))
        );
        Assertions.assertTrue(isAdded);

        Optional<Patient> optionalPatient = patientService.getPatientById(String.valueOf(id));
        Assertions.assertEquals(1, optionalPatient.get().getLastVisits().size());
    }

    @Test
    @DisplayName("Проверка корректного сохранения данных о приеме - неправильный id")
    void testAddVisit_invalidId_shouldReturnFalse() {

        util.deleteAllAndSaveIntoPatients();

        boolean isAdded = patientService.addVisit(
                util.getVisit("1", "1")
        );
        Assertions.assertFalse(isAdded);
    }

    @Test
    @DisplayName("Проверка корректного архивирования данных пациента")
    void testDeletePatientById_defaultPerforming_shouldMarkAsArchive() {

        int id = 1;

        util.deleteAllAndSaveIntoPatients(
                List.of(util.getPatient(id, "test", null))
        );

        Optional<Patient> optionalPatient = patientService.deletePatientById(String.valueOf(id));
        Assertions.assertTrue(optionalPatient.isPresent());

        boolean isArchive = patientService.isPatientArchived(String.valueOf(id));
        Assertions.assertTrue(isArchive);
    }

    @Test
    @DisplayName("Проверка корректного архивирования данных пациента - неправильный id")
    void testDeletePatientById_invalidId_shouldReturnEmpty() {

        util.deleteAllAndSaveIntoPatients();

        Optional<Patient> optionalPatient = patientService.deletePatientById("1");
        Assertions.assertTrue(optionalPatient.isEmpty());
    }

    @Test
    @DisplayName("Проверка корректного восстановления данных пациента")
    void testRecoverPatientById_defaultPerforming_shouldMarkAsNonArchive() {

        int id = 1;

        util.deleteAllAndSaveIntoPatients(
                List.of(),
                List.of(util.getPatient(id, "test", null))
        );

        Optional<Patient> optionalPatient = patientService.recoverPatientById(String.valueOf(id));
        Assertions.assertTrue(optionalPatient.isPresent());

        boolean isArchive = patientService.isPatientArchived(String.valueOf(id));
        Assertions.assertFalse(isArchive);
    }

    @Test
    @DisplayName("Проверка корректного восстановления данных пациента - неправильный id")
    void testRecoverPatientById_invalidId_shouldReturnEmpty() {

        util.deleteAllAndSaveIntoPatients();

        Optional<Patient> optionalPatient = patientService.recoverPatientById("1");
        Assertions.assertTrue(optionalPatient.isEmpty());
    }

}
