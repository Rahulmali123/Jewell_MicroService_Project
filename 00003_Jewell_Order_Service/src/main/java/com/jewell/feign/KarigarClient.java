package com.jewell.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.jewell.dto.ApiResponse;
import com.jewell.dto.KarigarServiceDto;

@FeignClient(name = "KARIGAR-SERVICE", url = "http://localhost:8084")
public interface KarigarClient {

    @GetMapping("/api/karigar-services/{id}")
    ApiResponse<KarigarServiceDto> getKarigarById(@PathVariable Long id);
}