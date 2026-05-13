package com.appointment.controller;

import com.appointment.model.Department;
import com.appointment.service.DepartmentService;
import com.appointment.util.SessionManager;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/departments")
public class DepartmentController {

    private final DepartmentService departmentService;

    public DepartmentController(DepartmentService departmentService) {
        this.departmentService = departmentService;
    }

    @GetMapping
    public String list(HttpSession session, Model model) {
        if (!SessionManager.isLoggedIn(session)) return "redirect:/login";
        model.addAttribute("currentUser", SessionManager.getCurrentUser(session));
        model.addAttribute("currentEmployee", SessionManager.getCurrentEmployee(session));
        model.addAttribute("departments", departmentService.findAll());
        return "departments";
    }

    @PostMapping("/save")
    public String save(@RequestParam String name,
                       HttpSession session, RedirectAttributes ra) {
        if (!SessionManager.isLoggedIn(session)) return "redirect:/login";
        try {
            departmentService.create(name);
            ra.addFlashAttribute("success", "Department created.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/departments";
    }

    @PostMapping("/update")
    public String update(@RequestParam int id, @RequestParam String name,
                         HttpSession session, RedirectAttributes ra) {
        if (!SessionManager.isLoggedIn(session)) return "redirect:/login";
        try {
            Department d = departmentService.findById(id);
            d.setName(name);
            departmentService.update(d);
            ra.addFlashAttribute("success", "Department updated.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/departments";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable int id, HttpSession session, RedirectAttributes ra) {
        if (!SessionManager.isLoggedIn(session)) return "redirect:/login";
        try {
            departmentService.delete(id);
            ra.addFlashAttribute("success", "Department deleted.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/departments";
    }
}