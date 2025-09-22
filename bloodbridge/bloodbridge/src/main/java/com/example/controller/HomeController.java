package com.example.controller;

import com.example.service.PatientService;
import com.example.service.RequestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @Autowired
    private PatientService patientService;
    
    @Autowired
    private RequestService requestService;

    @GetMapping("/")
    public String home(Model model) {
        // Add some statistics to the home page
        long totalDonors = patientService.getAllDonors().size();
        long totalRequests = requestService.getActiveBloodRequests().size();
        
        model.addAttribute("totalDonors", totalDonors);
        model.addAttribute("totalRequests", totalRequests);
        
        return "index"; // loads index.html
    }
    
    @GetMapping("/about")
    public String about() {
        return "about";
    }
    
    @GetMapping("/contact")
    public String contact() {
        return "contact";
    }
    
    @GetMapping("/guide")
    public String guide() {
        return "guide";
    }
}
