package com.example.repository;

import com.example.entity.BloodRequest;
import com.example.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BloodRequestRepository extends JpaRepository<BloodRequest, Long> {
    
    List<BloodRequest> findByPatient(Patient patient);
    
    List<BloodRequest> findByStatus(String status);
    
    List<BloodRequest> findByBloodGroupAndStatus(String bloodGroup, String status);
    
    @Query("SELECT br FROM BloodRequest br WHERE br.status = 'ACTIVE' ORDER BY br.urgencyLevel DESC, br.createdAt ASC")
    List<BloodRequest> findActiveRequestsSortedByUrgency();
    
    @Query("SELECT br FROM BloodRequest br WHERE br.bloodGroup = :bloodGroup AND br.status = 'ACTIVE' ORDER BY br.urgencyLevel DESC, br.createdAt ASC")
    List<BloodRequest> findActiveRequestsByBloodGroup(@Param("bloodGroup") String bloodGroup);
    
    @Query("SELECT br FROM BloodRequest br WHERE br.patient.id = :patientId ORDER BY br.createdAt DESC")
    List<BloodRequest> findByPatientIdOrderByCreatedAtDesc(@Param("patientId") Long patientId);
}
