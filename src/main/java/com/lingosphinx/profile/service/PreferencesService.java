package com.lingosphinx.profile.service;

import com.lingosphinx.profile.dto.PreferencesDto;

public interface PreferencesService extends CrudService<PreferencesDto> {
    PreferencesDto createByCurrentUser();
    PreferencesDto readByCurrentUser();
    PreferencesDto updateByCurrentUser(PreferencesDto preferences);
}
