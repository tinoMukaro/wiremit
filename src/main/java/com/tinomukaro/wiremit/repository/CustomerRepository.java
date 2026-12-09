package com.tinomukaro.wiremit.repository;

import com.tinomukaro.wiremit.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
}
