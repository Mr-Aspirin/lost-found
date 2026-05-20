package com.lostfound.subscription.feign;

import com.lostfound.subscription.feign.payload.ApiResponse;
import com.lostfound.subscription.feign.payload.NotificationCreateFeignRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.List;

@FeignClient(name = "notification-service")
public interface NotificationServiceClient {

    @PostMapping("/notifications/internal/batch")
    ApiResponse<Object> createBatch(
            @RequestBody List<NotificationCreateFeignRequest> requests,
            @RequestHeader("X-Internal-Token") String internalToken
    );
}
