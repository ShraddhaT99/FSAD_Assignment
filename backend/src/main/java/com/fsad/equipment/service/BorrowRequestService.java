package com.fsad.equipment.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.fsad.equipment.dto.BorrowRequestDto;
import com.fsad.equipment.dto.DashboardStats;
import com.fsad.equipment.model.BorrowRequest;
import com.fsad.equipment.model.Equipment;
import com.fsad.equipment.model.RequestStatus;
import com.fsad.equipment.model.User;
import com.fsad.equipment.repository.BorrowRequestRepository;
import com.fsad.equipment.repository.EquipmentRepository;
import com.fsad.equipment.repository.UserRepository;

@Service
public class BorrowRequestService {
    private final BorrowRequestRepository requestRepository;
    private final EquipmentRepository equipmentRepository;
    private final UserRepository userRepository;

    public BorrowRequestService(BorrowRequestRepository requestRepository,
                                EquipmentRepository equipmentRepository,
                                UserRepository userRepository) {
        this.requestRepository = requestRepository;
        this.equipmentRepository = equipmentRepository;
        this.userRepository = userRepository;
    }

    public List<BorrowRequest> list(String status, Long borrowerId) {
        if (borrowerId != null) {
            return requestRepository.findByBorrowerIdOrderByCreatedAtDesc(borrowerId);
        }
        if (status != null && !status.trim().isEmpty()) {
            return requestRepository.findByStatusOrderByCreatedAtDesc(RequestStatus.valueOf(status.toUpperCase()));
        }
        return requestRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional
    public BorrowRequest create(BorrowRequestDto dto) {
        validateDates(dto.getStartDate(), dto.getEndDate());
        Equipment equipment = equipmentRepository.findById(dto.getEquipmentId())
                .orElseThrow(() -> new IllegalArgumentException("Equipment not found"));
        User borrower = userRepository.findById(dto.getBorrowerId())
                .orElseThrow(() -> new IllegalArgumentException("Borrower not found"));
        ensureAvailable(equipment, dto.getStartDate(), dto.getEndDate(), dto.getQuantity(), null);

        BorrowRequest request = new BorrowRequest();
        request.setEquipment(equipment);
        request.setBorrower(borrower);
        request.setStartDate(dto.getStartDate());
        request.setEndDate(dto.getEndDate());
        request.setQuantity(dto.getQuantity());
        request.setPurpose(dto.getPurpose());
        request.setStatus(RequestStatus.PENDING);
        request.setCreatedAt(LocalDateTime.now());
        request.setUpdatedAt(LocalDateTime.now());
        return requestRepository.save(request);
    }

    @Transactional
    public BorrowRequest transition(Long id, RequestStatus status, String note) {
        BorrowRequest request = requestRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Borrow request not found"));
        if (status == RequestStatus.APPROVED || status == RequestStatus.ISSUED) {
            ensureAvailable(request.getEquipment(), request.getStartDate(), request.getEndDate(), request.getQuantity(), request.getId());
        }
        request.setStatus(status);
        request.setAdminNote(note);
        request.setUpdatedAt(LocalDateTime.now());
        return requestRepository.save(request);
    }

    public DashboardStats stats() {
        return new DashboardStats(
                equipmentRepository.count(),
                requestRepository.countByStatus(RequestStatus.PENDING),
                requestRepository.countByStatus(RequestStatus.APPROVED),
                requestRepository.countByStatus(RequestStatus.ISSUED),
                requestRepository.countByStatus(RequestStatus.RETURNED)
        );
    }

    private void validateDates(LocalDate startDate, LocalDate endDate) {
        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("End date must be on or after start date");
        }
    }

    private void ensureAvailable(Equipment equipment, LocalDate startDate, LocalDate endDate, int quantity, Long ignoreRequestId) {
        List<RequestStatus> blockingStatuses = Arrays.asList(RequestStatus.APPROVED, RequestStatus.ISSUED);
        Integer reserved = requestRepository.reservedQuantity(equipment.getId(), startDate, endDate, blockingStatuses, ignoreRequestId);
        int remaining = equipment.getQuantity() - (reserved == null ? 0 : reserved);
        if (quantity > remaining) {
            throw new IllegalArgumentException("Only " + remaining + " unit(s) available for the selected dates");
        }
    }
}
