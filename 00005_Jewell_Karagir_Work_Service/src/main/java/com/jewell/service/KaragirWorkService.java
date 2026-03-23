package com.jewell.service;

import java.util.List;
import java.util.Map;

import com.jewell.dto.KaragirWorkDto;

public interface KaragirWorkService {

    // ❌ REMOVE FROM PUBLIC USE (only internal)
    KaragirWorkDto createFromOrder(KaragirWorkDto dto);

    // ✅ ONLY THIS FOR UI
    KaragirWorkDto updateReturn(Long id, KaragirWorkDto dto);

    List<KaragirWorkDto> getAllWork();

    KaragirWorkDto getWorkById(Long id);

    void deleteWork(Long id);

    Map<String, Double> getLedger(Long karagirId);
}