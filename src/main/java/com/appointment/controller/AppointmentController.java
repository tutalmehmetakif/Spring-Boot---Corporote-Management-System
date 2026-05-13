package com.appointment.controller;

import com.appointment.model.enums.AppointmentStatus;
import com.appointment.model.enums.ParticipantRole;
import com.appointment.model.enums.ResponseStatus;
import com.appointment.repository.MeetingRoomRepository;
import com.appointment.service.AppointmentService;
import com.appointment.service.EmployeeService;
import com.appointment.service.ExternalContactService;
import com.appointment.service.MeetingRoomService;
import com.appointment.util.SessionManager;
import jakarta.servlet.http.HttpSession;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.LocalDateTime;

@Controller
@RequestMapping("/appointments")
public class AppointmentController {

    private final AppointmentService     appointmentService;
    private final MeetingRoomService     meetingRoomService;
    private final MeetingRoomRepository  meetingRoomRepository;
    private final EmployeeService        employeeService;
    private final ExternalContactService externalContactService;

    public AppointmentController(AppointmentService appointmentService,
                                 MeetingRoomService meetingRoomService,
                                 MeetingRoomRepository meetingRoomRepository,
                                 EmployeeService employeeService,
                                 ExternalContactService externalContactService) {
        this.appointmentService     = appointmentService;
        this.meetingRoomService     = meetingRoomService;
        this.meetingRoomRepository  = meetingRoomRepository;
        this.employeeService        = employeeService;
        this.externalContactService = externalContactService;
    }

    @GetMapping
    public String list(HttpSession session, Model model) {
        if (!SessionManager.isLoggedIn(session)) return "redirect:/login";
        model.addAttribute("currentUser", SessionManager.getCurrentUser(session));
        model.addAttribute("currentEmployee", SessionManager.getCurrentEmployee(session));
        model.addAttribute("appointments",
                appointmentService.findAll(null, null, null, null, null));
        model.addAttribute("rooms", meetingRoomRepository.findByActiveTrue());
        model.addAttribute("employees", employeeService.findAll());
        model.addAttribute("contacts", externalContactService.findAll());
        model.addAttribute("statuses", AppointmentStatus.values());
        return "appointments";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable int id, HttpSession session, Model model) {
        if (!SessionManager.isLoggedIn(session)) return "redirect:/login";
        model.addAttribute("currentUser", SessionManager.getCurrentUser(session));
        model.addAttribute("currentEmployee", SessionManager.getCurrentEmployee(session));
        model.addAttribute("appointment", appointmentService.findById(id));
        model.addAttribute("employees", employeeService.findAll());
        model.addAttribute("contacts", externalContactService.findAll());
        model.addAttribute("roles", ParticipantRole.values());
        return "appointment-detail";
    }

    @PostMapping("/save")
    public String save(@RequestParam(required = false) Integer roomId,
                       @RequestParam String subject,
                       @RequestParam(required = false) String description,
                       @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
                       @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime,
                       HttpSession session, RedirectAttributes ra) {
        if (!SessionManager.isLoggedIn(session)) return "redirect:/login";
        try {
            var emp = SessionManager.getCurrentEmployee(session);
            if (emp == null) throw new RuntimeException("No employee record found.");
            appointmentService.create(emp.getId(), roomId, subject, description, startTime, endTime);
            ra.addFlashAttribute("success", "Appointment created.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/appointments";
    }

    @PostMapping("/update")
    public String update(@RequestParam int id,
                         @RequestParam(required = false) Integer roomId,
                         @RequestParam String subject,
                         @RequestParam(required = false) String description,
                         @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
                         @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime,
                         HttpSession session, RedirectAttributes ra) {
        if (!SessionManager.isLoggedIn(session)) return "redirect:/login";
        try {
            appointmentService.update(id, roomId, subject, description, startTime, endTime);
            ra.addFlashAttribute("success", "Appointment updated.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/appointments/" + id;
    }

    @GetMapping("/cancel/{id}")
    public String cancel(@PathVariable int id, HttpSession session, RedirectAttributes ra) {
        if (!SessionManager.isLoggedIn(session)) return "redirect:/login";
        try {
            var emp = SessionManager.getCurrentEmployee(session);
            appointmentService.cancel(id, emp != null ? emp.getId() : 0);
            ra.addFlashAttribute("success", "Appointment cancelled.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/appointments";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable int id, HttpSession session, RedirectAttributes ra) {
        if (!SessionManager.isLoggedIn(session)) return "redirect:/login";
        try {
            appointmentService.delete(id);
            ra.addFlashAttribute("success", "Appointment deleted.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/appointments";
    }

    @PostMapping("/participant/add-employee")
    public String addEmployee(@RequestParam int appointmentId,
                              @RequestParam int employeeId,
                              @RequestParam ParticipantRole role,
                              HttpSession session, RedirectAttributes ra) {
        if (!SessionManager.isLoggedIn(session)) return "redirect:/login";
        try {
            appointmentService.addEmployeeParticipant(appointmentId, employeeId, role);
            ra.addFlashAttribute("success", "Participant added.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/appointments/" + appointmentId;
    }

    @PostMapping("/participant/add-external")
    public String addExternal(@RequestParam int appointmentId,
                              @RequestParam int externalContactId,
                              @RequestParam ParticipantRole role,
                              HttpSession session, RedirectAttributes ra) {
        if (!SessionManager.isLoggedIn(session)) return "redirect:/login";
        try {
            appointmentService.addExternalParticipant(appointmentId, externalContactId, role);
            ra.addFlashAttribute("success", "External contact added.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/appointments/" + appointmentId;
    }

    @GetMapping("/participant/remove/{participantId}")
    public String removeParticipant(@PathVariable int participantId,
                                    @RequestParam int appointmentId,
                                    HttpSession session, RedirectAttributes ra) {
        if (!SessionManager.isLoggedIn(session)) return "redirect:/login";
        try {
            appointmentService.removeParticipant(participantId);
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/appointments/" + appointmentId;
    }

    @GetMapping("/rsvp/{participantId}")
    public String rsvp(@PathVariable int participantId,
                       @RequestParam ResponseStatus response,
                       @RequestParam int appointmentId,
                       HttpSession session, RedirectAttributes ra) {
        if (!SessionManager.isLoggedIn(session)) return "redirect:/login";
        try {
            appointmentService.respondToInvitation(participantId, response);
            ra.addFlashAttribute("success", "Response recorded: " + response);
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/appointments/" + appointmentId;
    }
}