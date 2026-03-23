package com.jewell.service;

import org.springframework.data.domain.Page;

import com.jewell.dto.CustomerDto;

public interface CustomerService {

    CustomerDto createCustomer(CustomerDto customerDto);

    CustomerDto updateCustomer(Long id, CustomerDto customerDto);

    CustomerDto getCustomerById(Long id);

    Page<CustomerDto> getAllCustomers(int page, int size);

    void deleteCustomer(Long id);
}
