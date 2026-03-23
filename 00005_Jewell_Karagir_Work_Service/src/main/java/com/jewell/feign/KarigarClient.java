package com.jewell.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.jewell.dto.KarigarDto;

@FeignClient(name = "KARIGAR-SERVICE", url = "http://localhost:8084")
public interface KarigarClient {

    @GetMapping("/api/karigar-services/{id}")
    KarigarDto getKarigarById(@PathVariable Long id);
}