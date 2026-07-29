import java.util.ArrayList;
import java.util.List;
public class Patient {

    private String id;
    private String name;
    private int age;
    private String complaint;
    private String room;
    private String assignedDoctor;
    private String assignedNurse;
    private String status;
    private boolean dischargeApprovedByDoctor;

    private final List<String> treatmentNotes = new ArrayList<>();
    private final List<String> vitalsLog = new ArrayList<>();
    private final List<String> medicineLog = new ArrayList<>();
    private boolean flaggedForDoctor;
    private String flagReason;

    public Patient(String id, String name, int age, String complaint, String room,
                   String assignedDoctor, String assignedNurse, String status,
                   boolean dischargeApprovedByDoctor) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.complaint = complaint;
        this.room = room;
        this.assignedDoctor = assignedDoctor;
        this.assignedNurse = assignedNurse;
        this.status = status;
        this.dischargeApprovedByDoctor = dischargeApprovedByDoctor;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public int getAge() { return age; }
    public String getComplaint() { return complaint; }
    public String getRoom() { return room; }
    public void setRoom(String room) { this.room = room; }
    public String getAssignedDoctor() { return assignedDoctor; }
    public void setAssignedDoctor(String assignedDoctor) { this.assignedDoctor = assignedDoctor; }
    public String getAssignedNurse() { return assignedNurse; }
    public void setAssignedNurse(String assignedNurse) { this.assignedNurse = assignedNurse; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public boolean isDischargeApprovedByDoctor() { return dischargeApprovedByDoctor; }
    public void setDischargeApprovedByDoctor(boolean v) { this.dischargeApprovedByDoctor = v; }

    public boolean isFlaggedForDoctor() { return flaggedForDoctor; }
    public String getFlagReason() { return flagReason; }
    public void flagForDoctor(String reason) {
        this.flaggedForDoctor = true;
        this.flagReason = reason;
    }
    public void clearFlag() {
        this.flaggedForDoctor = false;
        this.flagReason = null;
    }

    public List<String> getTreatmentNotes() { return treatmentNotes; }
    public void addTreatmentNote(String author, String note) {
        treatmentNotes.add(DataStore.timestamp() + "|" + author + "|" + note);
    }

    public List<String> getVitalsLog() { return vitalsLog; }
    public void addVitals(String nurse, String temp, String bp, String pulse) {
        vitalsLog.add(DataStore.timestamp() + "|" + nurse + "|" + temp + "|" + bp + "|" + pulse);
    }

    public List<String> getMedicineLog() { return medicineLog; }
    public void addMedicine(String nurse, String medicine) {
        medicineLog.add(DataStore.timestamp() + "|" + nurse + "|" + medicine);
    }

    @Override
    public String toString() {
        return id + " - " + name + " (Room " + room + ") [" + status + "]";
    }
}
