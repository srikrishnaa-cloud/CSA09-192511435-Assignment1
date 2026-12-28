import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;

/**
 * Q2: Data Types, Jagged Array Representation, Validation, and Precision Risk Demo.
 * Student: Srikrishna P | Reg No: 192511435
 */
public class DataRepresentationDemo {

    // Payment status enum (type-safe representation)
    enum PaymentStatus {
        PENDING, PAID, PARTIAL, WAIVED
    }

    public static void main(String[] args) {
        // 1. Selected Java data types for a sample patient record
        String patientId = "P-1925-001";
        byte age = 65; // fits 0..120; validated before use
        LocalDateTime appointmentTime = LocalDateTime.of(2026, 12, 28, 10, 30);
        int tokenNumber = 101;
        long feeInPaise = 50000L; // Rs. 500.00 stored in paise to avoid float/double rounding error
        PaymentStatus paymentStatus = PaymentStatus.PAID;

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm");
        System.out.println("=== Sample Patient Record ===");
        System.out.println("Patient ID       : " + patientId);
        System.out.println("Age              : " + age);
        System.out.println("Appointment Time : " + appointmentTime.format(fmt));
        System.out.println("Token Number     : " + tokenNumber);
        System.out.printf("Consultation Fee : Rs. %.2f%n", feeInPaise / 100.0);
        System.out.println("Payment Status   : " + paymentStatus);

        // 2. Jagged Array: Doctors (rows) x Variable Time Slots (columns)
        String[] doctorNames = {"Dr. Ananya (General)", "Dr. Karthik (Cardiology)", "Dr. Meera (Pediatrics)"};
        String[][] doctorSlots = {
            {"09:00", "09:30", "10:00", "10:30"}, // 4 slots
            {"10:00", "11:00"},                   // 2 slots
            {"09:15", "09:45", "10:15"}           // 3 slots
        };

        // Jagged Array: Waiting list per doctor (Token numbers)
        int[][] waitingLists = {
            {101, 104, 105},
            {102},
            {103, 106}
        };

        System.out.println("\n=== Doctor Schedules & Waiting Lists (Jagged Arrays) ===");
        for (int i = 0; i < doctorNames.length; i++) {
            System.out.println(doctorNames[i]);
            System.out.println("  Available Slots : " + Arrays.toString(doctorSlots[i]));
            System.out.println("  Waiting Tokens  : " + Arrays.toString(waitingLists[i]));
        }

        // 3. Input validation & safe type conversion example
        String rawAgeInput = "65";
        int parsedAge = parseAndValidateAge(rawAgeInput);
        System.out.println("\nValidated Age from \"" + rawAgeInput + "\": " + parsedAge);

        // 4. Precision risk demonstration: double vs long (paise)
        double d1 = 0.1 + 0.2; // 0.30000000000000004 in IEEE-754 double
        System.out.println("\n=== Precision Risk Demo ===");
        System.out.println("double (0.1 + 0.2) = " + d1 + " (inexact binary float)");
        long paise1 = 10L + 20L;
        System.out.println("long paise (10 + 20) = " + paise1 + " paise (exact)");
    }

    public static int parseAndValidateAge(String rawAge) {
        if (rawAge == null || rawAge.trim().isEmpty()) {
            throw new IllegalArgumentException("Age cannot be blank.");
        }
        int age = Integer.parseInt(rawAge.trim());
        if (age < 0 || age > 120) {
            throw new IllegalArgumentException("Age out of valid range (0-120): " + age);
        }
        return age;
    }
}
