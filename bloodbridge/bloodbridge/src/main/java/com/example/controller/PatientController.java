package com.example.controller;

import com.example.entity.Patient;
import com.example.service.PatientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import javax.validation.Valid;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/patients")
public class PatientController {
    
    @Autowired
    private PatientService patientService;
    
    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("patient", new Patient());
        return "patient/register";
    }
    
    @PostMapping("/register")
    public String registerPatient(@Valid @ModelAttribute("patient") Patient patient,
                                 BindingResult result,
                                 RedirectAttributes redirectAttributes,
                                 Model model) {
        
        if (patientService.existsByEmail(patient.getEmail())) {
            model.addAttribute("errorMessage", "Email already exists!");
            return "patient/register";
        }
        
        if (result.hasErrors()) {
            return "patient/register";
        }
        
        patientService.savePatient(patient);
        redirectAttributes.addFlashAttribute("successMessage", "Registration successful! Please login.");
        return "redirect:/patients/login";
    }
    
    @GetMapping("/login")
    public String showLoginForm() {
        return "patient/login";
    }
    
    @PostMapping("/login")
    public String loginPatient(@RequestParam String email, 
                              @RequestParam String password,
                              HttpServletRequest request,
                              RedirectAttributes redirectAttributes) {
        Optional<Patient> patient = patientService.authenticatePatient(email, password);
        
        if (patient.isPresent()) {
            HttpSession session = request.getSession();
            session.setAttribute("loggedInPatient", patient.get());
            
            redirectAttributes.addFlashAttribute("successMessage", "Login successful!");
            return "redirect:/patients/dashboard";
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Invalid email or password");
            return "redirect:/patients/login";
        }
    }
    
    @GetMapping("/dashboard")
    public String showDashboard(HttpServletRequest request, Model model, RedirectAttributes redirectAttributes) {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("loggedInPatient") == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please login first");
            return "redirect:/patients/login";
        }
        
        Patient loggedInPatient = (Patient) session.getAttribute("loggedInPatient");
        model.addAttribute("patient", loggedInPatient);
        return "patient/dashboard";
    }
    
    @GetMapping("/donors")
    public String showDonors(@RequestParam(required = false) String bloodGroup, Model model) {
        List<Patient> donors;
        
        if (bloodGroup != null && !bloodGroup.isEmpty()) {
            donors = patientService.getDonorsByBloodGroup(bloodGroup);
        } else {
            donors = patientService.getAllDonors();
        }
        
        model.addAttribute("donors", donors);
        model.addAttribute("selectedBloodGroup", bloodGroup);
        return "patient/donors";
    }
    
    @GetMapping("/profile/{id}")
    public String showProfile(@PathVariable Long id, Model model) {
        Optional<Patient> patient = patientService.getPatientById(id);
        if (patient.isPresent()) {
            model.addAttribute("patient", patient.get());
            return "patient/profile";
        }
        return "redirect:/patients/login";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Optional<Patient> patient = patientService.getPatientById(id);
        if (patient.isPresent()) {
            model.addAttribute("patient", patient.get());
            return "patient/edit";
        }
        return "redirect:/patients/login";
    }
    
    @PostMapping("/edit/{id}")
    public String updatePatient(@PathVariable Long id,
                               @Valid @ModelAttribute("patient") Patient patient,
                               BindingResult result,
                               RedirectAttributes redirectAttributes,
                               Model model) {
        
        if (result.hasErrors()) {
            return "patient/edit";
        }
        
        patient.setId(id);
        patientService.updatePatient(patient);
        redirectAttributes.addFlashAttribute("successMessage", "Profile updated successfully!");
        return "redirect:/patients/profile/" + id;
    }
    
    @PostMapping("/logout")
    public String logout(HttpServletRequest request, RedirectAttributes redirectAttributes) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        redirectAttributes.addFlashAttribute("successMessage", "Logged out successfully!");
        return "redirect:/";
    }
}
