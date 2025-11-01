package com.example.conference.controller;

import com.example.conference.model.Registration;
import com.example.conference.service.RegistrationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
@RequestMapping("/registrations")
public class RegistrationController {
    
    private final RegistrationService registrationService;
    
    @Autowired
    public RegistrationController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }
    
    @GetMapping
    public String listRegistrations(Model model) {
        model.addAttribute("registrations", registrationService.getAllRegistrations());
        return "registrations/list";
    }
    
    @GetMapping("/{id}")
    public String viewRegistration(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<Registration> registration = registrationService.getRegistrationById(id);
        if (registration.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Registration not found with ID: " + id);
            return "redirect:/registrations";
        }
        model.addAttribute("registration", registration.get());
        return "registrations/view";
    }
    
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("registration", new Registration());
        model.addAttribute("isEdit", false);
        return "registrations/form";
    }
    
    @PostMapping
    public String createRegistration(@Valid @ModelAttribute Registration registration,
                                    BindingResult bindingResult,
                                    Model model,
                                    RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", false);
            return "registrations/form";
        }
        
        Registration created = registrationService.createRegistration(registration);
        redirectAttributes.addFlashAttribute("success", "Registration created successfully for " + created.getName());
        return "redirect:/registrations";
    }
    
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<Registration> registration = registrationService.getRegistrationById(id);
        if (registration.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Registration not found with ID: " + id);
            return "redirect:/registrations";
        }
        model.addAttribute("registration", registration.get());
        model.addAttribute("isEdit", true);
        return "registrations/form";
    }
    
    @PostMapping("/{id}")
    public String updateRegistration(@PathVariable Long id,
                                    @Valid @ModelAttribute Registration registration,
                                    BindingResult bindingResult,
                                    Model model,
                                    RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", true);
            registration.setId(id);
            return "registrations/form";
        }
        
        Optional<Registration> updated = registrationService.updateRegistration(id, registration);
        if (updated.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Registration not found with ID: " + id);
            return "redirect:/registrations";
        }
        
        redirectAttributes.addFlashAttribute("success", "Registration updated successfully for " + updated.get().getName());
        return "redirect:/registrations";
    }
    
    @PostMapping("/{id}/delete")
    public String deleteRegistration(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        boolean deleted = registrationService.deleteRegistration(id);
        if (deleted) {
            redirectAttributes.addFlashAttribute("success", "Registration deleted successfully");
        } else {
            redirectAttributes.addFlashAttribute("error", "Registration not found with ID: " + id);
        }
        return "redirect:/registrations";
    }
}
