package com.example.mongodb.ipr.service;

import com.example.mongodb.ipr.AbstractContainer;
import com.example.mongodb.ipr.dto.Visit;
import com.example.mongodb.ipr.util.TestUtil;
import com.mongodb.client.ClientSession;
import com.mongodb.client.MongoCollection;
import org.bson.conversions.Bson;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;

@SpringBootTest
@ExtendWith(MockitoExtension.class)
class VisitServiceMockTest extends AbstractContainer {

    @Autowired
    private TestUtil util;

    @Autowired
    private PatientService patientService;

    @Autowired
    private VisitService visitService;

    @MockitoBean
    private MongoCollection<Visit> visitMockCollection;

    @Test
    @DisplayName("Проверка правильной работы транзакций")
    void testSave_mockService_shouldAbortTransaction() {

        Mockito.when(visitMockCollection.countDocuments(any(Bson.class))).thenReturn((long) 1);
        Mockito.when(visitMockCollection.insertOne(any(ClientSession.class), any(Visit.class))).thenThrow(new RuntimeException("test"));

        util.deleteAllAndSaveIntoPatients(
                List.of(
                        util.getPatient(1, "NAME", List.of())
                )
        );

        Assertions.assertEquals(
                0,
                patientService.getPatientById("1").get().getLastVisits().size()
        );

        Visit visit = util.getVisit("1", "1");
        visitService.save(visit);

        Assertions.assertEquals(
                0,
                patientService.getPatientById("1").get().getLastVisits().size()
        );
    }

}
