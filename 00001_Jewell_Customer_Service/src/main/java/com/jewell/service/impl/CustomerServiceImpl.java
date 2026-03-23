package com.jewell.service.impl;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.jewell.dto.CustomerDto;
import com.jewell.entity.Customer;
import com.jewell.exception.ResourceNotFoundException;
import com.jewell.repo.CustomerRepository;
import com.jewell.service.CustomerService;

@Service
public class CustomerServiceImpl implements CustomerService {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ModelMapper modelMapper;

    // ✅ CREATE
    @Override
    public CustomerDto createCustomer(CustomerDto customerDto) {
        Customer customer = modelMapper.map(customerDto, Customer.class);
        Customer saved = customerRepository.save(customer);
        return modelMapper.map(saved, CustomerDto.class);
    }

    // ✅ UPDATE
    @Override
    public CustomerDto updateCustomer(Long id, CustomerDto customerDto) {

        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer not found with id: " + id));

        customer.setName(customerDto.getName());
        customer.setEmail(customerDto.getEmail());
        customer.setPhone(customerDto.getPhone());
        customer.setAddress(customerDto.getAddress());

        Customer updated = customerRepository.save(customer);
        return modelMapper.map(updated, CustomerDto.class);
    }

    // ✅ GET BY ID
    @Override
    public CustomerDto getCustomerById(Long id) {

        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer not found with id: " + id));

        return modelMapper.map(customer, CustomerDto.class);
    }

    // ✅ GET ALL (PAGINATION)
    @Override
    public Page<CustomerDto> getAllCustomers(int page, int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        Page<Customer> customers = customerRepository.findAll(pageable);

        return customers.map(c -> modelMapper.map(c, CustomerDto.class));
    }

    // ✅ DELETE
    @Override
    public void deleteCustomer(Long id) {

        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer not found with id: " + id));

        customerRepository.delete(customer);
    }
}