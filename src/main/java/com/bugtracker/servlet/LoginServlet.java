package com.bugtracker.servlet;

import com.bugtracker.model.Admin;
import com.bugtracker.model.Developer;
import com.bugtracker.service.AuthenticationService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;
import org.json.JSONObject;

@WebServlet("/api/login")
public class LoginServlet extends HttpServlet {
    private AuthenticationService authService = new AuthenticationService();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        
        try {
            String username = request.getParameter("username");
            String password = request.getParameter("password");
            
            if (username == null || username.isEmpty() || password == null || password.isEmpty()) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print(new JSONObject()
                    .put("success", false)
                    .put("message", "Username and password are required")
                    .toString());
                return;
            }
            
            // Try admin login first
            Admin admin = authService.loginAdmin(username, password);
            if (admin != null) {
                HttpSession session = request.getSession();
                session.setAttribute("userId", admin.getId());
                session.setAttribute("username", admin.getUsername());
                session.setAttribute("userRole", "ADMIN");
                session.setAttribute("fullName", admin.getFullName());
                
                response.setStatus(HttpServletResponse.SC_OK);
                out.print(new JSONObject()
                    .put("success", true)
                    .put("message", "Admin login successful")
                    .put("role", "ADMIN")
                    .put("userId", admin.getId())
                    .put("username", admin.getUsername())
                    .toString());
                return;
            }
            
            // Try developer login
            Developer developer = authService.loginDeveloper(username, password);
            if (developer != null) {
                HttpSession session = request.getSession();
                session.setAttribute("userId", developer.getId());
                session.setAttribute("username", developer.getUsername());
                session.setAttribute("userRole", "DEVELOPER");
                session.setAttribute("fullName", developer.getFullName());
                
                response.setStatus(HttpServletResponse.SC_OK);
                out.print(new JSONObject()
                    .put("success", true)
                    .put("message", "Developer login successful")
                    .put("role", "DEVELOPER")
                    .put("userId", developer.getId())
                    .put("username", developer.getUsername())
                    .toString());
                return;
            }
            
            // Login failed
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.print(new JSONObject()
                .put("success", false)
                .put("message", "Invalid credentials")
                .toString());
                
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print(new JSONObject()
                .put("success", false)
                .put("message", "Login error: " + e.getMessage())
                .toString());
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json");
        PrintWriter out = response.getWriter();
        
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("userId") != null) {
            out.print(new JSONObject()
                .put("loggedIn", true)
                .put("role", session.getAttribute("userRole"))
                .put("username", session.getAttribute("username"))
                .put("fullName", session.getAttribute("fullName"))
                .toString());
        } else {
            out.print(new JSONObject()
                .put("loggedIn", false)
                .toString());
        }
    }
}
