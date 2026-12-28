import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

/**
 * Q10: Integrated Community Health-Centre System + Extension for Tele-Consultation & Subsidised Fees.
 * Student: Srikrishna P | Reg No: 192511435
 */
public class HealthCentrePrototype {

    // --- Strategy / Policy Interface (Open-Closed Principle) ---
    interface FeePolicy {
        double apply(double baseFee, Patient patient);
        String getPolicyName();
    }

    static class StandardFeePolicy implements FeePolicy {
        @Override
        public double apply(double baseFee, Patient patient) {
            return (patient.getAge() >= 60) ? baseFee * 0.80 : baseFee; // 20% senior discount
        }
        @Override
        public String getPolicyName() { return "STANDARD"; }
    }

    // NEW REQUIREMENT 1: Subsidised Fee Policy (added without modifying existing Patient/Doctor)
    static class SubsidisedFeePolicy implements FeePolicy {
        private final double subsidyRate; // e.g., 0.50 for 50% subsidy

        public SubsidisedFeePolicy(double subsidyRate) {
            if (subsidyRate < 0 || subsidyRate > 1.0) {
                throw new IllegalArgumentException("Subsidy rate must be 0.0 - 1.0");
            }
            this.subsidyRate = subsidyRate;
        }

        @Override
        public double apply(double baseFee, Patient patient) {
            return baseFee * (1.0 - subsidyRate);
        }
        @Override
        public String getPolicyName() { return "SUBSIDISED(" + (int)(subsidyRate * 100) + "%)"; }
    }

    // --- Domain Model ---
    static abstract class Patient {
        private final String patientId;
        private final String name;
        private final int age;
        private final int tokenNumber;

        protected Patient(String patientId, String name, int age, int tokenNumber) {
            if (patientId == null || patientId.trim().isEmpty()) throw new IllegalArgumentException("Blank ID");
            if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Blank Name");
            if (age < 0 || age > 120) throw new IllegalArgumentException("Invalid age: " + age);
            this.patientId = patientId.trim();
            this.name = name.trim();
            this.age = age;
            this.tokenNumber = tokenNumber;
        }

        public String getPatientId() { return patientId; }
        public String getName() { return name; }
        public int getAge() { return age; }
        public int getTokenNumber() { return tokenNumber; }

        public abstract int getPriority();
        public abstract String getVisitMode();
    }

    static class WalkInPatient extends Patient {
        public WalkInPatient(String id, String name, int age, int token) { super(id, name, age, token); }
        @Override public int getPriority() { return (getAge() >= 60) ? 2 : 4; }
        @Override public String getVisitMode() { return "WALK_IN"; }
    }

    static class AppointmentPatient extends Patient {
        public AppointmentPatient(String id, String name, int age, int token) { super(id, name, age, token); }
        @Override public int getPriority() { return (getAge() >= 60) ? 2 : 3; }
        @Override public String getVisitMode() { return "APPOINTMENT"; }
    }

    static class EmergencyPatient extends Patient {
        public EmergencyPatient(String id, String name, int age, int token) { super(id, name, age, token); }
        @Override public int getPriority() { return 1; }
        @Override public String getVisitMode() { return "EMERGENCY"; }
    }

    // NEW REQUIREMENT 2: Tele-Consultation Appointment Patient (extends Patient cleanly)
    static class TeleConsultationPatient extends AppointmentPatient {
        private final String meetingLink;

        public TeleConsultationPatient(String id, String name, int age, int token, String meetingLink) {
            super(id, name, age, token);
            if (meetingLink == null || meetingLink.trim().isEmpty()) {
                throw new IllegalArgumentException("Meeting link required for tele-consultation.");
            }
            this.meetingLink = meetingLink.trim();
        }

        public String getMeetingLink() { return meetingLink; }
        @Override public String getVisitMode() { return "TELE_CONSULT"; }
    }

    static class Doctor {
        private final String doctorId;
        private final String name;
        private final double baseFee;
        private final List<LocalDateTime> bookedSlots = new ArrayList<>();

        public Doctor(String doctorId, String name, double baseFee) {
            if (baseFee < 0) throw new IllegalArgumentException("Negative fee");
            this.doctorId = doctorId;
            this.name = name;
            this.baseFee = baseFee;
        }

        public boolean bookSlot(LocalDateTime slot) {
            if (bookedSlots.contains(slot)) return false;
            bookedSlots.add(slot);
            return true;
        }

