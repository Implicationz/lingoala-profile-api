package com.lingosphinx.profile.dto;

import lombok.*;

import java.util.Map;


@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PreferencesDto {

    private Long id;
    private Long profileId;
    private Map<String, Object> attributes;
}