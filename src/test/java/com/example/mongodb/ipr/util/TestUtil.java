package com.example.mongodb.ipr.util;

import com.example.mongodb.ipr.dto.Doctor;
import com.example.mongodb.ipr.dto.Patient;
import com.example.mongodb.ipr.dto.Visit;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import org.bson.BsonDocument;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedList;
import java.util.List;

@Component
public class TestUtil {

    private final MongoCollection<Visit> visitCollection;

    private final MongoCollection<Patient> patientCollection;

    public TestUtil(MongoCollection<Visit> visitCollection, MongoCollection<Patient> patientCollection) {
        this.visitCollection = visitCollection;
        this.patientCollection = patientCollection;
    }

    public void deleteAllAndSaveIntoPatients() {
        deleteAllAndSaveIntoPatients(List.of());
    }

    public void deleteAllAndSaveIntoPatients(List<Patient> patients) {

        deleteAllIntoVisits();
        deleteAllIntoPatients();

        saveIntoPatients(patients);
    }

    public void deleteAllAndSaveIntoPatients(
            List<Patient> activePatients, List<Patient> archivePatients) {

        deleteAllAndSaveIntoPatients(activePatients);

        saveArchiveIntoPatients(archivePatients);
    }

    public Visit getVisit(String id, String patientId) {
        return getVisit(id, patientId, getDoctor());
    }

    public Visit getVisit(String id, String patientId, Doctor doctor) {
        return new Visit(
                id,
                patientId,
                doctor,
                LocalDateTime.now()
        );
    }

    public Doctor getDoctor() {
        return getDoctor("testDoctorName");
    }

    public Doctor getDoctor(String name) {
        return new Doctor(
                name,
                "testDoctorPost"
        );
    }

    public Patient getPatient(int id, String name, List<Visit> visits) {
        return new Patient(
                String.valueOf(id),
                name,
                LocalDate.now(),
                visits
        );
    }

    public List<Patient> getPatients(int size) {
        return getPatients(size, 0);
    }

    public List<Patient> getPatients(int size, int offset) {
        List<Patient> patients = new LinkedList<>();
        for(int i = 0; i < size; i++) {
            patients.add(
                    getPatient(i + offset, "test", null)
            );
        }
        return patients;
    }

    private void deleteAllIntoPatients() {
        patientCollection.deleteMany(new BsonDocument());
    }

    private void saveIntoPatients(List<Patient> patients) {
        patients.forEach(patientCollection::insertOne);
        for (Patient p : patients) {
            if (p.getLastVisits() != null) {
                saveIntoVisits(p.getLastVisits());
            }
        }
    }

    private void saveArchiveIntoPatients(List<Patient> patients) {
        saveIntoPatients(patients);
        for (Patient p : patients) {
            patientCollection.updateOne(
                    Filters.eq("_id", p.getId()),
                    Updates.set("archive", true)
            );
        }
    }

    public void saveIntoVisits(List<Visit> visits) {
        visits.forEach(visitCollection::insertOne);
    }

    public long countVisitsByPatientId(String patientId) {
        return visitCollection.countDocuments(Filters.eq("patientId", patientId));
    }

    private void deleteAllIntoVisits() {
        visitCollection.deleteMany(new BsonDocument());
    }

}
