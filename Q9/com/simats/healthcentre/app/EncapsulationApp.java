package com.simats.healthcentre.app;

import com.simats.healthcentre.model.Doctor;
import com.simats.healthcentre.model.Patient;
import com.simats.healthcentre.service.AppointmentService;
import java.time.LocalDateTime;

/**
 * Q9: Application entry point testing encapsulation and validation.
 * Student: Srikrishna P | Reg No: 192511435
 */
public class EncapsulationApp {
    public static void main(String[] args) {
        Patient p = new Patient("P001", "Srikrishna P", 20);
        Doctor d = new Doctor("D001", "Dr. Ananya", "General", 500.0);
        AppointmentService svc = new AppointmentService();

        LocalDateTime slot = LocalDateTime.of(2026, 12, 28, 10, 0);
        System.out.println(svc.bookSlot(p, d, slot));

        // Test invalid inputs
        try {
            p.setAge(-5);
        } catch (IllegalArgumentException e) {
            System.out.println("Caught expected error: " + e.getMessage());
        }
        try {
            d.setConsultationFee(-100);
        } catch (IllegalArgumentException e) {
            System.out.println("Caught expected error: " + e.getMessage());
        }
        try {
            svc.bookSlot(p, d, slot);
        } catch (IllegalStateException e) {
            System.out.println("Caught expected conflict: " + e.getMessage());
        }
    }
}
