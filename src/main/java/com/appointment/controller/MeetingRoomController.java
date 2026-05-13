package com.appointment.controller;

import com.appointment.model.MeetingRoom;
import com.appointment.service.MeetingRoomService;
import com.appointment.util.SessionManager;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/rooms")
public class MeetingRoomController {

    private final MeetingRoomService meetingRoomService;

    public MeetingRoomController(MeetingRoomService meetingRoomService) {
        this.meetingRoomService = meetingRoomService;
    }

    @GetMapping
    public String list(HttpSession session, Model model) {
        if (!SessionManager.isLoggedIn(session)) return "redirect:/login";
        model.addAttribute("currentUser", SessionManager.getCurrentUser(session));
        model.addAttribute("currentEmployee", SessionManager.getCurrentEmployee(session));
        model.addAttribute("rooms", meetingRoomService.findAll());
        return "rooms";
    }

    @PostMapping("/save")
    public String save(@RequestParam String name,
                       @RequestParam(required = false) Integer floor,
                       @RequestParam int capacity,
                       @RequestParam(required = false) String locationInfo,
                       HttpSession session, RedirectAttributes ra) {
        if (!SessionManager.isLoggedIn(session)) return "redirect:/login";
        try {
            meetingRoomService.create(name, floor, capacity, locationInfo);
            ra.addFlashAttribute("success", "Room added.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/rooms";
    }

    @PostMapping("/update")
    public String update(@RequestParam int id,
                         @RequestParam String name,
                         @RequestParam(required = false) Integer floor,
                         @RequestParam int capacity,
                         @RequestParam(required = false) String locationInfo,
                         HttpSession session, RedirectAttributes ra) {
        if (!SessionManager.isLoggedIn(session)) return "redirect:/login";
        try {
            MeetingRoom r = meetingRoomService.findById(id);
            r.setName(name); r.setFloor(floor);
            r.setCapacity(capacity); r.setLocationInfo(locationInfo);
            meetingRoomService.update(r);
            ra.addFlashAttribute("success", "Room updated.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/rooms";
    }

    @GetMapping("/toggle/{id}")
    public String toggle(@PathVariable int id, HttpSession session, RedirectAttributes ra) {
        if (!SessionManager.isLoggedIn(session)) return "redirect:/login";
        try {
            MeetingRoom r = meetingRoomService.findById(id);
            r.setActive(!r.isActive());
            meetingRoomService.update(r);
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/rooms";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable int id, HttpSession session, RedirectAttributes ra) {
        if (!SessionManager.isLoggedIn(session)) return "redirect:/login";
        try {
            meetingRoomService.hardDelete(id);
            ra.addFlashAttribute("success", "Room deleted.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/rooms";
    }
}