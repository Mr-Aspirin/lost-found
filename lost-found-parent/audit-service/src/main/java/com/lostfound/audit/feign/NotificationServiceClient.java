package com.lostfound.audit.feign;

import com.lostfound.audit.feign.payload.ApiResponse;
import com.lostfound.audit.feign.payload.NotificationCreateFeignRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "notification-service")
public interface NotificationServiceClient {

    @PostMapping("/notifications/internal")
    ApiResponse<Object> create(
            @RequestBody NotificationCreateFeignRequest request,
            @RequestHeader("X-Internal-Token") String internalToken
    );
}
