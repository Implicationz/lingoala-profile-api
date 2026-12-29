package com.lingosphinx.profile;

import com.lingosphinx.profile.controller.PreferencesController;
import com.lingosphinx.profile.dto.PreferencesDto;
import com.lingosphinx.profile.service.CreateResult;
import com.lingosphinx.profile.service.PreferencesService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class PreferencesControllerTest {
    @Test
    void createReturnsCreatedOrExistingStatus() {
        var service = mock(PreferencesService.class);
        var controller = new PreferencesController(service);
        var request = PreferencesDto.builder().build();
        var result = PreferencesDto.builder().id(1L).build();
        when(service.findOrCreate(request))
                .thenReturn(new CreateResult<>(result, true), new CreateResult<>(result, false));

        var created = controller.create(request);
        var existing = controller.create(request);

        assertEquals(HttpStatus.CREATED, created.getStatusCode());
        assertEquals(result, created.getBody());
        assertEquals(HttpStatus.OK, existing.getStatusCode());
        assertEquals(result, existing.getBody());
        verify(service, times(2)).findOrCreate(request);
    }
}
