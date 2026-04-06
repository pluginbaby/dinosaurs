package org.froneus.dinosaurs.integration;

import org.froneus.dinosaurs.domain.model.DinosaurStatus;
import org.froneus.dinosaurs.infrastructure.adapter.in.rest.dto.DinosaurRequest;
import org.froneus.dinosaurs.infrastructure.adapter.out.persistence.DinosaurEntity;
import org.froneus.dinosaurs.infrastructure.adapter.out.persistence.JpaDinosaurRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.testcontainers.containers.KafkaContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDateTime;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests using Testcontainers for external dependencies:
 * - PostgreSQL container (real database, production-like)
 * - Kafka container (real broker, production-like)
 *
 * Requires Docker to be running.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@Testcontainers
class DinosaurContainerIntegrationTest {

    private static final String BASE_URL = "/dinosaurs";

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>(
            DockerImageName.parse("postgres:16-alpine"))
            .withDatabaseName("dinosaursdb")
            .withUsername("test")
            .withPassword("test");

    @Container
    static KafkaContainer kafka = new KafkaContainer(
            DockerImageName.parse("confluentinc/cp-kafka:7.5.0"));

    @DynamicPropertySource
    static void overrideProperties(DynamicPropertyRegistry registry) {
        // PostgreSQL
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.datasource.driver-class-name", () -> "org.postgresql.Driver");
        registry.add("spring.jpa.database-platform", () -> "org.hibernate.dialect.PostgreSQLDialect");
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");

        // Kafka
        registry.add("spring.kafka.bootstrap-servers", kafka::getBootstrapServers);
    }

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private JpaDinosaurRepository jpaDinosaurRepository;

    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = JsonMapper.builder()
            .findAndAddModules()
            .build();

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        jpaDinosaurRepository.deleteAll();
    }

    @Test
    void shouldCreateDinosaur() throws Exception {
        DinosaurRequest request = DinosaurRequest.builder()
                .name("Tyrannosaurus Rex")
                .species("Theropod")
                .discoveryDate(LocalDateTime.of(1902, 1, 1, 0, 0))
                .extinctionDate(LocalDateTime.of(2030, 12, 31, 23, 59, 59))
                .build();

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Tyrannosaurus Rex"))
                .andExpect(jsonPath("$.status").value("ALIVE"))
                .andExpect(jsonPath("$.id").isNotEmpty());
    }

    @Test
    void shouldReturnConflictForDuplicateName() throws Exception {
        createSampleDinosaur("Velociraptor");

        DinosaurRequest request = DinosaurRequest.builder()
                .name("Velociraptor")
                .species("Theropod")
                .discoveryDate(LocalDateTime.of(1924, 1, 1, 0, 0))
                .extinctionDate(LocalDateTime.of(2030, 12, 31, 23, 59, 59))
                .build();

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }

    @Test
    void shouldReturnBadRequestForInvalidDateRange() throws Exception {
        DinosaurRequest request = DinosaurRequest.builder()
                .name("BadDino")
                .species("Theropod")
                .discoveryDate(LocalDateTime.of(2030, 1, 1, 0, 0))
                .extinctionDate(LocalDateTime.of(1902, 12, 31, 23, 59, 59))
                .build();

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnBadRequestForMissingFields() throws Exception {
        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldGetAllDinosaurs() throws Exception {
        createSampleDinosaur("Dino1");
        createSampleDinosaur("Dino2");

        mockMvc.perform(get(BASE_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void shouldGetDinosaurById() throws Exception {
        DinosaurEntity saved = createSampleDinosaur("GetById");

        mockMvc.perform(get(BASE_URL + "/" + saved.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("GetById"));
    }

    @Test
    void shouldReturn404WhenDinosaurNotFound() throws Exception {
        mockMvc.perform(get(BASE_URL + "/99999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldUpdateDinosaur() throws Exception {
        DinosaurEntity saved = createSampleDinosaur("ToUpdate");

        DinosaurRequest updateRequest = DinosaurRequest.builder()
                .name("Updated")
                .species("Updated Species")
                .discoveryDate(LocalDateTime.of(1900, 1, 1, 0, 0))
                .extinctionDate(LocalDateTime.of(2040, 12, 31, 23, 59, 59))
                .build();

        mockMvc.perform(put(BASE_URL + "/" + saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated"));
    }

    @Test
    void shouldNotUpdateExtinctDinosaur() throws Exception {
        DinosaurEntity extinct = jpaDinosaurRepository.save(DinosaurEntity.builder()
                .name("ExtinctDino")
                .species("Theropod")
                .discoveryDate(LocalDateTime.of(1900, 1, 1, 0, 0))
                .extinctionDate(LocalDateTime.of(2020, 1, 1, 0, 0))
                .status(DinosaurStatus.EXTINCT)
                .build());

        DinosaurRequest updateRequest = DinosaurRequest.builder()
                .name("ExtinctDino Updated")
                .species("Theropod")
                .discoveryDate(LocalDateTime.of(1900, 1, 1, 0, 0))
                .extinctionDate(LocalDateTime.of(2040, 12, 31, 23, 59, 59))
                .build();

        mockMvc.perform(put(BASE_URL + "/" + extinct.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldDeleteDinosaur() throws Exception {
        DinosaurEntity saved = createSampleDinosaur("ToDelete");

        mockMvc.perform(delete(BASE_URL + "/" + saved.getId()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get(BASE_URL + "/" + saved.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturn404WhenDeletingNonExistent() throws Exception {
        mockMvc.perform(delete(BASE_URL + "/99999"))
                .andExpect(status().isNotFound());
    }

    private DinosaurEntity createSampleDinosaur(String name) {
        return jpaDinosaurRepository.save(DinosaurEntity.builder()
                .name(name)
                .species("Theropod")
                .discoveryDate(LocalDateTime.of(1902, 1, 1, 0, 0))
                .extinctionDate(LocalDateTime.of(2030, 12, 31, 23, 59, 59))
                .status(DinosaurStatus.ALIVE)
                .build());
    }
}

