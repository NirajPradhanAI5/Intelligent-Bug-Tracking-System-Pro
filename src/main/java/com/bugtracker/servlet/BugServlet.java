package com.bugtracker.servlet;

import com.bugtracker.model.Bug;
import com.bugtracker.service.BugService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

@WebServlet("/api/bug")
public class BugServlet extends HttpServlet {
    private BugService bugService = new BugService();
    private DateTimeFormatter dtf = DateTimeFormatter.ISO_DATE_TIME;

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
            String action = request.getParameter("action");
            String statusFilter = request.getParameter("status");
            String severityFilter = request.getParameter("severity");
            String assigneeIdParam = request.getParameter("assigneeId");
            String moduleIdParam = request.getParameter("moduleId");
            String sortBy = request.getParameter("sortBy"); // "id" or "severity"
            String sortOrder = request.getParameter("sortOrder"); // "asc" or "desc"
            String searchById = request.getParameter("searchById"); // For binary search
            
            if (idParam != null) {
                // Get bug by ID
                long id = Long.parseLong(idParam);
                Bug bug = bugService.getBugById(id);
                
                if (bug != null) {
                    response.setStatus(HttpServletResponse.SC_OK);
                    out.print(new JSONObject()
                        .put("success", true)
                        .put("data", bugToJSON(bug))
                        .toString());
                } else {
                    response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    out.print(new JSONObject()
                        .put("success", false)
                        .put("message", "Bug not found")
                        .toString());
                }
            } else if ("binarySearch".equals(action) && searchById != null) {
                // DSA: Binary Search
                long targetId = Long.parseLong(searchById);
                List<Bug> bugs = bugService.getAllBugs();
                Bug foundBug = bugService.searchBugById(bugs, targetId);
                
                if (foundBug != null) {
                    response.setStatus(HttpServletResponse.SC_OK);
                    out.print(new JSONObject()
                        .put("success", true)
                        .put("message", "Bug found using binary search")
                        .put("data", bugToJSON(foundBug))
                        .toString());
                } else {
                    response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    out.print(new JSONObject()
                        .put("success", false)
                        .put("message", "Bug not found")
                        .toString());
                }
            } else {
                // Get bugs with filters and sorting
                List<Bug> bugs = getAllBugsWithFilters(statusFilter, severityFilter, assigneeIdParam, moduleIdParam);
                
                // DSA: Apply sorting if requested
                if (sortBy != null && !sortBy.isEmpty()) {
                    boolean ascending = !"desc".equalsIgnoreCase(sortOrder);
                    if ("severity".equals(sortBy)) {
                        bugs = bugService.sortBugsBySeverity(bugs, ascending);
                    } else if ("id".equals(sortBy)) {
                        bugs = bugService.sortBugsById(bugs, ascending);
                    }
                }
                
                JSONArray jsonArray = new JSONArray();
                for (Bug bug : bugs) {
                    jsonArray.put(bugToJSON(bug));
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
        if (!isAuthenticated(request)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            out.print(new JSONObject().put("success", false).put("message", "Unauthorized").toString());
            return;
        }
        
        try {
            String title = request.getParameter("title");
            String description = request.getParameter("description");
            String reporterIdParam = request.getParameter("reporterId");
            String moduleIdParam = request.getParameter("moduleId");
            String assigneeIdParam = request.getParameter("assigneeId");
            String dueDateParam = request.getParameter("dueDate");
            
            if (title == null || title.isEmpty() || reporterIdParam == null || moduleIdParam == null) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print(new JSONObject()
                    .put("success", false)
                    .put("message", "Missing required fields")
                    .toString());
                return;
            }
            
            long reporterId = Long.parseLong(reporterIdParam);
            long moduleId = Long.parseLong(moduleIdParam);
            
            Bug bug = new Bug(title, description, reporterId, moduleId);
            
            if (assigneeIdParam != null && !assigneeIdParam.isEmpty()) {
                bug.setAssigneeId(Long.parseLong(assigneeIdParam));
            }
            
            if (dueDateParam != null && !dueDateParam.isEmpty()) {
                bug.setDueDate(LocalDateTime.parse(dueDateParam, dtf));
            }
            
            long bugId = bugService.createBug(bug);
            
            if (bugId > 0) {
                response.setStatus(HttpServletResponse.SC_CREATED);
                out.print(new JSONObject()
                    .put("success", true)
                    .put("message", "Bug created successfully")
                    .put("bugId", bugId)
                    .toString());
            } else {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                out.print(new JSONObject()
                    .put("success", false)
                    .put("message", "Failed to create bug")
                    .toString());
            }
        } catch (NumberFormatException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print(new JSONObject()
                .put("success", false)
                .put("message", "Invalid parameter format")
                .toString());
        } catch (IllegalArgumentException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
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
        if (!isAuthenticated(request)) {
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
                    .put("message", "Bug ID is required")
                    .toString());
                return;
            }
            
            long id = Long.parseLong(idParam);
            Bug bug = bugService.getBugById(id);
            
            if (bug == null) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                out.print(new JSONObject()
                    .put("success", false)
                    .put("message", "Bug not found")
                    .toString());
                return;
            }
            
