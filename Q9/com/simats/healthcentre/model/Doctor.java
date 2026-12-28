package com.simats.healthcentre.model;

/**
 * Q9: Encapsulated Doctor model with non-negative fee validation.
 */
public class Doctor {
    private final String doctorId;
    private String name;
    private String specialisation;
    private double consultationFee;

    public Doctor(String doctorId, String name, String specialisation, double consultationFee) {
        if (doctorId == null || doctorId.trim().isEmpty()) {
            throw new IllegalArgumentException("Doctor ID cannot be blank.");
        }
        this.doctorId = doctorId.trim();
        this.name = name;
        this.specialisation = specialisation;
        setConsultationFee(consultationFee);
    }

    public String getDoctorId() { return doctorId; }
    public String getName() { return name; }
    public String getSpecialisation() { return specialisation; }
    public double getConsultationFee() { return consultationFee; }

    public void setConsultationFee(double consultationFee) {
        if (consultationFee < 0) {
            throw new IllegalArgumentException("Consultation fee cannot be negative: " + consultationFee);
        }
        this.consultationFee = consultationFee;
    }
}
