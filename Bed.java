public class Bed {
    private String bedId;
    private boolean isOccupied;
    private String assignedPatientId;

    public Bed(String bedId) {
        this.bedId = bedId;
        this.isOccupied = false;
        this.assignedPatientId = null;
    }

    public String getBedId() { return bedId; }
    public boolean isOccupied() { return isOccupied; }
    public String getAssignedPatientId() { return assignedPatientId; }

    public void allocate(String patientId) {
        this.isOccupied = true;
        this.assignedPatientId = patientId;
    }

    public void release() {
        this.isOccupied = false;
        this.assignedPatientId = null;
    }
}
