package com.fsad.equipment.service;

import java.util.List;
import org.springframework.stereotype.Service;
import com.fsad.equipment.model.Equipment;
import com.fsad.equipment.repository.EquipmentRepository;

@Service
public class EquipmentService {
    private final EquipmentRepository equipmentRepository;

    public EquipmentService(EquipmentRepository equipmentRepository) {
        this.equipmentRepository = equipmentRepository;
    }

    public List<Equipment> list(String query) {
        if (query == null || query.trim().isEmpty()) {
            return equipmentRepository.findAll();
        }
        return equipmentRepository.findByNameContainingIgnoreCaseOrCategoryContainingIgnoreCase(query, query);
    }

    public Equipment get(Long id) {
        return equipmentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Equipment not found"));
    }

    public Equipment create(Equipment equipment) {
        return equipmentRepository.save(equipment);
    }

    public Equipment update(Long id, Equipment input) {
        Equipment equipment = get(id);
        equipment.setName(input.getName());
        equipment.setCategory(input.getCategory());
        equipment.setCondition(input.getCondition());
        equipment.setQuantity(input.getQuantity());
        equipment.setLocation(input.getLocation());
        equipment.setDescription(input.getDescription());
        return equipmentRepository.save(equipment);
    }

    public void delete(Long id) {
        equipmentRepository.deleteById(id);
    }
}
