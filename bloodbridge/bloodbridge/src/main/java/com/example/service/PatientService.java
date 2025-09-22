package com.example.service;

import com.example.entity.Patient;
import com.example.repository.PatientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PatientService {
    
    @Autowired
    private PatientRepository patientRepository;
    
    public Patient savePatient(Patient patient) {
        return patientRepository.save(patient);
    }
    
    public List<Patient> getAllPatients() {
        return patientRepository.findAll();
    }
    
    public Optional<Patient> getPatientById(Long id) {
        return patientRepository.findById(id);
    }
    
    public Optional<Patient> getPatientByEmail(String email) {
        return patientRepository.findByEmail(email);
    }
    
    public List<Patient> getDonorsByBloodGroup(String bloodGroup) {
        return patientRepository.findDonorsByBloodGroup(bloodGroup);
    }
    
    public List<Patient> getAllDonors() {
        return patientRepository.findAllDonors();
    }
    
    public boolean existsByEmail(String email) {
        return patientRepository.existsByEmail(email);
    }
    
    public void deletePatient(Long id) {
        patientRepository.deleteById(id);
    }
    
    public Patient updatePatient(Patient patient) {
        return patientRepository.save(patient);
    }
    
    public Optional<Patient> authenticatePatient(String email, String password) {
        Optional<Patient> patient = patientRepository.findByEmail(email);
        if (patient.isPresent() && patient.get().getPassword().equals(password)) {
            return patient;
        }
        return Optional.empty();
    }
}
