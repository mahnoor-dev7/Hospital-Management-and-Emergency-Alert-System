
public class Alert {

    private String id;
    private String type;
    private String room;
    private Priority priority;
    private AlertStatus status;
    private String timestamp;
    private String sentBy;
    private String acknowledgedBy;
    private String acknowledgedAt;
    private String resolvedBy;
    private String resolvedAt;
    private String onSiteNurse;

    public Alert(String id, String type, String room, Priority priority, AlertStatus status,
                 String timestamp, String sentBy, String acknowledgedBy, String acknowledgedAt,
                 String resolvedBy, String resolvedAt, String onSiteNurse) {
        this.id = id;
        this.type = type;
        this.room = room;
        this.priority = priority;
        this.status = status;
        this.timestamp = timestamp;
        this.sentBy = sentBy;
        this.acknowledgedBy = acknowledgedBy;
        this.acknowledgedAt = acknowledgedAt;
        this.resolvedBy = resolvedBy;
        this.resolvedAt = resolvedAt;
        this.onSiteNurse = onSiteNurse;
    }

    public static Priority priorityFor(String type) {
        switch (type) {
            case "Fire":
            case "Cardiac Arrest":
            case "Medical Emergency":
                return Priority.CRITICAL;
            case "Security Threat":
            case "Ambulance Required":
                return Priority.HIGH;
            case "Equipment Failure":
                return Priority.MEDIUM;
            default:
                return Priority.LOW;
        }
    }

    public String getId() { return id; }
    public String getType() { return type; }
    public String getRoom() { return room; }
    public Priority getPriority() { return priority; }
    public AlertStatus getStatus() { return status; }
    public void setStatus(AlertStatus status) { this.status = status; }
    public String getTimestamp() { return timestamp; }
    public String getSentBy() { return sentBy; }

    public String getAcknowledgedBy() { return acknowledgedBy; }
    public String getAcknowledgedAt() { return acknowledgedAt; }
    public void acknowledge(String by) {
        this.acknowledgedBy = by;
        this.acknowledgedAt = DataStore.timestamp();
        this.status = AlertStatus.ACKNOWLEDGED;
    }

    public String getResolvedBy() { return resolvedBy; }
    public String getResolvedAt() { return resolvedAt; }
    public void resolve(String by) {
        this.resolvedBy = by;
        this.resolvedAt = DataStore.timestamp();
        this.status = AlertStatus.RESOLVED;
    }

    public String getOnSiteNurse() { return onSiteNurse; }
    public void setOnSiteNurse(String onSiteNurse) { this.onSiteNurse = onSiteNurse; }

    public void escalate() {
        if (this.status == AlertStatus.PENDING) {
            this.status = AlertStatus.ESCALATED;
        }
    }

    public boolean isMedical() {
        return type.equals("Cardiac Arrest") || type.equals("Medical Emergency");
    }

    public boolean isSecurityRelated() {
        return type.equals("Fire") || type.equals("Security Threat");
    }
}
