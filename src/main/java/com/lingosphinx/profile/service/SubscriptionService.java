package com.lingosphinx.profile.service;

import com.lingosphinx.profile.domain.Subscription;
import com.lingosphinx.profile.dto.SubscriptionDto;

import java.util.UUID;
import java.util.function.Consumer;

public interface SubscriptionService extends CrudService<SubscriptionDto> {
    SubscriptionDto patchByUserId(UUID userId, Consumer<Subscription> patcher);

    void markPaymentSucceeded(String userId);
    void markPaymentFailed(String userId);
}
