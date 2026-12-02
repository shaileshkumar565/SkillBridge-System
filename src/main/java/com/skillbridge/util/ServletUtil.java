package com.skillbridge.util;

import com.skillbridge.model.Student;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * Shared helper utilities for SkillBridge Servlets.
 */
public final class ServletUtil {

    private ServletUtil() {
    }

    public static Student getLoggedInStudent(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) {
            return null;
        }
        Object obj = session.getAttribute("student");
        Object role = session.getAttribute("role");
        if (obj instanceof Student && "STUDENT".equals(role)) {
            return (Student) obj;
        }
        return null;
    }

    public static void setNoCache(HttpServletResponse resp) {
        resp.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        resp.setHeader("Pragma", "no-cache");
        resp.setDateHeader("Expires", 0);
    }

    public static void setFlash(HttpServletRequest req, String type, String message) {
        HttpSession session = req.getSession(true);
        session.setAttribute("flashType", type);
        session.setAttribute("flashMessage", message);
    }

    public static void consumeFlash(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session != null) {
            Object type = session.getAttribute("flashType");
            Object msg = session.getAttribute("flashMessage");
            if (msg != null) {
                req.setAttribute("flashType", type);
                req.setAttribute("flashMessage", msg);
                session.removeAttribute("flashType");
                session.removeAttribute("flashMessage");
            }
        }
    }
}
