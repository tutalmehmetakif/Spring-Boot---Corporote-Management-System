package com.appointment.controller;

import com.appointment.model.ExternalContact;
import com.appointment.service.ExternalContactService;
import com.appointment.util.SessionManager;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/contacts")
public class ExternalContactController {

    private final ExternalContactService service;

    public ExternalContactController(ExternalContactService service) {
        this.service = service;
    }

    @GetMapping
    public String list(HttpSession session, Model model,
                       @RequestParam(required = false) String search) {
        if (!SessionManager.isLoggedIn(session)) return "redirect:/login";
        model.addAttribute("currentUser", SessionManager.getCurrentUser(session));
        model.addAttribute("currentEmployee", SessionManager.getCurrentEmployee(session));

        if (search != null && !search.isBlank())
            model.addAttribute("contacts", service.search(search));
        else
            model.addAttribute("contacts", service.findAll());
        model.addAttribute("search", search);
        return "contacts";
    }

    @PostMapping("/save")
    public String save(@RequestParam String fullName,
                       @RequestParam(required = false) String title,
                       @RequestParam(required = false) String companyName,
                       @RequestParam(required = false) String email,
                       @RequestParam(required = false) String phone,
                       HttpSession session, RedirectAttributes ra) {
        if (!SessionManager.isLoggedIn(session)) return "redirect:/login";
        try {
            service.create(fullName, companyName, title, email, phone);
            ra.addFlashAttribute("success", "Contact added.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/contacts";
    }

    @PostMapping("/update")
    public String update(@RequestParam int id,
                         @RequestParam String fullName,
                         @RequestParam(required = false) String title,
                         @RequestParam(required = false) String companyName,
                         @RequestParam(required = false) String email,
                         @RequestParam(required = false) String phone,
                         HttpSession session, RedirectAttributes ra) {
        if (!SessionManager.isLoggedIn(session)) return "redirect:/login";
        try {
            ExternalContact c = service.findById(id);
            c.setFullName(fullName); c.setTitle(title);
            c.setCompanyName(companyName); c.setEmail(email); c.setPhone(phone);
            service.update(c);
            ra.addFlashAttribute("success", "Contact updated.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/contacts";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable int id, HttpSession session, RedirectAttributes ra) {
        if (!SessionManager.isLoggedIn(session)) return "redirect:/login";
        try {
            service.delete(id);
            ra.addFlashAttribute("success", "Contact deleted.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/contacts";
    }
}