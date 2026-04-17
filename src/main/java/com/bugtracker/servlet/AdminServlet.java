package com.bugtracker.servlet;

import com.bugtracker.model.Admin;
import com.bugtracker.service.AdminService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

@WebServlet("/api/admin")
public class AdminServlet extends HttpServlet {
    private AdminService adminService = new AdminService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        
        // Check authorization
        if (!isAdmin(request)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            out.print(new JSONObject().put("success", false).put("message", "Unauthorized").toString());
            return;
        }
        
        try {
            String idParam = request.getParameter("id");
            
            if (idParam != null) {
                // Get admin by ID
                long id = Long.parseLong(idParam);
                Admin admin = adminService.getAdminById(id);
                
                if (admin != null) {
                    response.setStatus(HttpServletResponse.SC_OK);
                    out.print(new JSONObject()
                        .put("success", true)
                        .put("data", adminToJSON(admin))
                        .toString());
                } else {
                    response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    out.print(new JSONObject()
                        .put("success", false)
                        .put("message", "Admin not found")
                        .toString());
                }
            } else {
                // Get all admins
                List<Admin> admins = adminService.getAllAdmins();
                JSONArray jsonArray = new JSONArray();
                for (Admin admin : admins) {
                    jsonArray.put(adminToJSON(admin));
                }
                
                response.setStatus(HttpServletResponse.SC_OK);
                out.print(new JSONObject()
                    .put("success", true)
                    .put("data", jsonArray)
                    .toString());
            }
        } catch (NumberFormatException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print(new JSONObject()
                .put("success", false)
                .put("message", "Invalid ID format")
                .toString());
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print(new JSONObject()
                .put("success", false)
                .put("message", "Error: " + e.getMessage())
                .toString());
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        
        // Check authorization
        if (!isAdmin(request)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            out.print(new JSONObject().put("success", false).put("message", "Unauthorized").toString());
            return;
        }
        
        try {
            String username = request.getParameter("username");
            String password = request.getParameter("password");
            String fullName = request.getParameter("fullName");
            String email = request.getParameter("email");
            String phoneNumber = request.getParameter("phoneNumber");
            
            if (username == null || username.isEmpty() || password == null || password.isEmpty() ||
                fullName == null || fullName.isEmpty() || email == null || email.isEmpty()) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print(new JSONObject()
                    .put("success", false)
                    .put("message", "Missing required fields")
                    .toString());
                return;
            }
            
            Admin admin = new Admin(username, password, fullName, email);
            admin.setPhoneNumber(phoneNumber);
            
            if (adminService.createAdmin(admin)) {
                response.setStatus(HttpServletResponse.SC_CREATED);
                out.print(new JSONObject()
                    .put("success", true)
                    .put("message", "Admin created successfully")
                    .toString());
            } else {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                out.print(new JSONObject()
                    .put("success", false)
                    .put("message", "Failed to create admin")
                    .toString());
            }
        } catch (IllegalArgumentException e) {
            response.setStatus(HttpServletResponse.SC_CONFLICT);
            out.print(new JSONObject()
                .put("success", false)
                .put("message", e.getMessage())
                .toString());
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print(new JSONObject()
                .put("success", false)
                .put("message", "Error: " + e.getMessage())
                .toString());
        }
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        
        // Check authorization
        if (!isAdmin(request)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            out.print(new JSONObject().put("success", false).put("message", "Unauthorized").toString());
            return;
        }
        
        try {
            String idParam = request.getParameter("id");
            if (idParam == null || idParam.isEmpty()) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print(new JSONObject()
                    .put("success", false)
                    .put("message", "Admin ID is required")
                    .toString());
                return;
            }
            
            long id = Long.parseLong(idParam);
            Admin admin = adminService.getAdminById(id);
            
            if (admin == null) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                out.print(new JSONObject()
                    .put("success", false)
                    .put("message", "Admin not found")
                    .toString());
                return;
            }
            
            // Update fields
            String fullName = request.getParameter("fullName");
            String email = request.getParameter("email");
            String phoneNumber = request.getParameter("phoneNumber");
            String activeStr = request.getParameter("active");
            String lockedStr = request.getParameter("locked");
            
            if (fullName != null && !fullName.isEmpty()) {
                admin.setFullName(fullName);
            }
            if (email != null && !email.isEmpty()) {
                admin.setEmail(email);
            }
            if (phoneNumber != null) {
                admin.setPhoneNumber(phoneNumber);
            }
            if (activeStr != null) {
                admin.setActive(Boolean.parseBoolean(activeStr));
            }
            if (lockedStr != null) {
                admin.setLocked(Boolean.parseBoolean(lockedStr));
            }
            
            if (adminService.updateAdmin(admin)) {
                response.setStatus(HttpServletResponse.SC_OK);
                out.print(new JSONObject()
                    .put("success", true)
                    .put("message", "Admin updated successfully")
                    .toString());
            } else {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                out.print(new JSONObject()
                    .put("success", false)
                    .put("message", "Failed to update admin")
                    .toString());
            }
        } catch (NumberFormatException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print(new JSONObject()
                .put("success", false)
                .put("message", "Invalid ID format")
                .toString());
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print(new JSONObject()
                .put("success", false)
                .put("message", "Error: " + e.getMessage())
                .toString());
        }
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        
        // Check authorization
        if (!isAdmin(request)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            out.print(new JSONObject().put("success", false).put("message", "Unauthorized").toString());
            return;
        }
        
        try {
            String idParam = request.getParameter("id");
            if (idParam == null || idParam.isEmpty()) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print(new JSONObject()
                    .put("success", false)
                    .put("message", "Admin ID is required")
                    .toString());
                return;
            }
            
            long id = Long.parseLong(idParam);
            
            if (adminService.deleteAdmin(id)) {
                response.setStatus(HttpServletResponse.SC_OK);
                out.print(new JSONObject()
                    .put("success", true)
                    .put("message", "Admin deleted successfully")
                    .toString());
            } else {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                out.print(new JSONObject()
                    .put("success", false)
                    .put("message", "Failed to delete admin")
                    .toString());
            }
        } catch (NumberFormatException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print(new JSONObject()
                .put("success", false)
                .put("message", "Invalid ID format")
                .toString());
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print(new JSONObject()
                .put("success", false)
                .put("message", "Error: " + e.getMessage())
                .toString());
        }
    }

    private JSONObject adminToJSON(Admin admin) {
        return new JSONObject()
            .put("id", admin.getId())
            .put("username", admin.getUsername())
            .put("fullName", admin.getFullName())
            .put("email", admin.getEmail())
            .put("phoneNumber", admin.getPhoneNumber())
            .put("active", admin.isActive())
            .put("locked", admin.isLocked())
            .put("createdAt", admin.getCreatedAt())
            .put("lastLoginAt", admin.getLastLoginAt());
    }

    private boolean isAdmin(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session != null && "ADMIN".equals(session.getAttribute("userRole"));
    }
}
