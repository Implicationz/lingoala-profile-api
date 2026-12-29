package com.lingosphinx.profile.service;


import com.lingosphinx.profile.domain.Preferences;
import com.lingosphinx.profile.domain.Profile;
import com.lingosphinx.profile.dto.PreferencesDto;
import com.lingosphinx.profile.mapper.PreferencesMapper;
import com.lingosphinx.profile.repository.PreferencesRepository;
import com.lingosphinx.profile.repository.ProfileRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class PreferencesServiceImpl implements PreferencesService {

    private final UserService userService;
    private final PreferencesRepository preferencesRepository;
    private final ProfileRepository profileRepository;
    private final PreferencesMapper preferencesMapper;

    @Override
    public PreferencesDto create(PreferencesDto preferencesDto) {
        return createForProfile(preferencesDto, currentProfile());
    }

    @Override
    public CreateResult<PreferencesDto> findOrCreate(PreferencesDto preferencesDto) {
        var profile = currentProfile();
        return preferencesRepository.findByProfile(profile)
                .map(preferences -> new CreateResult<>(preferencesMapper.toDto(preferences), false))
                .orElseGet(() -> new CreateResult<>(createForProfile(preferencesDto, profile), true));
    }

    @Override
    public PreferencesDto createByCurrentUser() {
        return create(PreferencesDto.builder().build());
    }

    @Override
    @Transactional(readOnly = true)
    public PreferencesDto readById(Long id) {
        var preferences = preferencesRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Preferences not found"));
        return preferencesMapper.toDto(preferences);
    }

    @Override
    @Transactional(readOnly = true)
    public PreferencesDto readByCurrentUser() {
        var preferences = preferencesRepository.findByProfile(currentProfile())
                .orElseThrow(() -> new EntityNotFoundException("Preferences not found"));
        return preferencesMapper.toDto(preferences);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PreferencesDto> readAll() {
        return preferencesRepository.findAll().stream()
                .map(preferencesMapper::toDto)
                .toList();
    }

    @Override
    public PreferencesDto update(Long id, PreferencesDto preferencesDto) {
        var existingPreferences = preferencesRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Preferences not found"));

        existingPreferences.setAttributes(preferencesDto.getAttributes());
        var savedPreferences = preferencesRepository.save(existingPreferences);
        return preferencesMapper.toDto(savedPreferences);
    }

    @Override
    public PreferencesDto updateByCurrentUser(PreferencesDto preferences) {
        var existing = preferencesRepository.findByProfile(currentProfile())
                .orElseThrow(() -> new EntityNotFoundException("Preferences not found"));
        existing.setAttributes(preferences.getAttributes());
        return preferencesMapper.toDto(preferencesRepository.save(existing));
    }

    @Override
    public void delete(Long id) {
        preferencesRepository.deleteById(id);
    }

    private Profile currentProfile() {
        return profileRepository.findByUserId(userService.getCurrentUserId())
                .orElseThrow(() -> new EntityNotFoundException("Profile not found"));
    }

    private PreferencesDto createForProfile(PreferencesDto dto, Profile profile) {
        var preferences = Preferences.fromProfile(profile);
        if (dto.getAttributes() != null) {
            preferences.setAttributes(dto.getAttributes());
        }
        return preferencesMapper.toDto(preferencesRepository.save(preferences));
    }
}