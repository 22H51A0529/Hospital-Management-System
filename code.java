package internal;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

public class code {
    private static final Scanner scanner = new Scanner(System.in);

    private static final PatientManager patientManager = new PatientManager();
    private static final DoctorManager doctorManager = new DoctorManager();
    private static final AppointmentManager appointmentManager = new AppointmentManager();

    public static void main(String[] args) {

        while (true) {
            System.out.println("\n===  HOSPITAL MANAGEMENT  ===");
            System.out.println("1. Add Patient");
            System.out.println("2. View Patients");
            System.out.println("3. Add Doctor");
            System.out.println("4. View Doctors");
            System.out.println("5. Book Appointment");
            System.out.println("6. View Appointments");
            System.out.println("7. Exit");
            System.out.print("Enter your choice: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    addPatientInteractive();
                    break;
                case "2":
                    patientManager.viewPatients();
                    break;
                case "3":
                    addDoctorInteractive();
                    break;
                case "4":
                    doctorManager.viewDoctors();
                    break;
                case "5":
                    bookAppointmentInteractive();
                    break;
                case "6":
                    appointmentManager.viewAppointments(patientManager, doctorManager);
                    break;
                case "7":
                    System.out.println("Exiting....");
                    return;
                default:
                    System.out.println("Invalid choice. Try again.");
            }
        }
    }

    private static void addPatientInteractive() {
        System.out.print("Enter patient name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Enter age: ");
        int age = safeIntInput(-1);
        System.out.print("Enter phone (optional): ");
        String phone = scanner.nextLine().trim();

        patientManager.addPatient(name, age, phone);
        System.out.println("Patient added successfully.");
    }

    private static void addDoctorInteractive() {
        System.out.print("Enter doctor name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Enter specialization: ");
        String specialization = scanner.nextLine().trim();

        doctorManager.addDoctor(name, specialization);
        System.out.println("Doctor added successfully.");
    }

    private static void bookAppointmentInteractive() {
        System.out.print("Enter patient ID: ");
        int patientId = safeIntInput(-1);
        if (!patientManager.exists(patientId)) {
            System.out.println("Invalid patient ID!");
            return;
        }

        System.out.print("Enter doctor ID: ");
        int doctorId = safeIntInput(-1);
        if (!doctorManager.exists(doctorId)) {
            System.out.println("Invalid doctor ID!");
            return;
        }

        System.out.print("Enter appointment date (YYYY-MM-DD): ");
        String dateStr = scanner.nextLine().trim();

        LocalDate date;
        try {
            date = LocalDate.parse(dateStr, DateTimeFormatter.ISO_LOCAL_DATE);
        } catch (DateTimeParseException e) {
            System.out.println("Invalid date format.");
            return;
        }

        if (!appointmentManager.checkDoctorAvailability(doctorId, date)) {
            System.out.println("Doctor is busy on that date.");
            return;
        }

        appointmentManager.bookAppointment(patientId, doctorId, date);
        System.out.println("Appointment booked successfully.");
    }

    private static int safeIntInput(int defaultVal) {
        try { return Integer.parseInt(scanner.nextLine().trim()); }
        catch (Exception e) { return defaultVal; }
    }


    static class PatientManager {
        private final Map<Integer, Patient> patients = new LinkedHashMap<>();
        private int nextId = 1;

        public void addPatient(String name, int age, String phone) {
            Patient p = new Patient(nextId++, name, age, phone);
            patients.put(p.id, p);
        }

        public void viewPatients() {
            if (patients.isEmpty()) {
                System.out.println("No patients available.");
                return;
            }
            System.out.println("Patients:");
            for (Patient p : patients.values()) System.out.println(p);
        }

        public boolean exists(int id) { return patients.containsKey(id); }
        public Patient get(int id) { return patients.get(id); }
    }

    static class DoctorManager {
        private final Map<Integer, Doctor> doctors = new LinkedHashMap<>();
        private int nextId = 1;

        public void addDoctor(String name, String specialization) {
            Doctor d = new Doctor(nextId++, name, specialization);
            doctors.put(d.id, d);
        }

        public void viewDoctors() {
            if (doctors.isEmpty()) {
                System.out.println("No doctors available.");
                return;
            }
            System.out.println("Doctors:");
            for (Doctor d : doctors.values()) System.out.println(d);
        }

        public boolean exists(int id) { return doctors.containsKey(id); }
        public Doctor get(int id) { return doctors.get(id); }
    }

    static class AppointmentManager {
        private final List<Appointment> appointments = new ArrayList<>();
        private int nextId = 1;

        public void bookAppointment(int patientId, int doctorId, LocalDate date) {
            appointments.add(new Appointment(nextId++, patientId, doctorId, date));
        }

        public boolean checkDoctorAvailability(int doctorId, LocalDate date) {
            for (Appointment a : appointments) {
                if (a.doctorId == doctorId && a.date.equals(date)) return false;
            }
            return true;
        }

        public void viewAppointments(PatientManager pm, DoctorManager dm) {
            if (appointments.isEmpty()) {
                System.out.println("No appointments available.");
                return;
            }
            System.out.println("Appointments:");
            for (Appointment a : appointments) {
                String pName = pm.get(a.patientId).name;
                String dName = dm.get(a.doctorId).name;
                System.out.printf("%d | Patient: %s | Doctor: %s | Date: %s%n",
                        a.id, pName, dName, a.date);
            }
        }
    }

    static class Patient {
        final int id;
        final String name;
        final int age;
        final String phone;

        Patient(int id, String name, int age, String phone) {
            this.id = id; this.name = name; this.age = age; this.phone = phone;
        }

        public String toString() {
            return id + " | " + name + " | Age: " + age + " | " + (phone.isEmpty() ? "-" : phone);
        }
    }

    static class Doctor {
        final int id;
        final String name;
        final String specialization;

        Doctor(int id, String name, String specialization) {
            this.id = id; this.name = name; this.specialization = specialization;
        }

        public String toString() {
            return id + " | " + name + " (" + specialization + ")";
        }
    }

    static class Appointment {
        final int id;
        final int patientId;
        final int doctorId;
        final LocalDate date;

        Appointment(int id, int patientId, int doctorId, LocalDate date) {
            this.id = id; this.patientId = patientId; this.doctorId = doctorId; this.date = date;
        }
    }
}
