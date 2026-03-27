package stackly.banking_core_system.service;



import stackly.banking_core_system.entity.AuditLog;

import java.util.List;

public interface AuditService {

    void log(String entityType, String entityId, String action, String performedBy, String details);

    List<AuditLog> getLogsByEntity(String entityType, String entityId);

    List<AuditLog> getLogsByAction(String action);
}