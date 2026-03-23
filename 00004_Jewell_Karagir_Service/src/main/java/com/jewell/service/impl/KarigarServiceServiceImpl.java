package com.jewell.service.impl;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jewell.dto.KarigarServiceDto;
import com.jewell.entity.KarigarService;
import com.jewell.exception.ResourceNotFoundException;
import com.jewell.repo.KarigarServiceRepository;
import com.jewell.service.KarigarServiceService;

@Service
public class KarigarServiceServiceImpl implements KarigarServiceService {

    @Autowired
    private KarigarServiceRepository karigarServiceRepository;

    @Autowired
    private ModelMapper modelMapper;

    // ✅ COMMON METHOD
    private KarigarService findOrThrow(Long id) {
        return karigarServiceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Karigar Service not found with id: " + id));
    }

    // ✅ CREATE
    @Override
    @Transactional
    public KarigarServiceDto createService(KarigarServiceDto dto) {

        KarigarService service = modelMapper.map(dto, KarigarService.class);
        service.setId(null);

        KarigarService saved = karigarServiceRepository.save(service);
        return modelMapper.map(saved, KarigarServiceDto.class);
    }

    // ✅ UPDATE
    @Override
    @Transactional
    public KarigarServiceDto updateService(Long id, KarigarServiceDto dto) {

        KarigarService service = findOrThrow(id);

        service.setName(dto.getName());
        service.setPhone(dto.getPhone());
        service.setAddress(dto.getAddress());
        service.setSpecialization(dto.getSpecialization());

        KarigarService updated = karigarServiceRepository.save(service);
        return modelMapper.map(updated, KarigarServiceDto.class);
    }

    // ✅ GET BY ID
    @Override
    public KarigarServiceDto getServiceById(Long id) {

        KarigarService service = findOrThrow(id);
        return modelMapper.map(service, KarigarServiceDto.class);
    }

    // ✅ GET ALL
    @Override
    public Page<KarigarServiceDto> getAllServices(int page, int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());

        Page<KarigarService> services = karigarServiceRepository.findAll(pageable);

        return services.map(s -> modelMapper.map(s, KarigarServiceDto.class));
    }

    // ✅ DELETE
    @Override
    @Transactional
    public void deleteService(Long id) {

        KarigarService service = findOrThrow(id);
        karigarServiceRepository.delete(service);
    }
}