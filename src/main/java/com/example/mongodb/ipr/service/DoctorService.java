package com.example.mongodb.ipr.service;

import com.example.mongodb.ipr.dto.Doctor;
import com.example.mongodb.ipr.dto.Patient;
import com.example.mongodb.ipr.dto.Visit;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import org.springframework.stereotype.Service;

import java.util.LinkedList;
import java.util.List;
import java.util.Optional;

/**
 * Отвечает за получение данных о лечащих врачах пациентов.
 *
 * @author Никита Борисов
 */
@Service
public class DoctorService {

    private final MongoCollection<Visit> visitCollection;

    private final MongoCollection<Patient> patientCollection;

    private final PatientService patientService;

    public DoctorService(MongoCollection<Visit> visitCollection, MongoCollection<Patient> patientCollection, PatientService patientService) {
        this.visitCollection = visitCollection;
        this.patientCollection = patientCollection;
        this.patientService = patientService;
    }

    /**
     * Возвращает список всех лечащих врачей пациента по его id
     *
     * @param patientId значение поля _id пациента
     * @return лечащие врачи
     */
    public Optional<List<Doctor>> getAllDoctorsByPatientId(String patientId) {
        if (!patientService.isPatientExists(patientId)) {
            return Optional.empty();
        }

        List<Visit> visits = new LinkedList<>();
        visitCollection.find(Filters.eq("patientId", patientId)).forEach(visits::add);

        List<Doctor> doctors = visits.stream()
                .map(Visit::getDoctor)
                .distinct()
                .toList();
        return Optional.of(doctors);
    }

    /**
     * Возвращает список всех лечащих врачей пациента по его id за историю текущей болезни
     *
     * @param patientId значение поля _id пациента
     * @return лечащие врачи
     */
    public Optional<List<Doctor>> getRecentDoctorsByPatientId(String patientId) {
        if (!patientService.isPatientExists(patientId)) {
            return Optional.empty();
        }

        Patient patient = patientCollection.find(Filters.eq("_id", patientId)).first();
        if (patient.getLastVisits() == null) {
            return Optional.of(List.of());
        }
        List<Doctor> doctors = patient.getLastVisits().stream()
                .map(Visit::getDoctor)
                .distinct()
                .toList();

        return Optional.of(doctors);
    }

}
