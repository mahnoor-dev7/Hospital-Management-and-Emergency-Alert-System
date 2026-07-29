public class Room {
    private String roomNumber;
    private boolean occupied;
    private String patientId;
    private boolean secured;

    public Room(String roomNumber, boolean occupied, String patientId, boolean secured) {
        this.roomNumber = roomNumber;
        this.occupied = occupied;
        this.patientId = patientId;
        this.secured = secured;
    }

    public String getRoomNumber() { return roomNumber; }
    public boolean isOccupied() { return occupied; }
    public void setOccupied(boolean occupied) { this.occupied = occupied; }
    public String getPatientId() { return patientId; }
    public void setPatientId(String patientId) { this.patientId = patientId; }
    public boolean isSecured() { return secured; }
    public void setSecured(boolean secured) { this.secured = secured; }
}
