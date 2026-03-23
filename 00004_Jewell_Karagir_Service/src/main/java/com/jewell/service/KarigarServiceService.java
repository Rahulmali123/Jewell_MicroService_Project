package com.jewell.service;

import org.springframework.data.domain.Page;

import com.jewell.dto.KarigarServiceDto;

public interface KarigarServiceService {

    KarigarServiceDto createService(KarigarServiceDto dto);

    KarigarServiceDto updateService(Long id, KarigarServiceDto dto);

    KarigarServiceDto getServiceById(Long id);

    Page<KarigarServiceDto> getAllServices(int page, int size);

    void deleteService(Long id);
}
