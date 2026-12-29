package com.lingosphinx.profile.service;

import com.lingosphinx.profile.dto.ProfileDto;

public interface ProfileService extends CrudService<ProfileDto> {
    ProfileDto createByCurrentUser();
    ProfileDto readByCurrentUser();
    ProfileDto updateByCurrentUser(ProfileDto profile);
}