            // Update fields
            String title = request.getParameter("title");
            String description = request.getParameter("description");
            String status = request.getParameter("status");
            String severity = request.getParameter("severity");
            String assigneeIdParam = request.getParameter("assigneeId");
            String dueDateParam = request.getParameter("dueDate");
            
            if (title != null && !title.isEmpty()) {
                bug.setTitle(title);
            }
            if (description != null) {
                bug.setDescription(description);
            }
            if (status != null && !status.isEmpty()) {
                bug.setStatus(status);
            }
            if (severity != null && !severity.isEmpty()) {
                bug.setSeverity(severity);
            }
            if (assigneeIdParam != null && !assigneeIdParam.isEmpty()) {
                bug.setAssigneeId(Long.parseLong(assigneeIdParam));
            }
            if (dueDateParam != null && !dueDateParam.isEmpty()) {
                bug.setDueDate(LocalDateTime.parse(dueDateParam, dtf));
            }
            
            if (bugService.updateBug(bug)) {
                response.setStatus(HttpServletResponse.SC_OK);
                out.print(new JSONObject()
                    .put("success", true)
                    .put("message", "Bug updated successfully")
                    .toString());
            } else {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                out.print(new JSONObject()
                    .put("success", false)
                    .put("message", "Failed to update bug")
                    .toString());
            }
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
        
        // Check authorization - only admin can delete bugs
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
                    .put("message", "Bug ID is required")
                    .toString());
                return;
            }
            
            long id = Long.parseLong(idParam);
            
            if (bugService.deleteBug(id)) {
                response.setStatus(HttpServletResponse.SC_OK);
                out.print(new JSONObject()
                    .put("success", true)
                    .put("message", "Bug deleted successfully")
                    .toString());
            } else {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                out.print(new JSONObject()
                    .put("success", false)
                    .put("message", "Failed to delete bug")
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

    private List<Bug> getAllBugsWithFilters(String statusFilter, String severityFilter, 
                                           String assigneeIdParam, String moduleIdParam) throws Exception {
        List<Bug> bugs;
        
        if (statusFilter != null && !statusFilter.isEmpty()) {
            bugs = bugService.getBugsByStatus(statusFilter);
        } else if (severityFilter != null && !severityFilter.isEmpty()) {
            bugs = bugService.getBugsBySeverity(severityFilter);
        } else if (assigneeIdParam != null && !assigneeIdParam.isEmpty()) {
            long assigneeId = Long.parseLong(assigneeIdParam);
            bugs = bugService.getBugsByAssignee(assigneeId);
        } else if (moduleIdParam != null && !moduleIdParam.isEmpty()) {
            long moduleId = Long.parseLong(moduleIdParam);
            bugs = bugService.getBugsByModule(moduleId);
        } else {
            bugs = bugService.getAllBugs();
        }
        
        return bugs;
    }

    private JSONObject bugToJSON(Bug bug) {
        return new JSONObject()
            .put("id", bug.getId())
            .put("title", bug.getTitle())
            .put("description", bug.getDescription())
            .put("status", bug.getStatus())
            .put("severity", bug.getSeverity())
            .put("priority", bug.getPriority())
            .put("reporterId", bug.getReporterId())
            .put("assigneeId", bug.getAssigneeId())
            .put("moduleId", bug.getModuleId())
            .put("coreModule", bug.isCoreModule())
            .put("reopenCount", bug.getReopenCount())
            .put("createdAt", bug.getCreatedAt())
            .put("updatedAt", bug.getUpdatedAt())
            .put("dueDate", bug.getDueDate());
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
