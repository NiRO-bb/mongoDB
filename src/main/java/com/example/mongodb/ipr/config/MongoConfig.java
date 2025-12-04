package com.example.mongodb.ipr.config;

import com.example.mongodb.ipr.dto.Patient;
import com.example.mongodb.ipr.dto.Visit;
import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import org.bson.codecs.configuration.CodecRegistry;
import org.bson.codecs.pojo.PojoCodecProvider;
import org.springframework.boot.autoconfigure.mongo.MongoProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static org.bson.codecs.configuration.CodecRegistries.fromProviders;
import static org.bson.codecs.configuration.CodecRegistries.fromRegistries;

/**
 * Создает и настраивает бины MongoClient для взаимодействия с MongoDB.
 */
@Configuration
public class MongoConfig {

    public static final String DATABASE = "clinic";

    public static final String PATIENT_COLLECTION = "patients";
    public static final String VISIT_COLLECTION = "visits";

    private final MongoProperties mongoProperties;

    public MongoConfig(MongoProperties mongoProperties) {
        this.mongoProperties = mongoProperties;
    }

    /**
     * Создает бин MongoClient с настроенным кодеком
     * - маппит документы MongoDB на POJO-классы.
     *
     * @return бин MongoClient
     */
    @Bean
    public MongoClient mongoClient() {

        CodecRegistry codecRegistry = fromRegistries(
                MongoClientSettings.getDefaultCodecRegistry(),
                fromProviders(PojoCodecProvider.builder().automatic(true).build())
        );
        ConnectionString connectionString = new ConnectionString(mongoProperties.getUri());

        MongoClientSettings settings = MongoClientSettings.builder()
                .applyConnectionString(connectionString)
                .codecRegistry(codecRegistry)
                .build();
        return MongoClients.create(settings);
    }

    /**
     * Возвращает коллекцию 'visits' для выполнения запросов.
     *
     * @return коллекция 'visits'
     */
    @Bean
    public MongoCollection<Visit> visitCollection() {
        return mongoClient().getDatabase(DATABASE).getCollection(VISIT_COLLECTION, Visit.class);
    }

    /**
     * Возвращает коллекцию 'patients' для выполнения запросов.
     *
     * @return коллекция 'patients'
     */
    @Bean
    public MongoCollection<Patient> patientCollection() {
        return mongoClient().getDatabase(DATABASE).getCollection(PATIENT_COLLECTION, Patient.class);
    }

}
