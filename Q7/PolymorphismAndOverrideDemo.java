import java.util.Objects;

/**
 * Q7: Method Overriding, Compile-Time Overloading, Runtime Polymorphism,
 * final, equals(), and hashCode().
 * Student: Srikrishna P | Reg No: 192511435
 */
public class PolymorphismAndOverrideDemo {

    static class Patient {
        protected final String patientId;
        protected String name;
        protected int age;

        public Patient(String patientId, String name, int age) {
            this.patientId = patientId;
            this.name = name;
            this.age = age;
        }

        // Overridden in subclasses
        public int calculatePriority() {
            return (age >= 60) ? 2 : 4;
        }

        // Overridden in subclasses
        public double calculateFee(double baseFee) {
            return (age >= 60) ? baseFee * 0.80 : baseFee; // 20% senior discount
        }

        // Compile-time overloading (same name, different parameter list)
        public double calculateFee(double baseFee, double extraDiscount) {
            return Math.max(0.0, calculateFee(baseFee) - extraDiscount);
        }

        // final method: cannot be overridden by subclasses (protects identity format)
        public final String getIdentityTag() {
            return patientId + ":" + name;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Patient)) return false;
            Patient other = (Patient) o;
            return Objects.equals(this.patientId, other.patientId);
        }

        @Override
        public int hashCode() {
            return Objects.hash(patientId);
        }
    }

    static class WalkInPatient extends Patient {
        public WalkInPatient(String id, String name, int age) { super(id, name, age); }

        @Override
        public int calculatePriority() {
            return (age >= 60) ? 2 : 4;
        }
    }

    static class AppointmentPatient extends Patient {
        public AppointmentPatient(String id, String name, int age) { super(id, name, age); }

        @Override
        public int calculatePriority() {
            return (age >= 60) ? 2 : 3;
        }
    }

    static class EmergencyPatient extends Patient {
        public EmergencyPatient(String id, String name, int age) { super(id, name, age); }

        @Override
        public int calculatePriority() {
            return 1; // Always highest priority
        }

        @Override
        public double calculateFee(double baseFee) {
            return baseFee + 250.0; // Emergency triage surcharge
        }
    }

    public static void main(String[] args) {
        double baseFee = 500.0;

        // Runtime polymorphism using parent-type array
        Patient[] patients = {
            new WalkInPatient("P01", "Arun", 25),
            new AppointmentPatient("P02", "Lakshmi", 65),
            new EmergencyPatient("P03", "Vikram", 40)
        };

        System.out.println("=== Runtime Polymorphism Dispatch ===");
        for (Patient p : patients) {
            System.out.printf("%s | Priority=%d | Fee=Rs. %.2f%n",
                    p.getIdentityTag(), p.calculatePriority(), p.calculateFee(baseFee));
        }

        // Compile-time overloading
        System.out.println("\nOverloaded fee with Rs. 50 coupon for Lakshmi: Rs. "
                + patients[1].calculateFee(baseFee, 50.0));

        // equals() and hashCode() check
        Patient duplicateCheck = new WalkInPatient("P01", "Arun Duplicate", 25);
        System.out.println("patients[0].equals(duplicateCheck): " + patients[0].equals(duplicateCheck));
    }
}
