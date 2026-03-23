package com.jewell.feign;

import java.util.Map;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.jewell.dto.KaragirWorkDto;


@FeignClient(name = "karagir-work-service", url = "http://localhost:8085")
public interface KaragirWorkClient {

    // 🔥 CALL INTERNAL API
    @PostMapping("/api/work/internal")
    void createWork(@RequestBody KaragirWorkDto dto);

    @GetMapping("/api/work/ledger/{karagirId}")
    Map<String, Double> getLedger(@PathVariable Long karagirId);
}