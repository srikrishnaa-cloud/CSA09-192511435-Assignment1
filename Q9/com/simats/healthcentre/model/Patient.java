package com.simats.healthcentre.model;

/**
 * Q9: Encapsulated Patient model with strict validation.
 */
public class Patient {
    private final String patientId;
    private String name;
    private int age;

    public Patient(String patientId, String name, int age) {
        if (patientId == null || patientId.trim().isEmpty()) {
            throw new IllegalArgumentException("Patient ID cannot be blank.");
        }
        this.patientId = patientId.trim();
        setName(name);
        setAge(age);
    }

    public String getPatientId() { return patientId; }
    public String getName() { return name; }
    public int getAge() { return age; }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be blank.");
        }
        this.name = name.trim();
    }

    public void setAge(int age) {
        if (age < 0 || age > 120) {
            throw new IllegalArgumentException("Invalid age (must be 0-120): " + age);
        }
        this.age = age;
    }
}
