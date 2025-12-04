package com.example.mongodb.ipr.service;

import com.example.mongodb.ipr.dto.Patient;
import com.example.mongodb.ipr.dto.Visit;
import com.example.mongodb.ipr.exception.PatientUpdateException;
import com.mongodb.client.ClientSession;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.UpdateOptions;
import com.mongodb.client.model.Updates;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.LinkedList;
import java.util.List;
import java.util.Optional;

/**
 * Отвечает за работу с коллекцией patients.
 *
 * @author Никита Борисов
 */
@Service
@Slf4j
public class PatientService {

    private final MongoCollection<Patient> patientCollection;

    public PatientService(MongoCollection<Patient> patientCollection) {
        this.patientCollection = patientCollection;
    }

    /**
     * Возвращает активные данные обо всех пациентах.
     *
     * @return список пациентов
     */
    public List<Patient> getAllNonArchivePatients() {
        List<Patient> patients = new LinkedList<>();
        patientCollection.find(Filters.ne("archive", true)).forEach(patients::add);

        return patients;
    }

    /**
     * Возвращает данные о пациенте по его id.
     *
     * @param patientId значение поля _id пациента
     * @return данные о пациенте
     */
    public Optional<Patient> getPatientById(String patientId) {
        return Optional.ofNullable(patientCollection.find(Filters.eq("_id", patientId)).first());
    }

    /**
     * Проверяет, существует ли в базе данных пациент с определенным id.
     *
     * @param patientId значение поля _id пациента
     * @return результат проверки (true - существует, false - отсутствует)
     */
    public boolean isPatientExists(String patientId) {
        return patientCollection.countDocuments(Filters.eq("_id", patientId)) > 0;
    }

    /**
     * Проверяет, архивированы ли данные о пациенте с определенным id.
     *
     * @param patientId значение поля _id пациента
     * @return результат проверки (true - данные архивированы)
     */
    public boolean isPatientArchived(String patientId) {
        return patientCollection
                .countDocuments(Filters.and(Filters.eq("_id", patientId), Filters.eq("archive", true))) > 0;
    }

    /**
     * Добавляет/обновляет данные о пациенте,
     * если данные не архивированы.
     *
     * @param patient данные о пациенте
     * @return сохраненные данные
     */
    public Optional<Patient> save(Patient patient) {
        if (!isPatientArchived(patient.getId())) {
            if(patientCollection.updateOne(
                    Filters.eq("_id", patient.getId()),
                    Updates.combine(
                            Updates.set("name", patient.getName()),
                            Updates.set("birthDate", patient.getBirthDate())
                    ),
                    new UpdateOptions().upsert(true)
                    ).wasAcknowledged()) {
                return Optional.of(patient);
            }
        }
        return Optional.empty();
    }

    /**
     * Добавляет в список последних приемов данные о новом приеме.
     *
     * @param visit данные о приеме
     * @return подтверждение об успехе операции
     * (true - данные о приеме сохранены, false - неудачная попытка сохранения)
     */
    public boolean addVisit(Visit visit) {
        return addVisit(null, visit);
    }

    /**
     * Добавляет в список последних приемов данные о новом приеме.
     *
     * @param session сессия в MongoDB
     * @param visit данные о приеме
     * @return подтверждение об успехе операции
     * (true - данные о приеме сохранены, false - неудачная попытка сохранения)
     */
    public boolean addVisit(ClientSession session, Visit visit) {
        if (session == null) {
            return patientCollection.updateOne(
                    Filters.eq("_id", visit.getPatientId()),
                    Updates.push("lastVisits", visit)
            ).getMatchedCount() > 0;
        }

        return patientCollection.updateOne(
                session,
                Filters.eq("_id", visit.getPatientId()),
                Updates.push("lastVisits", visit)
        ).getMatchedCount() > 0;
    }

    /**
     * Архивирует данные о пациенте по его id
     *
     * @param patientId значение поля _id пациента
     * @return данные о пациенте
     * @throws PatientUpdateException при неудачной попытке обновления поля archive
     */
    public Optional<Patient> deletePatientById(String patientId) throws PatientUpdateException {
        if (!isPatientExists(patientId)) {
            return Optional.empty();
        }

        Optional<Patient> optionalDeletedPatient = getPatientById(patientId);

        boolean isDeleted = patientCollection.updateOne(
                Filters.eq("_id", patientId),
                Updates.set("archive", true)
        ).wasAcknowledged();

        if (!isDeleted) {
            log.warn("Failed to update document from 'patients' collection");
            throw new PatientUpdateException("Failed to update document from 'patients' collection.");
        }
        return optionalDeletedPatient;
    }

    /**
     * Восстанавливает данные о пациенте по его id
     *
     * @param patientId значение поля _id пациента
     * @return данные о пациенте
     * @throws PatientUpdateException при неудачной попытке обновления поля archive
     */
    public Optional<Patient> recoverPatientById(String patientId) throws PatientUpdateException {
        if (!isPatientExists(patientId)) {
            return Optional.empty();
        }

        boolean isRecovered = patientCollection.updateOne(
                Filters.eq("_id", patientId),
                Updates.set("archive", false)
        ).wasAcknowledged();

        if (!isRecovered) {
            log.warn("Failed to update document from 'patients' collection");
            throw new PatientUpdateException("Failed to update document from 'patients' collection.");
        }
        return getPatientById(patientId);
    }

}
