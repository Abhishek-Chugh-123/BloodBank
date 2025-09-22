package com.example.service;

import com.example.entity.BloodRequest;
import com.example.entity.Patient;
import com.example.repository.BloodRequestRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Transactional
@Service
public class RequestService {
    
    @Autowired
    private BloodRequestRepository bloodRequestRepository;
    
    public BloodRequest saveBloodRequest(BloodRequest bloodRequest) {
        System.out.println("=== RequestService.saveBloodRequest Debug ===");
        System.out.println("Before saving - Blood Group: " + bloodRequest.getBloodGroup());
        System.out.println("Before saving - Hospital: " + bloodRequest.getHospital());
        System.out.println("Before saving - Units: " + bloodRequest.getUnits());
        System.out.println("Before saving - Patient: " + (bloodRequest.getPatient() != null ? bloodRequest.getPatient().getName() : "NULL"));
        
        BloodRequest savedRequest = bloodRequestRepository.save(bloodRequest);
        
        System.out.println("After saving - ID: " + savedRequest.getId());
        System.out.println("After saving - Blood Group: " + savedRequest.getBloodGroup());
        System.out.println("After saving - Hospital: " + savedRequest.getHospital());
        
        return savedRequest;
    }
    
    public List<BloodRequest> getAllBloodRequests() {
        return bloodRequestRepository.findAll();
    }
    
    public Optional<BloodRequest> getBloodRequestById(Long id) {
        return bloodRequestRepository.findById(id);
    }
    
    public List<BloodRequest> getBloodRequestsByPatient(Patient patient) {
        return bloodRequestRepository.findByPatient(patient);
    }
    
    public List<BloodRequest> getBloodRequestsByPatientId(Long patientId) {
        return bloodRequestRepository.findByPatientIdOrderByCreatedAtDesc(patientId);
    }
    
    public List<BloodRequest> getActiveBloodRequests() {
        return bloodRequestRepository.findActiveRequestsSortedByUrgency();
    }
    
    public List<BloodRequest> getActiveBloodRequestsByBloodGroup(String bloodGroup) {
        return bloodRequestRepository.findActiveRequestsByBloodGroup(bloodGroup);
    }
    
    public List<BloodRequest> getBloodRequestsByStatus(String status) {
        return bloodRequestRepository.findByStatus(status);
    }
    
    public BloodRequest updateBloodRequest(BloodRequest bloodRequest) {
        return bloodRequestRepository.save(bloodRequest);
    }
    
    public void deleteBloodRequest(Long id) {
        bloodRequestRepository.deleteById(id);
    }
    
    public BloodRequest fulfillRequest(Long id) {
        Optional<BloodRequest> requestOpt = bloodRequestRepository.findById(id);
        if (requestOpt.isPresent()) {
            BloodRequest request = requestOpt.get();
            request.setStatus("FULFILLED");
            return bloodRequestRepository.save(request);
        }
        return null;
    }
    
    public BloodRequest cancelRequest(Long id) {
        Optional<BloodRequest> requestOpt = bloodRequestRepository.findById(id);
        if (requestOpt.isPresent()) {
            BloodRequest request = requestOpt.get();
            request.setStatus("CANCELLED");
            return bloodRequestRepository.save(request);
        }
        return null;
    }
}
