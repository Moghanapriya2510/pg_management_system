package com.pgmanagement.repository;

import com.pgmanagement.entity.ElectricityBill;
import com.pgmanagement.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ElectricityBillRepository extends JpaRepository<ElectricityBill, Long> {

    List<ElectricityBill> findByRoomOrderByMonthDesc(Room room);

    Optional<ElectricityBill> findByRoomAndMonth(Room room, String month);
}
