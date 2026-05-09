package com.fsad.equipment.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.fsad.equipment.model.Equipment;

public interface EquipmentRepository extends JpaRepository<Equipment, Long> {
    List<Equipment> findByNameContainingIgnoreCaseOrCategoryContainingIgnoreCase(String name, String category);
}
