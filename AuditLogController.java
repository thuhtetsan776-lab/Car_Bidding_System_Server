package controllers;

import models.AuditLog;
import services.AuditLogService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class AuditLogController {
    private final AuditLogService auditLogService;

    public AuditLogController(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    // Record a new admin action
    public String recordAction(String adminId, String targetId, String action, String details) {
        AuditLog log = new AuditLog();
        log.setAdminId(adminId);
        log.setTargetId(targetId);
        log.setAction(action);
        log.setDetails(details);
        log.setTimestamp(LocalDateTime.now());

        boolean success = auditLogService.recordAction(log);
        return success ? "SUCCESS: Audit log recorded for action " + action
                       : "ERROR: Failed to record audit log.";
    }

    // Get all audit logs
    public List<AuditLog> getAllLogs() {
        return auditLogService.getAllLogs();
    }

    // Get logs by admin
    public List<AuditLog> getLogsByAdmin(String adminId) {
        return auditLogService.getLogsByAdmin(adminId);
    }

    // Get logs by target (user, auction, payment, etc.)
    public List<AuditLog> getLogsByTarget(String targetId) {
        return auditLogService.getLogsByTarget(targetId);
    }

    // Get logs by action type
    public List<AuditLog> getLogsByAction(String action) {
        return auditLogService.getLogsByAction(action);
    }

    // Retrieve a specific log
    public Optional<AuditLog> getLogById(String logId) {
        return auditLogService.getLogById(logId);
    }

    // Delete a log (admin cleanup)
    public String deleteLog(String logId) {
        boolean deleted = auditLogService.deleteLog(logId);
        return deleted ? "SUCCESS: Audit log deleted."
                       : "ERROR: Audit log not found.";
    }
}
