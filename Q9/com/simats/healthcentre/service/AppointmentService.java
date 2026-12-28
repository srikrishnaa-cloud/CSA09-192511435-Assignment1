package com.simats.healthcentre.service;

import com.simats.healthcentre.model.Doctor;
import com.simats.healthcentre.model.Patient;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Q9: Service layer enforcing appointment conflict checks.
 */
public class AppointmentService {
    private final List<String> bookedKeys = new ArrayList<>();

    public String bookSlot(Patient patient, Doctor doctor, LocalDateTime slot) {
        if (patient == null || doctor == null || slot == null) {
            throw new IllegalArgumentException("Patient, Doctor, and Slot are required.");
        }
        String key = doctor.getDoctorId() + "@" + slot.toString();
        if (bookedKeys.contains(key)) {
            throw new IllegalStateException("Conflicting appointment for " + doctor.getName() + " at " + slot);
        }
        bookedKeys.add(key);
        return "CONFIRMED:" + key + "->" + patient.getPatientId();
    }
}
