package com.example.mongodb.ipr.service;

import com.example.mongodb.ipr.dto.Patient;
import com.example.mongodb.ipr.dto.Visit;
import com.mongodb.client.ClientSession;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.TransactionBody;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;

/**
 * Отвечает за работу с коллекцией visits.
 *
 * @author Никита Борисов
 */
@Service
@Slf4j
public class VisitService {

    private final PatientService patientService;

    private final MongoClient mongoClient;

    private final MongoCollection<Visit> visitCollection;

    private final MongoCollection<Patient> patientCollection;

    public VisitService(PatientService patientService, MongoClient mongoClient, MongoCollection<Visit> visitCollection, MongoCollection<Patient> patientCollection) {
        this.mongoClient = mongoClient;
        this.visitCollection = visitCollection;
        this.patientService = patientService;
        this.patientCollection = patientCollection;
    }

    /**
     * Возвращает данные обо всех приемах пациентов,
     * данные которые отмечены как "активные".
     *
     * @return список данных о приемах
     */
    public List<Visit> getAllNonArchiveVisits() {
        Iterator<Patient> patientsIterator = patientCollection.find(Filters.ne("archive", true)).iterator();

        List<Visit> activeVisits = new LinkedList<>();
        while (patientsIterator.hasNext()) {
            Patient p = patientsIterator.next();

            Iterable<Visit> visitIterable = visitCollection.find(Filters.eq("patientId", p.getId()));
            visitIterable.forEach(activeVisits::add);
        }
        return activeVisits;
    }

    /**
     * Возвращает данные обо всех приемах пациента по его id
     *
     * @param patientId значение поля _id пациента
     * @return список данных о приемах
     */
    public Optional<List<Visit>> getAllVisitsByPatientId(String patientId) {
        if (!patientService.isPatientExists(patientId)) {
            return Optional.empty();
        }

        Iterable<Visit> visitIterable = visitCollection.find(Filters.eq("patientId", patientId));

        List<Visit> visits = new LinkedList<>();
        visitIterable.forEach(visits::add);

        return Optional.of(visits);
    }

    /**
     * Возвращает данные о последних приемах пациента по его id
     *
     * @param patientId значение поля _id пациента
     * @return список данных о приемах
     */
    public Optional<List<Visit>> getRecentVisitsByPatientId(String patientId) {
        Optional<Patient> optionalPatient = patientService.getPatientById(patientId);

        if (optionalPatient.isPresent()) {
            List<Visit> patientVisits = optionalPatient.get().getLastVisits();
            if (patientVisits != null) {
                return Optional.of(patientVisits);
            }
            return Optional.of(List.of());
        }

        return Optional.empty();
    }

    /**
     * Очищает список последних приемов пациента по его id.
     *
     * @param patientId значение поля _id пациента
     * @return подтверждение успеха операции
     * (true - операция проведена успешно, false - произошла ошибка)
     */
    public boolean deleteRecentVisitsByPatientId(String patientId) {
        if (!patientService.isPatientExists(patientId)) {
            return false;
        }

        return patientCollection
                .updateOne(Filters.eq("_id", patientId), Updates.set("lastVisits", Collections.emptyList()))
                .wasAcknowledged();
    }

    /**
     * Добавляет данные о новом приеме в список всех приемов пациента,
     * а также в список последних приемов пациента.
     *
     * @param visit данные о приеме
     * @return сохраненные данные о приеме
     */
    public Optional<Visit> save(Visit visit) {

        try(ClientSession session = mongoClient.startSession()) {
            boolean isVisitExists = visitCollection.countDocuments(Filters.eq("_id", visit.getId())) > 0;
            boolean isPatientArchive = patientService.isPatientArchived(visit.getPatientId());

            if (!isVisitExists && !isPatientArchive) {
                TransactionBody<Boolean> transactionBody = () ->
                        patientService.addVisit(session, visit)
                                && visitCollection.insertOne(session, visit).wasAcknowledged();

                if (session.withTransaction(transactionBody)) {
                    return Optional.of(visit);
                }
            }
            return Optional.empty();
        }
        catch (Exception exception) {
            log.error("Failed to save visit data: {}", exception.getMessage(), exception);
            return Optional.empty();
        }
    }

}