        public String getDoctorId() { return doctorId; }
        public String getName() { return name; }
        public double getBaseFee() { return baseFee; }
    }

    static class Bill {
        private final Patient patient;
        private final Doctor doctor;
        private final double finalAmount;
        private final String policyUsed;

        public Bill(Patient patient, Doctor doctor, FeePolicy policy) {
            this.patient = patient;
            this.doctor = doctor;
            this.finalAmount = policy.apply(doctor.getBaseFee(), patient);
            this.policyUsed = policy.getPolicyName();
        }

        public double getFinalAmount() { return finalAmount; }
        public String summaryLine() {
            return String.format("Token #%d | %-12s | %-12s | Dr. %-10s | Policy: %-16s | Rs. %.2f",
                    patient.getTokenNumber(), patient.getName(), patient.getVisitMode(),
                    doctor.getName(), policyUsed, finalAmount);
        }
    }

    // --- Integrated Service ---
    private int nextToken = 1;
    private final PriorityQueue<Patient> queue = new PriorityQueue<>(
            Comparator.comparingInt(Patient::getPriority).thenComparingInt(Patient::getTokenNumber)
    );
    private final List<Bill> dailyBills = new ArrayList<>();

    public Patient registerWalkIn(String id, String name, int age) {
        Patient p = new WalkInPatient(id, name, age, nextToken++);
        queue.offer(p);
        return p;
    }

    public Patient registerAppointment(String id, String name, int age, Doctor doc, LocalDateTime slot) {
        if (!doc.bookSlot(slot)) {
            throw new IllegalStateException("Slot conflict for " + doc.getName() + " at " + slot);
        }
        Patient p = new AppointmentPatient(id, name, age, nextToken++);
        queue.offer(p);
        return p;
    }

    public Patient registerEmergency(String id, String name, int age) {
        Patient p = new EmergencyPatient(id, name, age, nextToken++);
        queue.offer(p);
        return p;
    }

    public Patient registerTeleConsult(String id, String name, int age, Doctor doc, LocalDateTime slot, String link) {
        if (!doc.bookSlot(slot)) {
            throw new IllegalStateException("Tele-consult slot conflict at " + slot);
        }
        Patient p = new TeleConsultationPatient(id, name, age, nextToken++, link);
        queue.offer(p);
        return p;
    }

    public void serveAllAndBill(Doctor defaultDoctor, FeePolicy standard, FeePolicy subsidised) {
        System.out.println("\n=== Serving Queue & Generating Bills ===");
        double totalRevenue = 0.0;
        while (!queue.isEmpty()) {
            Patient p = queue.poll();
            FeePolicy chosen = (p instanceof TeleConsultationPatient) ? subsidised : standard;
            Bill bill = new Bill(p, defaultDoctor, chosen);
            dailyBills.add(bill);
            totalRevenue += bill.getFinalAmount();
            System.out.println(bill.summaryLine());
        }
        System.out.printf("Daily Summary: Total Served = %d | Total Revenue = Rs. %.2f%n",
                dailyBills.size(), totalRevenue);
    }

    public static void main(String[] args) {
        HealthCentrePrototype system = new HealthCentrePrototype();
        Doctor drAnanya = new Doctor("D01", "Ananya", 500.0);

        LocalDateTime slot10 = LocalDateTime.of(2026, 12, 28, 10, 0);
        LocalDateTime slot1030 = LocalDateTime.of(2026, 12, 28, 10, 30);

        // Normal & boundary registrations
        system.registerWalkIn("P01", "Arun", 28);
        system.registerAppointment("P02", "Lakshmi", 65, drAnanya, slot10);
        system.registerEmergency("P03", "Vikram", 40);
        system.registerTeleConsult("P04", "Divya", 32, drAnanya, slot1030, "https://meet.simats.edu/hc-1030");

        // Invalid / conflict test cases
        try {
            system.registerAppointment("P05", "ConflictUser", 30, drAnanya, slot10);
        } catch (IllegalStateException e) {
            System.out.println("[Test Conflict] Passed: " + e.getMessage());
        }
        try {
            system.registerWalkIn("P06", "InvalidAge", 150);
        } catch (IllegalArgumentException e) {
            System.out.println("[Test Invalid Age] Passed: " + e.getMessage());
        }

        system.serveAllAndBill(drAnanya, new StandardFeePolicy(), new SubsidisedFeePolicy(0.50));
    }
}
