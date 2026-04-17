<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%
    // Check if user is logged in
    String userRole = (String) session.getAttribute("userRole");
    
    if (userRole == null) {
        // Not logged in, redirect to login page
        response.sendRedirect("jsp/login.jsp");
    } else if ("ADMIN".equals(userRole)) {
        // Admin user, redirect to admin dashboard
        response.sendRedirect("jsp/dashboard-admin.jsp");
    } else if ("DEVELOPER".equals(userRole)) {
        // Developer user, redirect to developer dashboard
        response.sendRedirect("jsp/dashboard-dev.jsp");
    }
%>
