package com.tinomukaro.wiremit.repository;

import java.util.Optional;

import com.tinomukaro.wiremit.entity.Recipient;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RecipientRepository extends JpaRepository<Recipient, Long> {

    Optional<Recipient> findByIdAndCustomer_Id(
            Long id,
            Long customerId);
}
