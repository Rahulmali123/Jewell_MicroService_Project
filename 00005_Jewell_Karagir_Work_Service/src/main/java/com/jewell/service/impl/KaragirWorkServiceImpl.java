package com.jewell.service.impl;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jewell.dto.KaragirWorkDto;
import com.jewell.entity.KaragirWork;
import com.jewell.enums.Status;
import com.jewell.exception.BadRequestException;
import com.jewell.exception.ExternalServiceException;
import com.jewell.exception.ResourceNotFoundException;
import com.jewell.feign.OrderClient;
import com.jewell.repo.KaragirWorkRepository;
import com.jewell.service.KaragirWorkService;

import feign.FeignException;

@Service
public class KaragirWorkServiceImpl implements KaragirWorkService {

    @Autowired
    private KaragirWorkRepository repo;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private OrderClient orderClient;

    // ✅ COMMON METHOD
    private KaragirWork findOrThrow(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Work not found with id: " + id));
    }

    // =========================
    // CREATE FROM ORDER
    // =========================
    @Override
    @Transactional
    public KaragirWorkDto createFromOrder(KaragirWorkDto dto) {

        if (dto.getOrderId() == null)
            throw new BadRequestException("Order ID is required");

        KaragirWork work = modelMapper.map(dto, KaragirWork.class);

        // ✅ Convert issueWeight to grams if coming from order
        work.setIssueWeight(safe(work.getIssueWeight()) * 1000); // 0.01 kg → 10 g

        work.setReturnWeight(0.0);
        work.setWastage(0.0);
        work.setIssueDate(LocalDate.now());
        work.setStatus(Status.PENDING);

        KaragirWork saved = repo.save(work);
        return modelMapper.map(saved, KaragirWorkDto.class);
    }

    // =========================
    // UPDATE RETURN + ORDER SYNC
    // =========================
    @Override
    @Transactional
    public KaragirWorkDto updateReturn(Long id, KaragirWorkDto dto) {

        KaragirWork work = findOrThrow(id);

        double issueWeight = safe(work.getIssueWeight()); // grams
        double returnWeight = safe(dto.getReturnWeight()); // grams, input must also be in grams

        if (returnWeight < 0)
            throw new BadRequestException("Return weight cannot be negative");

        if (returnWeight > issueWeight)
            throw new BadRequestException("Return weight cannot be greater than issue weight");

        double wastage = issueWeight - returnWeight;

        // ✅ UPDATE WORK
        work.setReturnWeight(returnWeight);
        work.setWastage(wastage);
        work.setReturnDate(LocalDate.now());

        // ✅ STATUS LOGIC
        if (returnWeight == 0) {
            work.setStatus(Status.PENDING);
        } else if (Math.abs(returnWeight - issueWeight) < 0.0001) {
            work.setStatus(Status.COMPLETED);
        } else {
            work.setStatus(Status.PARTIAL);
        }

        KaragirWork saved = repo.save(work);

        // =========================
        // UPDATE ORDER (Feign)
        // =========================
        if (saved.getOrderId() != null) {

            Map<String, Object> payload = new HashMap<>();
            payload.put("returnWeight", returnWeight);
            payload.put("wastage", wastage);
            payload.put("status", work.getStatus().name());
            payload.put("totalGoldWeight", returnWeight);

            try {
                orderClient.updateOrderAfterReturn(saved.getOrderId(), payload);
            } catch (FeignException ex) {
                throw new ExternalServiceException("Order Service failed: " + ex.getMessage());
            }
        }

        return modelMapper.map(saved, KaragirWorkDto.class);
    }

    // =========================
    // GET ALL
    // =========================
    @Override
    public List<KaragirWorkDto> getAllWork() {
        return repo.findAll()
                .stream()
                .map(w -> modelMapper.map(w, KaragirWorkDto.class))
                .toList();
    }

    // =========================
    // GET BY ID
    // =========================
    @Override
    public KaragirWorkDto getWorkById(Long id) {
        return modelMapper.map(findOrThrow(id), KaragirWorkDto.class);
    }

    // =========================
    // DELETE
    // =========================
    @Override
    @Transactional
    public void deleteWork(Long id) {
        KaragirWork work = findOrThrow(id);
        repo.delete(work);
    }

    // =========================
    // LEDGER
    // =========================
    @Override
    public Map<String, Double> getLedger(Long karagirId) {

        List<KaragirWork> works = repo.findByKaragirId(karagirId);

        double totalIssue = works.stream().mapToDouble(w -> safe(w.getIssueWeight())).sum();
        double totalReturn = works.stream().mapToDouble(w -> safe(w.getReturnWeight())).sum();
        double totalLabour = works.stream().mapToDouble(w -> safe(w.getLabourCharge())).sum();

        Map<String, Double> ledger = new HashMap<>();
        ledger.put("totalIssue", totalIssue);
        ledger.put("totalReturn", totalReturn);
        ledger.put("wastage", totalIssue - totalReturn);
        ledger.put("totalLabour", totalLabour);

        return ledger;
    }

    private double safe(Double val) {
        return val != null ? val : 0.0;
    }
}