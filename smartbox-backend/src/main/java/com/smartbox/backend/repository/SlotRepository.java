package com.smartbox.backend.repository;

import com.smartbox.backend.model.Slot;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;

public interface SlotRepository extends MongoRepository<Slot, String> {
    List<Slot> findByLockerId(String lockerId);
    Slot findByLockerIdAndSlotCode(String lockerId, String slotCode);
}