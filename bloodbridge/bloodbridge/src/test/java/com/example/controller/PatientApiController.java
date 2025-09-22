package com.example.controller;

import com.example.entity.Patient;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class PatientApiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    //  Helper to create a unique patient
    private Patient createPatient() {
        Patient patient = new Patient();
        patient.setName("Test User");
        patient.setEmail("test" + System.currentTimeMillis() + "@example.com");
        patient.setPassword("mypassword");
        patient.setBloodGroup("A+");
        patient.setPhoneNumber("9998887777");
        patient.setAddress("Delhi");
        patient.setAge(30);
        patient.setIsDonor(true);
        return patient;
    }

    // 1. Register Patient
    @Test
    void testRegisterPatient() throws Exception {
        Patient patient = createPatient();

        mockMvc.perform(post("/api/patients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(patient)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Test User"))
                .andExpect(jsonPath("$.bloodGroup").value("A+"));
    }

    // 2. Register Invalid Patient  (missing name)
    @Test
    void testRegisterInvalidPatient() throws Exception {
        Patient patient = createPatient();
        patient.setName(""); // invalid

        mockMvc.perform(post("/api/patients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(patient)))
                .andExpect(status().isBadRequest());
    }

    // 3. Login Success
    @Test
    void testLoginPatient() throws Exception {
        Patient patient = createPatient();

        // First register
        mockMvc.perform(post("/api/patients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(patient)))
                .andExpect(status().isOk());

        // Then login
        mockMvc.perform(post("/api/patients/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + patient.getEmail() + "\", \"password\":\"" + patient.getPassword() + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(patient.getEmail()));
    }

    // 4. Login Fail (wrong password)
    @Test
    void testLoginFail() throws Exception {
        Patient patient = createPatient();

        // First register
        mockMvc.perform(post("/api/patients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(patient)))
                .andExpect(status().isOk());

        // Wrong password
        mockMvc.perform(post("/api/patients/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + patient.getEmail() + "\", \"password\":\"wrongpass\"}"))
                .andExpect(status().isUnauthorized());
    }

    // 5. Get All Patients
    @Test
    void testGetAllPatients() throws Exception {
        mockMvc.perform(get("/api/patients"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    // 6. Get Patient By Id
    @Test
    void testGetPatientById() throws Exception {
        Patient patient = createPatient();

        String response = mockMvc.perform(post("/api/patients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(patient)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        Patient saved = objectMapper.readValue(response, Patient.class);

        mockMvc.perform(get("/api/patients/" + saved.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(saved.getId()));
    }

    // 7. Get Patient By Invalid Id
    @Test
    void testGetPatientByInvalidId() throws Exception {
        mockMvc.perform(get("/api/patients/999999"))
                .andExpect(status().isNotFound());
    }

    // 8. Update Patient
    @Test
    void testUpdatePatient() throws Exception {
        Patient patient = createPatient();

        String response = mockMvc.perform(post("/api/patients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(patient)))
                .andReturn().getResponse().getContentAsString();

        Patient saved = objectMapper.readValue(response, Patient.class);
        saved.setAddress("Mumbai");

        mockMvc.perform(put("/api/patients/" + saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(saved)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.address").value("Mumbai"));
    }

    // 9. Update Invalid Id
    @Test
    void testUpdateInvalidId() throws Exception {
        Patient patient = createPatient();
        patient.setId(999999L);

        mockMvc.perform(put("/api/patients/999999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(patient)))
                .andExpect(status().isNotFound());
    }

    // 10. Get Donors
    @Test
    void testGetDonors() throws Exception {
        Patient donor = createPatient();
        donor.setIsDonor(true);
        donor.setBloodGroup("B+");

        mockMvc.perform(post("/api/patients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(donor)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/patients/donors?bloodGroup=B+"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].bloodGroup", everyItem(is("B+"))));
    }
}
