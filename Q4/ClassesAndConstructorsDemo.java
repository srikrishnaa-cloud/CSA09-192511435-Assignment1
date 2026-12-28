import java.time.LocalDateTime;

/**
 * Q4: Classes, Objects, Constructors, Overloading, this, and super.
 * Student: Srikrishna P | Reg No: 192511435
 */
public class ClassesAndConstructorsDemo {

    static class Person {
        protected String id;
        protected String name;
        protected int age;

        public Person(String id, String name, int age) {
            if (id == null || id.trim().isEmpty()) {
                throw new IllegalArgumentException("ID cannot be blank.");
            }
            if (name == null || name.trim().isEmpty()) {
                throw new IllegalArgumentException("Name cannot be blank.");
            }
            if (age < 0 || age > 120) {
                throw new IllegalArgumentException("Invalid age: " + age);
            }
            this.id = id.trim();
            this.name = name.trim();
            this.age = age;
        }
    }

    static class Patient extends Person {
        private String category;
        private int tokenNumber;

        // Primary constructor using super()
        public Patient(String id, String name, int age, String category, int tokenNumber) {
            super(id, name, age);
            if (tokenNumber <= 0) {
                throw new IllegalArgumentException("Token number must be positive.");
            }
            this.category = category;
            this.tokenNumber = tokenNumber;
        }

        // Overloaded constructor chaining via this() for default WALK_IN category
        public Patient(String id, String name, int age, int tokenNumber) {
            this(id, name, age, "WALK_IN", tokenNumber);
        }

        @Override
        public String toString() {
            return String.format("Patient[%s, %s, age=%d, cat=%s, token=%d]",
                    id, name, age, category, tokenNumber);
        }
    }

    static class Doctor extends Person {
        private String specialisation;
        private double consultationFee;

        public Doctor(String id, String name, int age, String specialisation, double consultationFee) {
            super(id, name, age);
            if (consultationFee < 0) {
                throw new IllegalArgumentException("Fee cannot be negative.");
            }
            this.specialisation = specialisation;
            this.consultationFee = consultationFee;
        }

        public double getConsultationFee() { return consultationFee; }
        public String getSpecialisation() { return specialisation; }
    }

    static class Appointment {
        private String appointmentId;
        private Patient patient;
        private Doctor doctor;
        private LocalDateTime slotTime;

        public Appointment(String appointmentId, Patient patient, Doctor doctor, LocalDateTime slotTime) {
            if (patient == null || doctor == null || slotTime == null) {
                throw new IllegalArgumentException("Appointment requires valid patient, doctor, and slotTime.");
            }
            this.appointmentId = appointmentId;
            this.patient = patient;
            this.doctor = doctor;
            this.slotTime = slotTime;
        }

        public Patient getPatient() { return patient; }
        public Doctor getDoctor() { return doctor; }
        public LocalDateTime getSlotTime() { return slotTime; }
        public String getAppointmentId() { return appointmentId; }
    }

    static class Bill {
        private String billId;
        private Appointment appointment;
        private double discount;
        private boolean paid;

        public Bill(String billId, Appointment appointment, double discount) {
            if (appointment == null || discount < 0) {
                throw new IllegalArgumentException("Invalid bill arguments.");
            }
            this.billId = billId;
            this.appointment = appointment;
            this.discount = discount;
            this.paid = false;
        }

        public double calculateTotal() {
            return Math.max(0.0, appointment.getDoctor().getConsultationFee() - discount);
        }

        public void markPaid() { this.paid = true; }
        public boolean isPaid() { return paid; }
        public String getBillId() { return billId; }
    }

    public static void main(String[] args) {
        Patient p1 = new Patient("P001", "Srikrishna P", 20, 1); // uses overloaded constructor
        Patient p2 = new Patient("P002", "Meenakshi", 68, "APPOINTMENT", 2);
        Doctor d1 = new Doctor("D001", "Dr. Ananya", 42, "General Medicine", 500.0);

        Appointment appt = new Appointment("A100", p2, d1, LocalDateTime.of(2026, 12, 28, 10, 30));
        Bill bill = new Bill("B100", appt, 100.0);
        bill.markPaid();

        System.out.println(p1);
        System.out.println(p2);
        System.out.println("Bill " + bill.getBillId() + " Total: Rs. " + bill.calculateTotal() + " | Paid: " + bill.isPaid());
    }
}
