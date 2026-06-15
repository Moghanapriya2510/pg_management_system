package com.pgmanagement.repository;

import com.pgmanagement.entity.Payment;
import com.pgmanagement.entity.RentRecord;
import com.pgmanagement.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByTenantOrderByCreatedAtDesc(User tenant);
    List<Payment> findByRentRecord(RentRecord rentRecord);
}
