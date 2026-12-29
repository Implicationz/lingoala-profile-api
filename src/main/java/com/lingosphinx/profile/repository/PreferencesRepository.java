package com.lingosphinx.profile.repository;

import com.lingosphinx.profile.domain.Preferences;
import com.lingosphinx.profile.domain.Profile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PreferencesRepository extends JpaRepository<Preferences, Long> {
    Optional<Preferences> findByProfile(Profile profile);
}
