package com.bugtracker.servlet;

import com.bugtracker.model.Module;
import com.bugtracker.service.ModuleService;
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

@WebServlet("/api/module")
public class ModuleServlet extends HttpServlet {
    private ModuleService moduleService = new ModuleService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        
        // Check authorization
        if (!isAuthenticated(request)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            out.print(new JSONObject().put("success", false).put("message", "Unauthorized").toString());
            return;
        }
        
        try {
            String idParam = request.getParameter("id");
            
            if (idParam != null) {
                // Get module by ID
                long id = Long.parseLong(idParam);
                Module module = moduleService.getModuleById(id);
                
                if (module != null) {
                    response.setStatus(HttpServletResponse.SC_OK);
                    out.print(new JSONObject()
                        .put("success", true)
                        .put("data", moduleToJSON(module))
                        .toString());
                } else {
                    response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    out.print(new JSONObject()
                        .put("success", false)
                        .put("message", "Module not found")
                        .toString());
                }
            } else {
                // Get all modules
                List<Module> modules = moduleService.getAllModules();
                JSONArray jsonArray = new JSONArray();
                for (Module module : modules) {
                    jsonArray.put(moduleToJSON(module));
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
        
        // Check authorization - only admin can create modules
        if (!isAdmin(request)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            out.print(new JSONObject().put("success", false).put("message", "Unauthorized").toString());
            return;
        }
        
        try {
            String name = request.getParameter("name");
            String description = request.getParameter("description");
            String owner = request.getParameter("owner");
            String coreModuleStr = request.getParameter("coreModule");
            String criticalityLevel = request.getParameter("criticalityLevel");
            
            if (name == null || name.isEmpty()) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print(new JSONObject()
                    .put("success", false)
                    .put("message", "Module name is required")
                    .toString());
                return;
            }
            
            Module module = new Module(name, description, owner);
            if (coreModuleStr != null) {
                module.setCoreModule(Boolean.parseBoolean(coreModuleStr));
            }
            if (criticalityLevel != null && !criticalityLevel.isEmpty()) {
                module.setCriticalityLevel(criticalityLevel);
            }
            
            if (moduleService.createModule(module)) {
                response.setStatus(HttpServletResponse.SC_CREATED);
                out.print(new JSONObject()
                    .put("success", true)
                    .put("message", "Module created successfully")
                    .toString());
            } else {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                out.print(new JSONObject()
                    .put("success", false)
                    .put("message", "Failed to create module")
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
        
        // Check authorization - only admin can update modules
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
                    .put("message", "Module ID is required")
                    .toString());
                return;
            }
            
            long id = Long.parseLong(idParam);
            Module module = moduleService.getModuleById(id);
            
            if (module == null) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                out.print(new JSONObject()
                    .put("success", false)
                    .put("message", "Module not found")
                    .toString());
                return;
            }
            
            // Update fields
            String description = request.getParameter("description");
            String owner = request.getParameter("owner");
            String coreModuleStr = request.getParameter("coreModule");
            String criticalityLevel = request.getParameter("criticalityLevel");
            
            if (description != null) {
                module.setDescription(description);
            }
            if (owner != null) {
                module.setOwner(owner);
            }
            if (coreModuleStr != null) {
                module.setCoreModule(Boolean.parseBoolean(coreModuleStr));
            }
            if (criticalityLevel != null && !criticalityLevel.isEmpty()) {
                module.setCriticalityLevel(criticalityLevel);
            }
            
            if (moduleService.updateModule(module)) {
                response.setStatus(HttpServletResponse.SC_OK);
                out.print(new JSONObject()
                    .put("success", true)
                    .put("message", "Module updated successfully")
                    .toString());
            } else {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                out.print(new JSONObject()
                    .put("success", false)
                    .put("message", "Failed to update module")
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
        
        // Check authorization - only admin can delete modules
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
                    .put("message", "Module ID is required")
                    .toString());
                return;
            }
            
            long id = Long.parseLong(idParam);
            
            if (moduleService.deleteModule(id)) {
                response.setStatus(HttpServletResponse.SC_OK);
                out.print(new JSONObject()
                    .put("success", true)
                    .put("message", "Module deleted successfully")
                    .toString());
            } else {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                out.print(new JSONObject()
                    .put("success", false)
                    .put("message", "Failed to delete module")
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

    private JSONObject moduleToJSON(Module module) {
        return new JSONObject()
            .put("id", module.getId())
            .put("name", module.getName())
            .put("description", module.getDescription())
            .put("owner", module.getOwner())
            .put("coreModule", module.isCoreModule())
            .put("criticalityLevel", module.getCriticalityLevel())
            .put("createdAt", module.getCreatedAt())
            .put("updatedAt", module.getUpdatedAt());
    }

    private boolean isAuthenticated(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session != null && session.getAttribute("userId") != null;
    }

    private boolean isAdmin(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session != null && "ADMIN".equals(session.getAttribute("userRole"));
    }
}
