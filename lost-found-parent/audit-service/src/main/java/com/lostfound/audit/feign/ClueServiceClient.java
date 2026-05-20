package com.lostfound.audit.feign;

import com.lostfound.audit.feign.payload.ApiResponse;
import com.lostfound.audit.feign.payload.ClueStatusUpdateFeignRequest;
import com.lostfound.audit.feign.payload.ClueSummaryResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "clue-service")
public interface ClueServiceClient {

    @GetMapping("/clues/{id}")
    ApiResponse<ClueSummaryResponse> getById(@PathVariable("id") Long id);

    @PutMapping("/clues/{id}/status")
    ApiResponse<ClueSummaryResponse> updateStatus(
            @PathVariable("id") Long id,
            @RequestBody ClueStatusUpdateFeignRequest request,
            @RequestHeader("X-User-Id") String userId,
            @RequestHeader("X-Username") String username,
            @RequestHeader("X-User-Nickname") String nickname,
            @RequestHeader("X-User-Roles") String roles
    );
}
