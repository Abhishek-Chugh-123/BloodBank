package com.example.controller;

import com.example.entity.BloodRequest;
import com.example.entity.Patient;
import com.example.service.PatientService;
import com.example.service.RequestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import javax.validation.Valid;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/requests")
public class RequestController {
    
    @Autowired
    private RequestService requestService;
    
    @Autowired
    private PatientService patientService;
    
    @GetMapping("/create")
    public String showCreateRequestForm(HttpServletRequest request, Model model, RedirectAttributes redirectAttributes) {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("loggedInPatient") == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please login first to create a blood request");
            return "redirect:/patients/login";
        }
        
        Patient loggedInPatient = (Patient) session.getAttribute("loggedInPatient");
        BloodRequest bloodRequest = new BloodRequest();
        bloodRequest.setPatient(loggedInPatient);
        
        model.addAttribute("bloodRequest", bloodRequest);
        model.addAttribute("patient", loggedInPatient);
        return "request/create";
    }
    
    @PostMapping("/create")
    public String createBloodRequest(@Valid @ModelAttribute("bloodRequest") BloodRequest bloodRequest,
                                   BindingResult result,
                                   HttpServletRequest request,
                                   RedirectAttributes redirectAttributes,
                                   Model model) {
        
        // Debug logging
        System.out.println("=== Blood Request Form Submission Debug ===");
        System.out.println("Blood Group: " + bloodRequest.getBloodGroup());
        System.out.println("Hospital: " + bloodRequest.getHospital());
        System.out.println("Units: " + bloodRequest.getUnits());
        System.out.println("Urgency Level: " + bloodRequest.getUrgencyLevel());
        System.out.println("Contact Number: " + bloodRequest.getContactNumber());
        System.out.println("Additional Notes: " + bloodRequest.getAdditionalNotes());
        System.out.println("Needed By: " + bloodRequest.getNeededBy());
        
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("loggedInPatient") == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please login first");
            return "redirect:/patients/login";
        }
        
        Patient loggedInPatient = (Patient) session.getAttribute("loggedInPatient");
        System.out.println("Logged in patient: " + loggedInPatient.getName() + " (ID: " + loggedInPatient.getId() + ")");
        
        if (result.hasErrors()) {
            System.out.println("Validation errors found:");
            result.getAllErrors().forEach(error -> System.out.println(" - " + error.getDefaultMessage()));
            model.addAttribute("patient", loggedInPatient);
            return "request/create";
        }
        
        bloodRequest.setPatient(loggedInPatient);
        bloodRequest.setCreatedAt(LocalDateTime.now()); // explicitly set this

        
        // Debug the object before saving
        System.out.println("Final bloodRequest object before saving:");
        System.out.println("Patient: " + bloodRequest.getPatient().getName());
        System.out.println("Blood Group: " + bloodRequest.getBloodGroup());
        System.out.println("Hospital: " + bloodRequest.getHospital());
        System.out.println("Units: " + bloodRequest.getUnits());
        

        
        requestService.saveBloodRequest(bloodRequest);
        
        redirectAttributes.addFlashAttribute("successMessage", "Blood request created successfully!");
        return "redirect:/requests/my-requests";
    }
    
    @GetMapping("/all")
    public String showAllRequests(@RequestParam(required = false) String bloodGroup, Model model) {
        List<BloodRequest> requests;
        
        if (bloodGroup != null && !bloodGroup.isEmpty()) {
            requests = requestService.getActiveBloodRequestsByBloodGroup(bloodGroup);
        } else {
            requests = requestService.getActiveBloodRequests();
        }
        
        model.addAttribute("requests", requests);
        model.addAttribute("selectedBloodGroup", bloodGroup);
        return "request/all";
    }
    
    @GetMapping("/my-requests")
    public String showMyRequests(HttpServletRequest request, Model model, RedirectAttributes redirectAttributes) {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("loggedInPatient") == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please login first");
            return "redirect:/patients/login";
        }
        
        Patient loggedInPatient = (Patient) session.getAttribute("loggedInPatient");
        List<BloodRequest> requests = requestService.getBloodRequestsByPatientId(loggedInPatient.getId());
        model.addAttribute("requests", requests);
        model.addAttribute("patient", loggedInPatient);
        return "request/my-requests";
    }
    
    @GetMapping("/details/{id}")
    public String showRequestDetails(@PathVariable Long id, Model model) {
        Optional<BloodRequest> request = requestService.getBloodRequestById(id);
        if (request.isPresent()) {
            model.addAttribute("request", request.get());
            return "request/details";
        }
        return "redirect:/requests/all";
    }
    
    @PostMapping("/fulfill/{id}")
    public String fulfillRequest(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        BloodRequest request = requestService.fulfillRequest(id);
        if (request != null) {
            redirectAttributes.addFlashAttribute("successMessage", "Request marked as fulfilled!");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Request not found!");
        }
        return "redirect:/requests/all";
    }
    
    @PostMapping("/cancel/{id}")
    public String cancelRequest(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Optional<BloodRequest> existingRequest = requestService.getBloodRequestById(id);
        if (existingRequest.isPresent()) {
            requestService.cancelRequest(id);
            redirectAttributes.addFlashAttribute("successMessage", "Request cancelled successfully!");
            return "redirect:/requests/my-requests";
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Request not found!");
            return "redirect:/requests/all";
        }
    }
    
    @GetMapping("/edit/{id}")
    public String showEditRequestForm(@PathVariable Long id, Model model) {
        Optional<BloodRequest> request = requestService.getBloodRequestById(id);
        if (request.isPresent() && "ACTIVE".equals(request.get().getStatus())) {
            model.addAttribute("bloodRequest", request.get());
            model.addAttribute("patient", request.get().getPatient());
            return "request/edit";
        }
        return "redirect:/requests/all";
    }
    
    @PostMapping("/edit/{id}")
    public String updateBloodRequest(@PathVariable Long id,
                                   @Valid @ModelAttribute("bloodRequest") BloodRequest bloodRequest,
                                   BindingResult result,
                                   RedirectAttributes redirectAttributes,
                                   Model model) {
        
        Optional<BloodRequest> existingRequest = requestService.getBloodRequestById(id);
        if (!existingRequest.isPresent()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Request not found!");
            return "redirect:/requests/all";
        }
        
        if (result.hasErrors()) {
            model.addAttribute("patient", existingRequest.get().getPatient());
            return "request/edit";
        }
        
        bloodRequest.setId(id);
        bloodRequest.setPatient(existingRequest.get().getPatient());
        bloodRequest.setCreatedAt(existingRequest.get().getCreatedAt());
        
        requestService.updateBloodRequest(bloodRequest);
        redirectAttributes.addFlashAttribute("successMessage", "Request updated successfully!");
        return "redirect:/requests/details/" + id;
    }
}
