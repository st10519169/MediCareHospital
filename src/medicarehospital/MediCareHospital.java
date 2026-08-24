package medicarehospital;

import java.util.ArrayList;
import java.util.Scanner;

public class MediCareHospital {
    private static ArrayList<Patient> patients = new ArrayList<Patient>();
    private static final int ROWS = 4;
    private static final int COLS = 5;
    private static String[][] beds = new String[ROWS][COLS];
    private static final int TOTAL_BEDS = 20;
    private static final int WARD_NUMBER = 101; 

    public static void main(String[] args) {
        initializeBeds();
        Scanner scanner = new Scanner(System.in);
        int choice = -1;

        while (choice != 0) {
            try {
                System.out.println("\n=== MEDICARE HOSPITAL PATIENT ADMISSION SYSTEM ===");
                System.out.println("1. Register New Patient");
                System.out.println("2. Search Patient by ID");
                System.out.println("3. Update Patient Details");
                System.out.println("4. Delete Patient Record");
                System.out.println("5. Allocate Bed to Inpatient");
                System.out.println("6. Release Bed (Discharge)");
                System.out.println("7. Display Ward Layout");
                System.out.println("8. View Management Reports");
                System.out.println("9. Sort and List Patients");
                System.out.println("0. Exit System");
                System.out.print("Select Menu Option: ");
                
                choice = Integer.parseInt(scanner.nextLine());

                switch (choice) {
                    case 1: registerPatient(scanner); break;
                    case 2: searchPatient(scanner); break;
                    case 3: updatePatient(scanner); break;
                    case 4: deletePatient(scanner); break;
                    case 5: allocateBed(scanner); break;
                    case 6: releaseBed(scanner); break;
                    case 7: displayWardLayout(); break;
                    case 8: displayReports(); break;
                    case 9: sortAndDisplayPatients(scanner); break;
                    case 0: System.out.println("System shutting down securely..."); break;
                    default: System.out.println("[-] Invalid selection option. Try again.");
                }
            } catch (NumberFormatException e) {
                System.out.println("[-] Error: Input must be a valid integer code number.");
            } catch (Exception e) {
                System.out.println("[-] Unhandled system exception: " + e.getMessage());
            }
        }
    }

