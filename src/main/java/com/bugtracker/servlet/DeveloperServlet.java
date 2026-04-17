package com.bugtracker.servlet;

import com.bugtracker.model.Developer;
import com.bugtracker.service.DeveloperService;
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

@WebServlet("/api/developer")
public class DeveloperServlet extends HttpServlet {
    private DeveloperService developerService = new DeveloperService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        
        // Check authorization - only admin can view all developers
        if (!isAdmin(request)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            out.print(new JSONObject().put("success", false).put("message", "Unauthorized").toString());
            return;
        }
        
        try {
            String idParam = request.getParameter("id");
            
            if (idParam != null) {
                // Get developer by ID
                long id = Long.parseLong(idParam);
                Developer developer = developerService.getDeveloperById(id);
                
                if (developer != null) {
                    response.setStatus(HttpServletResponse.SC_OK);
                    out.print(new JSONObject()
                        .put("success", true)
                        .put("data", developerToJSON(developer))
                        .toString());
                } else {
                    response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    out.print(new JSONObject()
                        .put("success", false)
                        .put("message", "Developer not found")
                        .toString());
                }
            } else {
                // Get all developers
                List<Developer> developers = developerService.getAllDevelopers();
                JSONArray jsonArray = new JSONArray();
                for (Developer developer : developers) {
                    jsonArray.put(developerToJSON(developer));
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
        
        // Check authorization - only admin can create developers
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
            String position = request.getParameter("position");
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
            
            Developer developer = new Developer(username, password, fullName, email, position);
            developer.setPhoneNumber(phoneNumber);
            
            if (developerService.createDeveloper(developer)) {
                response.setStatus(HttpServletResponse.SC_CREATED);
                out.print(new JSONObject()
                    .put("success", true)
                    .put("message", "Developer created successfully")
                    .toString());
            } else {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                out.print(new JSONObject()
                    .put("success", false)
                    .put("message", "Failed to create developer")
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
        
        // Check authorization - only admin can update developers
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
                    .put("message", "Developer ID is required")
                    .toString());
                return;
            }
            
            long id = Long.parseLong(idParam);
            Developer developer = developerService.getDeveloperById(id);
            
            if (developer == null) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                out.print(new JSONObject()
                    .put("success", false)
                    .put("message", "Developer not found")
                    .toString());
                return;
            }
            
            // Update fields
            String fullName = request.getParameter("fullName");
            String email = request.getParameter("email");
            String phoneNumber = request.getParameter("phoneNumber");
            String position = request.getParameter("position");
            String activeStr = request.getParameter("active");
            String lockedStr = request.getParameter("locked");
            
            if (fullName != null && !fullName.isEmpty()) {
                developer.setFullName(fullName);
            }
            if (email != null && !email.isEmpty()) {
                developer.setEmail(email);
            }
            if (phoneNumber != null) {
                developer.setPhoneNumber(phoneNumber);
            }
            if (position != null) {
                developer.setPosition(position);
            }
            if (activeStr != null) {
                developer.setActive(Boolean.parseBoolean(activeStr));
            }
            if (lockedStr != null) {
                developer.setLocked(Boolean.parseBoolean(lockedStr));
            }
            
            if (developerService.updateDeveloper(developer)) {
                response.setStatus(HttpServletResponse.SC_OK);
                out.print(new JSONObject()
                    .put("success", true)
                    .put("message", "Developer updated successfully")
                    .toString());
            } else {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                out.print(new JSONObject()
                    .put("success", false)
                    .put("message", "Failed to update developer")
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
        
        // Check authorization - only admin can delete developers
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
                    .put("message", "Developer ID is required")
                    .toString());
                return;
            }
            
            long id = Long.parseLong(idParam);
            
            if (developerService.deleteDeveloper(id)) {
                response.setStatus(HttpServletResponse.SC_OK);
                out.print(new JSONObject()
                    .put("success", true)
                    .put("message", "Developer deleted successfully")
                    .toString());
            } else {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                out.print(new JSONObject()
                    .put("success", false)
                    .put("message", "Failed to delete developer")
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

    private JSONObject developerToJSON(Developer developer) {
        return new JSONObject()
            .put("id", developer.getId())
            .put("username", developer.getUsername())
            .put("fullName", developer.getFullName())
            .put("email", developer.getEmail())
            .put("phoneNumber", developer.getPhoneNumber())
            .put("position", developer.getPosition())
            .put("active", developer.isActive())
            .put("locked", developer.isLocked())
            .put("createdAt", developer.getCreatedAt())
            .put("lastLoginAt", developer.getLastLoginAt());
    }

    private boolean isAdmin(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session != null && "ADMIN".equals(session.getAttribute("userRole"));
    }
}
