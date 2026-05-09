package com.fsad.equipment.config;

import java.time.LocalDate;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import com.fsad.equipment.dto.BorrowRequestDto;
import com.fsad.equipment.model.Equipment;
import com.fsad.equipment.model.EquipmentCondition;
import com.fsad.equipment.model.Role;
import com.fsad.equipment.model.User;
import com.fsad.equipment.repository.EquipmentRepository;
import com.fsad.equipment.repository.UserRepository;
import com.fsad.equipment.service.BorrowRequestService;

@Component
public class DataSeeder implements CommandLineRunner {
    private final UserRepository userRepository;
    private final EquipmentRepository equipmentRepository;
    private final BorrowRequestService borrowRequestService;

    public DataSeeder(UserRepository userRepository,
                      EquipmentRepository equipmentRepository,
                      BorrowRequestService borrowRequestService) {
        this.userRepository = userRepository;
        this.equipmentRepository = equipmentRepository;
        this.borrowRequestService = borrowRequestService;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            createUser("Admin User", "admin@school.edu", "password", Role.ADMIN, "Operations");
            createUser("Lab Staff", "staff@school.edu", "password", Role.STAFF, "Physics Lab");
            createUser("Student User", "student@school.edu", "password", Role.STUDENT, "Grade 11");
        }
        if (equipmentRepository.count() == 0) {
            createEquipment("DSLR Camera Kit", "Media", EquipmentCondition.GOOD, 3, "Media Room", "Camera body, lens, battery charger, and tripod plate.");
            createEquipment("Arduino Robotics Box", "Electronics", EquipmentCondition.EXCELLENT, 8, "STEM Lab", "Arduino board, sensors, jumper wires, motor driver, and basic chassis.");
            createEquipment("Basketball Set", "Sports", EquipmentCondition.GOOD, 12, "Sports Store", "Outdoor basketballs for practice sessions and events.");
            createEquipment("Microscope", "Science", EquipmentCondition.FAIR, 6, "Biology Lab", "Student compound microscope for lab observations.");
            createEquipment("Portable Projector", "AV", EquipmentCondition.EXCELLENT, 2, "Admin Office", "HD projector with HDMI cable and remote.");
        }
        if (borrowRequestService.list(null, null).isEmpty()) {
            User student = userRepository.findByEmail("student@school.edu").get();
            Equipment camera = equipmentRepository.findByNameContainingIgnoreCaseOrCategoryContainingIgnoreCase("Camera", "Camera").get(0);
            BorrowRequestDto dto = new BorrowRequestDto();
            dto.setBorrowerId(student.getId());
            dto.setEquipmentId(camera.getId());
            dto.setStartDate(LocalDate.now().plusDays(1));
            dto.setEndDate(LocalDate.now().plusDays(3));
            dto.setQuantity(1);
            dto.setPurpose("Photography club event coverage");
            borrowRequestService.create(dto);
        }
    }

    private void createUser(String name, String email, String password, Role role, String department) {
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPassword(password);
        user.setRole(role);
        user.setDepartment(department);
        userRepository.save(user);
    }

    private void createEquipment(String name, String category, EquipmentCondition condition, int quantity, String location, String description) {
        Equipment equipment = new Equipment();
        equipment.setName(name);
        equipment.setCategory(category);
        equipment.setCondition(condition);
        equipment.setQuantity(quantity);
        equipment.setLocation(location);
        equipment.setDescription(description);
        equipmentRepository.save(equipment);
    }
}
