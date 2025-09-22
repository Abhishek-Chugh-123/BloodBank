package com.example.repository;

import com.example.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {
    
    Optional<Patient> findByEmail(String email);
    
    @Query("SELECT p FROM Patient p WHERE p.bloodGroup = :bloodGroup AND p.isDonor = true")
    List<Patient> findDonorsByBloodGroup(@Param("bloodGroup") String bloodGroup);
    
    @Query("SELECT p FROM Patient p WHERE p.isDonor = true")
    List<Patient> findAllDonors();
    
    boolean existsByEmail(String email);
}