    private static void initializeBeds() {
        int count = 1;
        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLS; j++) {
                beds[i][j] = String.format("B%02d", count++);
            }
        }
    }

    private static void registerPatient(Scanner scanner) {
        System.out.print("Enter Unique Patient ID: ");
        String id = scanner.nextLine().trim();
        if (findPatientById(id) != null) {
            System.out.println("[-] Error: A record with ID " + id + " already exists.");
            return;
        }

        System.out.print("Enter First Name: ");
        String fName = scanner.nextLine().trim();
        System.out.print("Enter Last Name: ");
        String lName = scanner.nextLine().trim();
        
        int age;
        try {
            System.out.print("Enter Age: ");
            age = Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("[-] Invalid age format. Registration aborted.");
            return;
        }

        System.out.print("Enter Gender: ");
        String gender = scanner.nextLine().trim();
        System.out.print("Enter Medical Condition: ");
        String condition = scanner.nextLine().trim();
        
        System.out.println("Select Category: 1. Inpatient | 2. Outpatient | 3. Emergency");
        System.out.print("Selection: ");
        int catChoice = Integer.parseInt(scanner.nextLine());
        
        PatientCategory category;
        switch (catChoice) {
            case 1: category = PatientCategory.INPATIENT; break;
            case 2: category = PatientCategory.OUTPATIENT; break;
            default: category = PatientCategory.EMERGENCY; break;
        }

        patients.add(new Patient(id, fName, lName, age, gender, condition, category));
        System.out.println("[+] Patient entry created successfully.");
    }

    private static void searchPatient(Scanner scanner) {
        System.out.print("Enter search Patient ID: ");
        String id = scanner.nextLine().trim();
        Patient p = (Patient) findPatientById(id);
        if (p != null) {
            System.out.println("[+] Record Found:");
            p.displayDetails();
        } else {
            System.out.println("[-] No matching active records found.");
        }
    }

    private static void updatePatient(Scanner scanner) {
        System.out.print("Enter target Patient ID to update: ");
        String id = scanner.nextLine().trim();
        Patient p = (Patient) findPatientById(id);
        if (p == null) {
            System.out.println("[-] Record not found.");
            return;
        }

        System.out.print("Enter New First Name (" + p.getFirstName() + "): ");
        String fn = scanner.nextLine().trim();
        if (!fn.isEmpty()) p.setFirstName(fn);

        System.out.print("Enter New Last Name (" + p.getLastName() + "): ");
        String ln = scanner.nextLine().trim();
        if (!ln.isEmpty()) p.setLastName(ln);

        System.out.print("Enter New Medical Condition (" + p.getMedicalCondition() + "): ");
        String cond = scanner.nextLine().trim();
        if (!cond.isEmpty()) p.setMedicalCondition(cond);

        System.out.println("[+] Information updated successfully.");
    }

    private static void deletePatient(Scanner scanner) {
        System.out.print("Enter Patient ID to remove: ");
        String id = scanner.nextLine().trim();
        Patient p = (Patient) findPatientById(id);
        if (p == null) {
            System.out.println("[-] Target entry not registered.");
            return;
        }
        if (p instanceof Inpatient) {
            Inpatient inpatient = (Inpatient) p;
            clearBedReference(inpatient.getBedNumber());
        }
        patients.remove(p);
        System.out.println("[+] Patient entry wiped successfully.");
    }

    private static void allocateBed(Scanner scanner) {
        System.out.print("Enter Patient ID for allocation: ");
        String id = scanner.nextLine().trim();
        Patient p = (Patient) findPatientById(id);

        if (p == null) {
            System.out.println("[-] Patient records matching ID don't exist.");
            return;
        }
        if (p.getCategory() != PatientCategory.INPATIENT) {
            System.out.println("[-] Error: Only Inpatient categories can claim bed assignments.");
            return;
        }
        if (p instanceof Inpatient) {
            System.out.println("[-] Allocation error: Inpatient is already assigned a bed.");
            return;
        }
        if (getOccupiedBedCount() >= TOTAL_BEDS) {
            System.out.println("[-] Allocation Blocked: The current ward layout is completely full.");
            return;
        }

        displayWardLayout();
        System.out.print("Enter available Bed ID to register (e.g., B01): ");
        String targetedBed = scanner.nextLine().trim().toUpperCase();

        boolean allocated = false;
        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLS; j++) {
                if (beds[i][j].equalsIgnoreCase(targetedBed)) {
                    Inpatient inpatient = new Inpatient(p.getPatientId(), p.getFirstName(), p.getLastName(),
                                                        p.getAge(), p.getGender(), p.getMedicalCondition(), 
                                                        p.getCategory(), WARD_NUMBER, targetedBed);
                    int index = patients.indexOf(p);
                    patients.set(index, inpatient);
                    beds[i][j] = "[OCCU]"; 
                    allocated = true;
                    System.out.println("[+] Bed " + targetedBed + " assigned successfully.");
                    break;
                } else if (beds[i][j].equals("[OCCU]") && targetedBed.equals(String.format("B%02d", (i * COLS) + j + 1))) {
                    System.out.println("[-] Error: Selected target bed is already occupied.");
                    return;
                }
            }
            if (allocated) break;
        }
        if (!allocated) System.out.println("[-] Error: Input bed location identifier string is invalid.");
    }

    private static void releaseBed(Scanner scanner) {
        System.out.print("Enter Patient ID to discharge: ");
        String id = scanner.nextLine().trim();
        Patient p = (Patient) findPatientById(id);

        if (p instanceof Inpatient) {
            Inpatient inpatient = (Inpatient) p;
            String bedToClear = inpatient.getBedNumber();
            clearBedReference(bedToClear);
            Patient revertedPatient = new Patient(p.getPatientId(), p.getFirstName(), p.getLastName(),
                                                  p.getAge(), p.getGender(), p.getMedicalCondition(), p.getCategory());
            int index = patients.indexOf(p);
            patients.set(index, revertedPatient);
            System.out.println("[+] Bed location " + bedToClear + " successfully cleared.");
        } else {
            System.out.println("[-] This specific record does not own an active bed assignment.");
        }
    }

    private static void displayWardLayout() {
        System.out.println("\n--- CURRENT WARD BED GRID ---");
        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLS; j++) {
                System.out.print(beds[i][j] + "\t");
            }
            System.out.println();
        }
    }

    private static void displayReports() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    private static void sortAndDisplayPatients(Scanner scanner) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    private static Object findPatientById(String id) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    private static void clearBedReference(String bedNumber) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    private static int getOccupiedBedCount() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}