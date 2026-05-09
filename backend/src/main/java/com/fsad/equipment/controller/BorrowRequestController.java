package com.fsad.equipment.controller;

import java.util.List;
import javax.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.fsad.equipment.dto.BorrowRequestDto;
import com.fsad.equipment.dto.DashboardStats;
import com.fsad.equipment.dto.StatusUpdateRequest;
import com.fsad.equipment.model.BorrowRequest;
import com.fsad.equipment.model.RequestStatus;
import com.fsad.equipment.service.BorrowRequestService;

@RestController
@RequestMapping("/api/requests")
public class BorrowRequestController {
    private final BorrowRequestService borrowRequestService;

    public BorrowRequestController(BorrowRequestService borrowRequestService) {
        this.borrowRequestService = borrowRequestService;
    }

    @GetMapping
    public List<BorrowRequest> list(@RequestParam(required = false) String status,
                                    @RequestParam(required = false) Long borrowerId) {
        return borrowRequestService.list(status, borrowerId);
    }

    @PostMapping
    public BorrowRequest create(@Valid @RequestBody BorrowRequestDto dto) {
        return borrowRequestService.create(dto);
    }

    @PatchMapping("/{id}/approve")
    public BorrowRequest approve(@PathVariable Long id, @RequestBody(required = false) StatusUpdateRequest request) {
        return borrowRequestService.transition(id, RequestStatus.APPROVED, note(request));
    }

    @PatchMapping("/{id}/reject")
    public BorrowRequest reject(@PathVariable Long id, @RequestBody(required = false) StatusUpdateRequest request) {
        return borrowRequestService.transition(id, RequestStatus.REJECTED, note(request));
    }

    @PatchMapping("/{id}/issue")
    public BorrowRequest issue(@PathVariable Long id, @RequestBody(required = false) StatusUpdateRequest request) {
        return borrowRequestService.transition(id, RequestStatus.ISSUED, note(request));
    }

    @PatchMapping("/{id}/return")
    public BorrowRequest markReturned(@PathVariable Long id, @RequestBody(required = false) StatusUpdateRequest request) {
        return borrowRequestService.transition(id, RequestStatus.RETURNED, note(request));
    }

    @PatchMapping("/{id}/cancel")
    public BorrowRequest cancel(@PathVariable Long id, @RequestBody(required = false) StatusUpdateRequest request) {
        return borrowRequestService.transition(id, RequestStatus.CANCELLED, note(request));
    }

    @GetMapping("/stats")
    public DashboardStats stats() {
        return borrowRequestService.stats();
    }

    private String note(StatusUpdateRequest request) {
        return request == null ? null : request.getNote();
    }
}
