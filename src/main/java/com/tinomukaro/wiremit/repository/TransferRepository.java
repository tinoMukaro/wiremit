package com.tinomukaro.wiremit.repository;

import java.util.List;
import java.util.Optional;

import com.tinomukaro.wiremit.entity.Transfer;
import com.tinomukaro.wiremit.entity.TransferStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TransferRepository extends JpaRepository<Transfer, Long> {

    List<Transfer> findByCustomer_IdOrderByCreatedAtDescIdDesc(
            Long customerId);

    List<Transfer> findByCustomer_IdAndStatusOrderByCreatedAtDescIdDesc(
            Long customerId,
            TransferStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from Transfer t where t.id = :id")
    Optional<Transfer> findByIdForUpdate(@Param("id") Long id);
}
