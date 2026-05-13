package com.appointment.controller;

import com.appointment.model.Employee;
import com.appointment.service.DepartmentService;
import com.appointment.service.EmployeeService;
import com.appointment.util.SessionManager;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/employees")
public class EmployeeController {

    private final EmployeeService   employeeService;
    private final DepartmentService departmentService;

    public EmployeeController(EmployeeService employeeService,
                              DepartmentService departmentService) {
        this.employeeService   = employeeService;
        this.departmentService = departmentService;
    }

    @GetMapping
    public String list(HttpSession session, Model model,
                       @RequestParam(required = false) String search) {
        if (!SessionManager.isLoggedIn(session)) return "redirect:/login";
        model.addAttribute("currentUser", SessionManager.getCurrentUser(session));
        model.addAttribute("currentEmployee", SessionManager.getCurrentEmployee(session));

        if (search != null && !search.isBlank())
            model.addAttribute("employees", employeeService.search(search));
        else
            model.addAttribute("employees", employeeService.findAll());

        model.addAttribute("departments", departmentService.findAll());
        model.addAttribute("search", search);
        return "employees";
    }

    @PostMapping("/save")
    public String save(@RequestParam String fullName,
                       @RequestParam String email,
                       @RequestParam(required = false) String phone,
                       @RequestParam String password,
                       @RequestParam(required = false) Integer departmentId,
                       @RequestParam(required = false) String title,
                       HttpSession session,
                       RedirectAttributes ra) {
        if (!SessionManager.isLoggedIn(session)) return "redirect:/login";
        try {
            employeeService.createEmployee(fullName, email, phone, password, departmentId, title);
            ra.addFlashAttribute("success", "Employee added successfully.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/employees";
    }

    @PostMapping("/update")
    public String update(@RequestParam int id,
                         @RequestParam(required = false) String title,
                         HttpSession session,
                         RedirectAttributes ra) {
        if (!SessionManager.isLoggedIn(session)) return "redirect:/login";
        try {
            Employee emp = employeeService.findById(id);
            emp.setTitle(title);
            employeeService.update(emp);
            ra.addFlashAttribute("success", "Employee updated.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/employees";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable int id, HttpSession session, RedirectAttributes ra) {
        if (!SessionManager.isLoggedIn(session)) return "redirect:/login";
        try {
            employeeService.delete(id);
            ra.addFlashAttribute("success", "Employee deleted.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/employees";
    }
}