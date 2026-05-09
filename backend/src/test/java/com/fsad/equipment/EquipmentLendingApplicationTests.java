package com.fsad.equipment;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import com.fsad.equipment.dto.BorrowRequestDto;
import com.fsad.equipment.model.BorrowRequest;
import com.fsad.equipment.model.Equipment;
import com.fsad.equipment.model.RequestStatus;
import com.fsad.equipment.model.User;
import com.fsad.equipment.repository.EquipmentRepository;
import com.fsad.equipment.repository.UserRepository;
import com.fsad.equipment.service.BorrowRequestService;

@SpringBootTest
@ActiveProfiles("demo")
class EquipmentLendingApplicationTests {
    @Autowired
    private EquipmentRepository equipmentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BorrowRequestService borrowRequestService;

    @Test
    void contextLoadsAndSeedsDemoData() {
        assertThat(equipmentRepository.count()).isGreaterThan(0);
        assertThat(userRepository.findByEmail("admin@school.edu")).isPresent();
    }

    @Test
    void createsBorrowRequestAsPending() {
        Equipment equipment = equipmentRepository.findAll().get(0);
        User user = userRepository.findByEmail("student@school.edu").get();

        BorrowRequestDto dto = new BorrowRequestDto();
        dto.setEquipmentId(equipment.getId());
        dto.setBorrowerId(user.getId());
        dto.setStartDate(LocalDate.now().plusDays(10));
        dto.setEndDate(LocalDate.now().plusDays(11));
        dto.setQuantity(1);
        dto.setPurpose("Automated verification");

        BorrowRequest request = borrowRequestService.create(dto);

        assertThat(request.getStatus()).isEqualTo(RequestStatus.PENDING);
        assertThat(request.getEquipment().getId()).isEqualTo(equipment.getId());
    }
}
