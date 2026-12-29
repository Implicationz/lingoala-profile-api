package com.lingosphinx.profile;

import com.lingosphinx.profile.domain.Preferences;
import com.lingosphinx.profile.domain.Profile;
import com.lingosphinx.profile.dto.PreferencesDto;
import com.lingosphinx.profile.repository.PreferencesRepository;
import com.lingosphinx.profile.repository.ProfileRepository;
import com.lingosphinx.profile.service.PreferencesService;
import com.lingosphinx.profile.service.UserService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = "jwt.secret=test-secret")
@Testcontainers
@ActiveProfiles("test")
class PreferencesServiceTest {
    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15")
            .withDatabaseName("test-db")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void dbProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired private PreferencesService preferencesService;
    @Autowired private PreferencesRepository preferencesRepository;
    @Autowired private ProfileRepository profileRepository;
    @Autowired private UserService userService;

    private Profile profile;

    @BeforeEach
    void setUp() {
        profile = profileRepository.save(Profile.fromUserId(userService.getCurrentUserId()));
    }

    @AfterEach
    void cleanUp() {
        preferencesRepository.deleteAll();
        profileRepository.deleteAll();
    }

    @Test
    void findOrCreateUsesCurrentProfileAndPreservesExistingPreferences() {
        var other = profileRepository.save(Profile.fromUserId(UUID.randomUUID()));
        preferencesRepository.save(Preferences.fromProfile(other));
        var dto = PreferencesDto.builder().profileId(other.getId()).attributes(Map.of("theme", "dark")).build();

        var created = preferencesService.findOrCreate(dto);
        assertTrue(created.created());
        assertEquals(profile.getId(), created.value().getProfileId());
        assertEquals("dark", created.value().getAttributes().get("theme"));

        var found = preferencesService.findOrCreate(PreferencesDto.builder()
                .attributes(Map.of("theme", "light")).build());
        assertFalse(found.created());
        assertEquals(created.value().getId(), found.value().getId());
        assertEquals("dark", found.value().getAttributes().get("theme"));
        assertEquals(created.value().getId(), preferencesService.readByCurrentUser().getId());
    }

    @Test
    void createUpdateAndDeletePreferences() {
        var saved = preferencesService.create(PreferencesDto.builder().build());
        assertEquals(profile.getId(), saved.getProfileId());
        assertTrue(saved.getAttributes().isEmpty());
        assertEquals(saved.getId(), preferencesService.readById(saved.getId()).getId());
        assertTrue(preferencesService.readAll().stream().anyMatch(p -> p.getId().equals(saved.getId())));

        var updated = preferencesService.update(saved.getId(),
                PreferencesDto.builder().attributes(Map.of("theme", "light")).build());
        assertEquals("light", updated.getAttributes().get("theme"));
        preferencesService.delete(saved.getId());
        assertThrows(EntityNotFoundException.class, () -> preferencesService.readById(saved.getId()));
    }

    @Test
    void findOrCreateRequiresCurrentProfile() {
        profileRepository.delete(profile);
        assertThrows(EntityNotFoundException.class,
                () -> preferencesService.findOrCreate(PreferencesDto.builder().build()));
    }
}
