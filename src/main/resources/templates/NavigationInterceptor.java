package com.appointment.config;

import com.appointment.model.Employee;
import com.appointment.service.NotificationService;
import com.appointment.util.SessionManager;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

@Component
public class NavigationInterceptor implements HandlerInterceptor {

    private final NotificationService notificationService;

    public NavigationInterceptor(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @Override
    public void postHandle(HttpServletRequest request,
                           HttpServletResponse response,
                           Object handler,
                           ModelAndView mav) {
        if (mav == null || !mav.hasView()) return;

        String viewName = mav.getViewName();
        if (viewName == null || viewName.startsWith("redirect:")) return;

        // Active page
        String uri = request.getRequestURI();
        String active = "dashboard";
        if (uri.contains("/appointments")) active = "appointments";
        else if (uri.contains("/employees"))  active = "employees";
        else if (uri.contains("/contacts"))   active = "contacts";
        else if (uri.contains("/notifications")) active = "notifications";
        else if (uri.contains("/users"))      active = "users";
        else if (uri.contains("/rooms"))      active = "rooms";
        else if (uri.contains("/departments")) active = "departments";

        mav.addObject("activePage", active);

        // Unread count
        Employee emp = SessionManager.getCurrentEmployee(request.getSession(false));
        if (emp != null) {
            try {
                int unread = notificationService.getUnreadCount(emp.getId());
                mav.addObject("unreadCount", unread);
            } catch (Exception ignored) {}
        }
    }
}
