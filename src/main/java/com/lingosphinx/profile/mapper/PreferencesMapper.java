package com.lingosphinx.profile.mapper;

import com.lingosphinx.profile.domain.Preferences;
import com.lingosphinx.profile.dto.PreferencesDto;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", builder = @Builder(disableBuilder = true))
public interface PreferencesMapper {
    @Mapping(target = "profileId", source = "profile.id")
    PreferencesDto toDto(Preferences preferences);
    @Mapping(target = "profile", ignore = true)
    Preferences toEntity(PreferencesDto preferencesDto);
}