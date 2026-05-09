package com.fsad.equipment.repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.fsad.equipment.model.BorrowRequest;
import com.fsad.equipment.model.RequestStatus;

public interface BorrowRequestRepository extends JpaRepository<BorrowRequest, Long> {
    List<BorrowRequest> findByBorrowerIdOrderByCreatedAtDesc(Long borrowerId);
    List<BorrowRequest> findByStatusOrderByCreatedAtDesc(RequestStatus status);
    List<BorrowRequest> findAllByOrderByCreatedAtDesc();
    long countByStatus(RequestStatus status);

    @Query("select coalesce(sum(r.quantity), 0) from BorrowRequest r " +
            "where r.equipment.id = :equipmentId " +
            "and (:ignoreRequestId is null or r.id <> :ignoreRequestId) " +
            "and r.status in :statuses " +
            "and r.startDate <= :endDate " +
            "and r.endDate >= :startDate")
    Integer reservedQuantity(@Param("equipmentId") Long equipmentId,
                             @Param("startDate") LocalDate startDate,
                             @Param("endDate") LocalDate endDate,
                             @Param("statuses") Collection<RequestStatus> statuses,
                             @Param("ignoreRequestId") Long ignoreRequestId);
}
