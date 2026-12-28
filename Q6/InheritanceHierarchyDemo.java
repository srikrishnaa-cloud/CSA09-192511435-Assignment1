/**
 * Q6: Inheritance Hierarchy for WalkInPatient, AppointmentPatient, and EmergencyPatient.
 * Demonstrates constructor execution order and super().
 * Student: Srikrishna P | Reg No: 192511435
 */
public class InheritanceHierarchyDemo {

    static class Patient {
        protected String patientId;
        protected String name;
        protected int age;

        public Patient(String patientId, String name, int age) {
            System.out.println("  [Constructor] Patient(" + name + ")");
            this.patientId = patientId;
            this.name = name;
            this.age = age;
        }

        public String getCategory() { return "GENERAL"; }
    }

    static class WalkInPatient extends Patient {
        private int arrivalOrder;

        public WalkInPatient(String id, String name, int age, int arrivalOrder) {
            super(id, name, age);
            System.out.println("  [Constructor] WalkInPatient(" + name + ")");
            this.arrivalOrder = arrivalOrder;
        }

        @Override
        public String getCategory() { return "WALK_IN (#" + arrivalOrder + ")"; }
    }

    static class AppointmentPatient extends Patient {
        private String slotTime;

        public AppointmentPatient(String id, String name, int age, String slotTime) {
            super(id, name, age);
            System.out.println("  [Constructor] AppointmentPatient(" + name + ")");
            this.slotTime = slotTime;
        }

        @Override
        public String getCategory() { return "APPOINTMENT (" + slotTime + ")"; }
    }

    static class EmergencyPatient extends Patient {
        private int severityLevel; // 1 (Critical) to 3 (Urgent)

        public EmergencyPatient(String id, String name, int age, int severityLevel) {
            super(id, name, age);
            System.out.println("  [Constructor] EmergencyPatient(" + name + ")");
            this.severityLevel = severityLevel;
        }

        @Override
        public String getCategory() { return "EMERGENCY (Severity " + severityLevel + ")"; }
    }

    public static void main(String[] args) {
        System.out.println("Creating WalkInPatient:");
        Patient p1 = new WalkInPatient("P101", "Arun", 28, 1);

        System.out.println("Creating AppointmentPatient:");
        Patient p2 = new AppointmentPatient("P102", "Lakshmi", 65, "10:00");

        System.out.println("Creating EmergencyPatient:");
        Patient p3 = new EmergencyPatient("P103", "Vikram", 45, 1);

        System.out.println("\nCategories:");
        System.out.println(p1.name + " -> " + p1.getCategory());
        System.out.println(p2.name + " -> " + p2.getCategory());
        System.out.println(p3.name + " -> " + p3.getCategory());
    }
}
