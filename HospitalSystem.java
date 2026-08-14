import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;

public class HospitalSystem {
    private final List<Patient> patients = new ArrayList<>();
    private final List<Bed> beds = new ArrayList<>();
    private final Scanner scanner = new Scanner(System.in);

    public static final int TOTAL_BEDS = 20;
    public static final int WARD_NUMBER = 1;

    public HospitalSystem() {

        for (int i = 1; i <= TOTAL_BEDS; i++) {
            beds.add(new Bed(String.format("B%02d", i)));
        }
    }

    public List<Patient> getPatients() { return patients; }
    public List<Bed> getBeds() { return beds; }



    public void run() {
        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = getIntInput("Select an option: ");
            switch (choice) {
                case 1 -> registerPatientMenu();
                case 2 -> searchPatientMenu();
                case 3 -> updatePatientMenu();
                case 4 -> deletePatientMenu();
                case 5 -> displayAllPatientsMenu();
                case 6 -> allocateBedMenu();
                case 7 -> releaseBedMenu();
                case 8 -> displayWardLayout();
                case 9 -> displayAvailableBedsMenu();
                case 10 -> displayOccupiedBedsMenu();
                case 11 -> generateWardReport();
                case 12 -> sortPatientsMenu();
                case 0 -> {
                    running = false;
                    System.out.println("Exiting MediCare Hospital System. Goodbye!");
                }
                default -> System.out.println("Invalid selection. Try again.");
            }
        }
    }

    private void printMainMenu() {
        System.out.println("\n--- MEDICARE HOSPITAL ADMISSION SYSTEM ---");
        System.out.println("1. Register Patient");
        System.out.println("2. Search Patient by ID");
        System.out.println("3. Update Patient Details");
        System.out.println("4. Delete Patient");
        System.out.println("5. Display All Registered Patients");
        System.out.println("6. Allocate Bed to Inpatient");
        System.out.println("7. Release Bed");
        System.out.println("8. Display Ward Layout (4x5)");
        System.out.println("9. Display Available Beds");
        System.out.println("10. Display Occupied Beds");
        System.out.println("11. Generate Ward Report");
        System.out.println("12. Sort Patients (by Surname / ID)");
        System.out.println("0. Exit");
    }



    public boolean registerPatient(Patient patient) {
        if (patient == null || searchPatient(patient.getPatientId()) != null) {
            return false;
        }
        patients.add(patient);
        return true;
    }

    public Patient searchPatient(String patientId) {
        for (Patient p : patients) {
            if (p.getPatientId().equalsIgnoreCase(patientId)) {
                return p;
            }
        }
        return null;
    }

    public boolean updatePatient(String patientId, String firstName, String lastName, int age, String gender, String condition) {
        Patient p = searchPatient(patientId);
        if (p == null) return false;
        p.setFirstName(firstName);
        p.setLastName(lastName);
        p.setAge(age);
        p.setGender(gender);
        p.setMedicalCondition(condition);
        return true;
    }

    public boolean deletePatient(String patientId) {
        Patient p = searchPatient(patientId);
        if (p == null) return false;

        if (p instanceof Inpatient inp) {
            if (inp.getBedNumber() != null) {
                releaseBed(inp.getBedNumber());
            }
        }
        return patients.remove(p);
    }

    public void sortPatientsBySurname() {
        patients.sort(Comparator.comparing(Patient::getLastName, String.CASE_INSENSITIVE_ORDER));
    }

    public void sortPatientsById() {
        patients.sort(Comparator.comparing(Patient::getPatientId, String.CASE_INSENSITIVE_ORDER));
    }

    public Bed findBed(String bedId) {
        for (Bed b : beds) {
            if (b.getBedId().equalsIgnoreCase(bedId)) {
                return b;
            }
        }
        return null;
    }

    public boolean areAllBedsOccupied() {
        return getAvailableBeds().isEmpty();
    }

    public boolean allocateBed(String patientId, String bedId) {
        if (areAllBedsOccupied()) {
            return false;
        }

        Patient patient = searchPatient(patientId);
        if (patient == null || patient.getCategory() != PatientCategory.INPATIENT) {
            return false;
        }

        Bed bed = findBed(bedId);
        if (bed == null || bed.isOccupied()) {
            return false;
        }

        bed.allocate(patientId);
        if (patient instanceof Inpatient inp) {
            inp.setBedNumber(bed.getBedId());
            inp.setWardNumber(WARD_NUMBER);
        }
        return true;
    }

    public boolean releaseBed(String bedId) {
        Bed bed = findBed(bedId);
        if (bed == null || !bed.isOccupied()) {
            return false;
        }

        String patientId = bed.getAssignedPatientId();
        Patient patient = searchPatient(patientId);
        if (patient instanceof Inpatient inp) {
            inp.setBedNumber(null);
        }

        bed.release();
        return true;
    }

    public List<Bed> getAvailableBeds() {
        List<Bed> available = new ArrayList<>();
        for (Bed b : beds) {
            if (!b.isOccupied()) available.add(b);
        }
        return available;
    }

    public List<Bed> getOccupiedBeds() {
        List<Bed> occupied = new ArrayList<>();
        for (Bed b : beds) {
            if (b.isOccupied()) occupied.add(b);
        }
        return occupied;
    }

    public void displayWardLayout() {
        System.out.println("\n=== Ward Bed Layout (4 x 5 Layout) ===");
        for (int i = 0; i < beds.size(); i++) {
            Bed b = beds.get(i);
            String status = b.isOccupied() ? "[" + b.getBedId() + ":X]" : "[" + b.getBedId() + "]";
            System.out.print(status + "\t");
            if ((i + 1) % 5 == 0) {
                System.out.println();
            }
        }
        System.out.println("Legend: [BedID:X] = Occupied | [BedID] = Available\n");
    }

    public int getTotalRegisteredPatients() { return patients.size(); }
    public int getTotalOccupiedBeds() { return getOccupiedBeds().size(); }

    public double getOccupancyPercentage() {
        return ((double) getTotalOccupiedBeds() / TOTAL_BEDS) * 100.0;
    }

    public void generateWardReport() {
        System.out.println("\n===========================================");
        System.out.println("    MEDICARE HOSPITAL WARD REPORT          ");
        System.out.println("===========================================");
        System.out.println("Total Registered Patients: " + getTotalRegisteredPatients());
        System.out.println("Total Occupied Beds:       " + getTotalOccupiedBeds() + " / " + TOTAL_BEDS);
        System.out.println("Total Available Beds:      " + getAvailableBeds().size() + " / " + TOTAL_BEDS);
        System.out.printf("Ward Occupancy Rate:       %.2f%%\n", getOccupancyPercentage());
        System.out.println("===========================================\n");
    }

    // --- Interactive Helper Methods ---

    private void registerPatientMenu() {
        System.out.print("Enter Patient ID: ");
        String id = scanner.nextLine().trim();
        System.out.print("Enter First Name: ");
        String fname = scanner.nextLine().trim();
        System.out.print("Enter Last Name: ");
        String lname = scanner.nextLine().trim();
        int age = getIntInput("Enter Age: ");
        System.out.print("Enter Gender: ");
        String gender = scanner.nextLine().trim();
        System.out.print("Enter Medical Condition: ");
        String condition = scanner.nextLine().trim();

        System.out.println("Select Category (1. INPATIENT, 2. OUTPATIENT, 3. EMERGENCY): ");
        int catChoice = getIntInput("Choice: ");
        PatientCategory cat = switch (catChoice) {
            case 1 -> PatientCategory.INPATIENT;
            case 2 -> PatientCategory.OUTPATIENT;
            default -> PatientCategory.EMERGENCY;
        };

        Patient patient;
        if (cat == PatientCategory.INPATIENT) {
            patient = new Inpatient(id, fname, lname, age, gender, condition, WARD_NUMBER, null);
        } else {
            patient = new Patient(id, fname, lname, age, gender, condition, cat);
        }

        if (registerPatient(patient)) {
            System.out.println("Patient registered successfully!");
        } else {
            System.out.println("Error: Registration failed. Patient ID may already exist.");
        }
    }

    private void searchPatientMenu() {
        System.out.print("Enter Patient ID to Search: ");
        String id = scanner.nextLine().trim();
        Patient p = searchPatient(id);
        if (p != null) {
            System.out.println("\nPatient Found:");
            p.displayDetails();
        } else {
            System.out.println("Patient not found.");
        }
    }

    private void updatePatientMenu() {
        System.out.print("Enter Patient ID to Update: ");
        String id = scanner.nextLine().trim();
        if (searchPatient(id) == null) {
            System.out.println("Patient not found.");
            return;
        }
        System.out.print("Enter New First Name: ");
        String fname = scanner.nextLine().trim();
        System.out.print("Enter New Last Name: ");
        String lname = scanner.nextLine().trim();
        int age = getIntInput("Enter New Age: ");
        System.out.print("Enter New Gender: ");
        String gender = scanner.nextLine().trim();
        System.out.print("Enter New Condition: ");
        String condition = scanner.nextLine().trim();

        if (updatePatient(id, fname, lname, age, gender, condition)) {
            System.out.println("Patient updated successfully!");
        }
    }

    private void deletePatientMenu() {
        System.out.print("Enter Patient ID to Delete: ");
        String id = scanner.nextLine().trim();
        if (deletePatient(id)) {
            System.out.println("Patient deleted successfully!");
        } else {
            System.out.println("Error: Patient not found.");
        }
    }

    private void displayAllPatientsMenu() {
        if (patients.isEmpty()) {
            System.out.println("No patients currently registered.");
            return;
        }
        System.out.println("\n--- ALL REGISTERED PATIENTS ---");
        for (Patient p : patients) {
            p.displayDetails();
        }
    }

    private void allocateBedMenu() {
        System.out.print("Enter Inpatient ID: ");
        String patientId = scanner.nextLine().trim();
        System.out.print("Enter Bed Number to Allocate (e.g., B01): ");
        String bedId = scanner.nextLine().trim();

        if (allocateBed(patientId, bedId)) {
            System.out.println("Bed allocated successfully!");
        } else {
            System.out.println("Allocation failed. Ensure patient is an Inpatient and bed is available.");
        }
    }

    private void releaseBedMenu() {
        System.out.print("Enter Bed Number to Release (e.g., B01): ");
        String bedId = scanner.nextLine().trim();
        if (releaseBed(bedId)) {
            System.out.println("Bed released successfully!");
        } else {
            System.out.println("Failed to release bed. Ensure bed exists and is occupied.");
        }
    }

    private void displayAvailableBedsMenu() {
        System.out.println("\n--- AVAILABLE BEDS ---");
        List<Bed> available = getAvailableBeds();
        if (available.isEmpty()) {
            System.out.println("No beds available.");
        } else {
            for (Bed b : available) {
                System.out.print(b.getBedId() + " ");
            }
            System.out.println();
        }
    }

    private void displayOccupiedBedsMenu() {
        System.out.println("\n--- OCCUPIED BEDS ---");
        List<Bed> occupied = getOccupiedBeds();
        if (occupied.isEmpty()) {
            System.out.println("No beds currently occupied.");
        } else {
            for (Bed b : occupied) {
                System.out.println("Bed: " + b.getBedId() + " -> Patient ID: " + b.getAssignedPatientId());
            }
        }
    }

    private void sortPatientsMenu() {
        System.out.println("Sort Patients By: 1. Surname | 2. Patient ID");
        int option = getIntInput("Option: ");
        if (option == 1) {
            sortPatientsBySurname();
            System.out.println("Patients sorted by surname.");
        } else if (option == 2) {
            sortPatientsById();
            System.out.println("Patients sorted by Patient ID.");
        }
        displayAllPatientsMenu();
    }

    private int getIntInput(String prompt) {
        System.out.print(prompt);
        while (!scanner.hasNextInt()) {
            System.out.println("Invalid entry. Please enter a number.");
            scanner.next();
            System.out.print(prompt);
        }
        int val = scanner.nextInt();
        scanner.nextLine();
        return val;
    }
}