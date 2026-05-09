package com.fsad.equipment.dto;

public class DashboardStats {
    private long equipmentCount;
    private long pendingRequests;
    private long approvedRequests;
    private long issuedRequests;
    private long returnedRequests;

    public DashboardStats(long equipmentCount, long pendingRequests, long approvedRequests, long issuedRequests, long returnedRequests) {
        this.equipmentCount = equipmentCount;
        this.pendingRequests = pendingRequests;
        this.approvedRequests = approvedRequests;
        this.issuedRequests = issuedRequests;
        this.returnedRequests = returnedRequests;
    }

    public long getEquipmentCount() {
        return equipmentCount;
    }

    public long getPendingRequests() {
        return pendingRequests;
    }

    public long getApprovedRequests() {
        return approvedRequests;
    }

    public long getIssuedRequests() {
        return issuedRequests;
    }

    public long getReturnedRequests() {
        return returnedRequests;
    }
}
