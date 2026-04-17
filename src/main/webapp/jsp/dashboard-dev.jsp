<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%
    // Check if user is logged in and is developer
    if (session.getAttribute("userRole") == null || !session.getAttribute("userRole").equals("DEVELOPER")) {
        response.sendRedirect("/bugtracer/jsp/login.jsp");
        return;
    }
    
    String username = (String) session.getAttribute("username");
    String fullName = (String) session.getAttribute("fullName");
    Long userId = (Long) session.getAttribute("userId");
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Developer Dashboard - Bug Tracker</title>
    <style>
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
        }
        
        body {
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
            background: #f5f5f5;
        }
        
        .navbar {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
            padding: 1rem 2rem;
            display: flex;
            justify-content: space-between;
            align-items: center;
            box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
        }
        
        .navbar h1 {
            font-size: 24px;
        }
        
        .navbar-right {
            display: flex;
            gap: 20px;
            align-items: center;
        }
        
        .user-info {
            text-align: right;
        }
        
        .user-info .role {
            font-size: 12px;
            opacity: 0.9;
        }
        
        .logout-btn {
            background: white;
            color: #667eea;
            border: none;
            padding: 8px 16px;
            border-radius: 5px;
            cursor: pointer;
            font-weight: 600;
            font-size: 14px;
        }
        
        .container {
            max-width: 1200px;
            margin: 0 auto;
            padding: 20px;
        }
        
        .dashboard-grid {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
            gap: 20px;
            margin-bottom: 30px;
        }
        
        .card {
            background: white;
            border-radius: 8px;
            padding: 20px;
            box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
        }
        
        .card h2 {
            color: #333;
            margin-bottom: 15px;
            font-size: 18px;
        }
        
        .card p {
            color: #666;
            margin-bottom: 10px;
            font-size: 14px;
        }
        
        .btn-group {
            display: flex;
            gap: 10px;
            margin-top: 15px;
        }
        
        .btn {
            flex: 1;
            padding: 10px;
            border: none;
            border-radius: 5px;
            cursor: pointer;
            font-weight: 600;
            font-size: 14px;
            transition: transform 0.2s;
        }
        
        .btn:hover {
            transform: translateY(-2px);
        }
        
        .btn-primary {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
        }
        
        .btn-secondary {
            background: #f0f0f0;
            color: #333;
        }
        
        .btn-small {
            padding: 5px 10px;
            font-size: 12px;
            flex: none;
        }
        
        .section {
            background: white;
            border-radius: 8px;
            padding: 20px;
            margin-bottom: 20px;
            box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
        }
        
        .section h2 {
            color: #333;
            margin-bottom: 20px;
            font-size: 20px;
            border-bottom: 2px solid #667eea;
            padding-bottom: 10px;
        }
        
        table {
            width: 100%;
            border-collapse: collapse;
            margin-top: 15px;
        }
        
        table th {
            background: #f0f0f0;
            padding: 12px;
            text-align: left;
            font-weight: 600;
            color: #333;
            border-bottom: 2px solid #ddd;
        }
        
        table td {
            padding: 12px;
            border-bottom: 1px solid #eee;
        }
        
        table tr:hover {
            background: #f9f9f9;
        }
        
        .status-badge {
            display: inline-block;
            padding: 4px 8px;
            border-radius: 4px;
            font-size: 12px;
            font-weight: 600;
        }
        
        .status-open {
            background: #fee;
            color: #c33;
        }
        
        .status-in-progress {
            background: #eff;
            color: #3cc;
        }
        
        .status-closed {
            background: #efe;
            color: #3c3;
        }
        
        .severity-low {
            color: #3c3;
        }
        
        .severity-medium {
            color: #ff9900;
        }
        
        .severity-high {
            color: #c33;
        }
        
        .severity-critical {
            color: #900;
            font-weight: bold;
        }
        
        .modal {
            display: none;
            position: fixed;
            top: 0;
            left: 0;
            width: 100%;
            height: 100%;
            background: rgba(0, 0, 0, 0.5);
            z-index: 1000;
            justify-content: center;
            align-items: center;
        }
        
        .modal.show {
            display: flex;
        }
        
        .modal-content {
            background: white;
            border-radius: 8px;
            padding: 30px;
            max-width: 500px;
            width: 90%;
            box-shadow: 0 5px 30px rgba(0, 0, 0, 0.3);
            max-height: 90vh;
            overflow-y: auto;
        }
        
        .modal-header {
            margin-bottom: 20px;
        }
        
        .modal-header h2 {
            color: #333;
            font-size: 20px;
        }
        
        .form-group {
            margin-bottom: 15px;
        }
        
        .form-group label {
            display: block;
            margin-bottom: 5px;
            color: #333;
            font-weight: 600;
            font-size: 14px;
        }
        
        .form-group input,
        .form-group select,
        .form-group textarea {
            width: 100%;
            padding: 10px;
            border: 1px solid #ddd;
            border-radius: 5px;
            font-size: 14px;
            font-family: inherit;
        }
        
        .form-group textarea {
            resize: vertical;
            min-height: 100px;
        }
        
        .modal-footer {
            margin-top: 20px;
            display: flex;
            gap: 10px;
        }
        
        .modal-footer button {
            flex: 1;
            padding: 10px;
            border: none;
            border-radius: 5px;
            cursor: pointer;
            font-weight: 600;
        }
        
        .close-modal {
            background: #f0f0f0;
            color: #333;
        }
        
        .submit-modal {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
        }
        
        .filter-controls {
            display: flex;
            gap: 10px;
            margin-bottom: 15px;
            flex-wrap: wrap;
        }
        
        .filter-controls select {
            padding: 8px 12px;
            border: 1px solid #ddd;
            border-radius: 5px;
            font-size: 14px;
        }

        .message {
            padding: 12px;
            border-radius: 5px;
            margin-bottom: 15px;
            display: none;
        }
        
        .message.show {
            display: block;
        }
        
        .message.success {
            background: #efe;
            color: #3c3;
            border: 1px solid #cfc;
        }
        
        .message.error {
            background: #fee;
            color: #c33;
            border: 1px solid #fcc;
        }
        
        .stats-grid {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(120px, 1fr));
            gap: 10px;
            margin-top: 15px;
        }
        
        .stat-box {
            background: #f9f9f9;
            padding: 15px;
            border-radius: 5px;
            text-align: center;
        }
        
        .stat-box .number {
            font-size: 24px;
            font-weight: bold;
            color: #667eea;
        }
        
        .stat-box .label {
            font-size: 12px;
            color: #666;
            margin-top: 5px;
        }
    </style>
</head>
<body>
    <div class="navbar">
        <h1>🐛 Bug Tracker - Developer Dashboard</h1>
        <div class="navbar-right">
            <div class="user-info">
                <div><%= fullName %></div>
                <div class="role">Developer</div>
            </div>
            <button class="logout-btn" onclick="logout()">Logout</button>
        </div>
    </div>

    <div class="container">
        <div class="dashboard-grid">
            <div class="card">
                <h2>🐞 My Bugs</h2>
                <p>View bugs assigned to you</p>
                <div class="btn-group">
                    <button class="btn btn-primary" onclick="loadMyBugs()">View All</button>
                </div>
            </div>
            
            <div class="card">
                <h2>📊 Statistics</h2>
                <p>Quick overview of your workload</p>
                <button class="btn btn-secondary" style="margin-top: 15px;" onclick="loadStatistics()">Load Stats</button>
            </div>
            
            <div class="card">
                <h2>🔍 Tools</h2>
                <p>Search and sort bugs</p>
                <div class="btn-group">
                    <button class="btn btn-primary" onclick="showSearchModal()">Search</button>
                    <button class="btn btn-primary" onclick="showSortModal()">Sort</button>
                </div>
            </div>
        </div>

        <div id="contentArea"></div>
    </div>

    <!-- Update Bug Modal -->
    <div id="updateBugModal" class="modal">
        <div class="modal-content">
            <div class="modal-header">
                <h2>Update Bug Status</h2>
            </div>
            <form id="updateBugForm">
                <div class="form-group">
                    <label>Bug ID</label>
                    <input type="text" id="bugId" readonly>
                </div>
                <div class="form-group">
                    <label>Current Status</label>
                    <input type="text" id="bugCurrentStatus" readonly>
                </div>
                <div class="form-group">
                    <label>New Status</label>
                    <select id="newStatus" required>
                        <option value="">-- Select Status --</option>
                        <option value="OPEN">Open</option>
                        <option value="IN_PROGRESS">In Progress</option>
                        <option value="CLOSED">Closed</option>
                    </select>
                </div>
                <div class="modal-footer">
                    <button type="button" class="close-modal" onclick="closeUpdateBugModal()">Cancel</button>
                    <button type="submit" class="submit-modal">Update Status</button>
                </div>
            </form>
        </div>
    </div>

    <!-- Search Modal -->
    <div id="searchModal" class="modal">
        <div class="modal-content">
            <div class="modal-header">
                <h2>Search Bug (Binary Search)</h2>
            </div>
            <form id="searchForm">
                <div class="form-group">
                    <label>Bug ID</label>
                    <input type="number" id="searchBugId" required>
                </div>
                <div class="modal-footer">
                    <button type="button" class="close-modal" onclick="closeSearchModal()">Cancel</button>
                    <button type="submit" class="submit-modal">Search</button>
                </div>
            </form>
        </div>
    </div>

    <!-- Sort Modal -->
    <div id="sortModal" class="modal">
        <div class="modal-content">
            <div class="modal-header">
                <h2>Sort Bugs (Bubble Sort)</h2>
            </div>
            <form id="sortForm">
                <div class="form-group">
                    <label>Sort By</label>
                    <select id="sortByField" required>
                        <option value="">-- Select Field --</option>
                        <option value="id">Bug ID</option>
                        <option value="severity">Severity</option>
                    </select>
                </div>
                <div class="form-group">
                    <label>Order</label>
                    <select id="sortOrder" required>
                        <option value="asc">Ascending</option>
                        <option value="desc">Descending</option>
                    </select>
                </div>
                <div class="modal-footer">
                    <button type="button" class="close-modal" onclick="closeSortModal()">Cancel</button>
                    <button type="submit" class="submit-modal">Sort</button>
                </div>
            </form>
        </div>
    </div>

    <script>
        const developerId = <%= userId %>;
        
        function showMessage(message, type = 'success') {
            const container = document.getElementById('contentArea');
            const messageDiv = document.createElement('div');
            messageDiv.className = `message ${type} show`;
            messageDiv.textContent = message;
            container.insertBefore(messageDiv, container.firstChild);
            setTimeout(() => messageDiv.remove(), 5000);
        }

        function logout() {
            fetch('/bugtracer/api/logout', { method: 'POST' })
                .then(() => { window.location.href = '/bugtracer/jsp/login.jsp'; });
        }

        // Load my bugs assigned to current developer
        function loadMyBugs() {
            fetch(`/bugtracer/api/bug?assigneeId=${developerId}`)
                .then(r => r.json())
                .then(data => {
                    let html = '<div class="section"><h2>My Assigned Bugs</h2>';
                    html += '<div class="filter-controls" style="margin-bottom: 15px;">';
                    html += '<select onchange="filterMyBugsByStatus(this.value)"><option value="">All Status</option><option value="OPEN">Open</option><option value="IN_PROGRESS">In Progress</option><option value="CLOSED">Closed</option></select>';
                    html += '<select onchange="filterMyBugsBySeverity(this.value)"><option value="">All Severity</option><option value="LOW">Low</option><option value="MEDIUM">Medium</option><option value="HIGH">High</option><option value="CRITICAL">Critical</option></select>';
                    html += '</div>';
                    
                    if (data.data && data.data.length > 0) {
                        html += '<table><thead><tr><th>ID</th><th>Title</th><th>Status</th><th>Severity</th><th>Priority</th><th>Due Date</th><th>Actions</th></tr></thead><tbody>';
                        data.data.forEach(bug => {
                            const statusClass = bug.status === 'OPEN' ? 'status-open' : bug.status === 'IN_PROGRESS' ? 'status-in-progress' : 'status-closed';
                            const severityClass = 'severity-' + bug.severity.toLowerCase();
                            const dueDate = bug.dueDate ? new Date(bug.dueDate).toLocaleDateString() : '-';
                            html += `<tr>
                                <td>${bug.id}</td>
                                <td><strong>${bug.title}</strong></td>
                                <td><span class="status-badge ${statusClass}">${bug.status}</span></td>
                                <td><span class="${severityClass}">${bug.severity}</span></td>
                                <td>${bug.priority}</td>
                                <td>${dueDate}</td>
                                <td>
                                    <button class="btn btn-secondary btn-small" onclick="openUpdateBugModal(${bug.id}, '${bug.status}')">Update</button>
                                    <button class="btn btn-secondary btn-small" onclick="viewBugDetails(${bug.id})" style="background: #e3f2fd;">Details</button>
                                </td>
                            </tr>`;
                        });
                        html += '</tbody></table>';
                    } else {
                        html += '<p style="padding: 20px; text-align: center; color: #999;">No bugs assigned to you</p>';
                    }
                    html += '</div>';
                    document.getElementById('contentArea').innerHTML = html;
                });
        }

        function filterMyBugsByStatus(status) {
            if (!status) {
                loadMyBugs();
                return;
            }
            fetch(`/bugtracer/api/bug?assigneeId=${developerId}&status=${status}`)
                .then(r => r.json())
                .then(data => {
                    let html = `<div class="section"><h2>My Bugs (${status})</h2><button class="btn btn-primary" style="margin-bottom: 15px;" onclick="loadMyBugs()">Back to All</button>`;
                    if (data.data && data.data.length > 0) {
                        html += '<table><thead><tr><th>ID</th><th>Title</th><th>Severity</th><th>Priority</th><th>Due Date</th><th>Actions</th></tr></thead><tbody>';
                        data.data.forEach(bug => {
                            const severityClass = 'severity-' + bug.severity.toLowerCase();
                            const dueDate = bug.dueDate ? new Date(bug.dueDate).toLocaleDateString() : '-';
                            html += `<tr>
                                <td>${bug.id}</td>
                                <td>${bug.title}</td>
                                <td><span class="${severityClass}">${bug.severity}</span></td>
                                <td>${bug.priority}</td>
                                <td>${dueDate}</td>
                                <td><button class="btn btn-secondary btn-small" onclick="openUpdateBugModal(${bug.id}, '${bug.status}')">Update</button></td>
                            </tr>`;
                        });
                        html += '</tbody></table>';
                    } else {
                        html += '<p>No bugs with this status</p>';
                    }
                    html += '</div>';
                    document.getElementById('contentArea').innerHTML = html;
                });
        }

        function filterMyBugsBySeverity(severity) {
            if (!severity) {
                loadMyBugs();
                return;
            }
            fetch(`/bugtracer/api/bug?assigneeId=${developerId}&severity=${severity}`)
                .then(r => r.json())
                .then(data => {
                    let html = `<div class="section"><h2>My Bugs (${severity})</h2><button class="btn btn-primary" style="margin-bottom: 15px;" onclick="loadMyBugs()">Back to All</button>`;
                    if (data.data && data.data.length > 0) {
                        html += '<table><thead><tr><th>ID</th><th>Title</th><th>Status</th><th>Priority</th><th>Due Date</th><th>Actions</th></tr></thead><tbody>';
                        data.data.forEach(bug => {
                            const statusClass = bug.status === 'OPEN' ? 'status-open' : bug.status === 'IN_PROGRESS' ? 'status-in-progress' : 'status-closed';
                            const dueDate = bug.dueDate ? new Date(bug.dueDate).toLocaleDateString() : '-';
                            html += `<tr>
                                <td>${bug.id}</td>
                                <td>${bug.title}</td>
                                <td><span class="status-badge ${statusClass}">${bug.status}</span></td>
                                <td>${bug.priority}</td>
                                <td>${dueDate}</td>
                                <td><button class="btn btn-secondary btn-small" onclick="openUpdateBugModal(${bug.id}, '${bug.status}')">Update</button></td>
                            </tr>`;
                        });
                        html += '</tbody></table>';
                    } else {
                        html += '<p>No bugs with this severity</p>';
                    }
                    html += '</div>';
                    document.getElementById('contentArea').innerHTML = html;
                });
        }

        // View bug details
        function viewBugDetails(bugId) {
            fetch(`/bugtracer/api/bug?id=${bugId}`)
                .then(r => r.json())
                .then(result => {
                    if (result.data) {
                        const bug = result.data;
                        const createdDate = new Date(bug.createdAt).toLocaleString();
                        const updatedDate = new Date(bug.updatedAt).toLocaleString();
                        const dueDate = bug.dueDate ? new Date(bug.dueDate).toLocaleString() : '-';
                        
                        let html = '<div class="section"><h2>Bug Details</h2>';
                        html += '<button class="btn btn-primary" style="margin-bottom: 15px;" onclick="loadMyBugs()">Back</button>';
                        html += '<div style="background: #f9f9f9; padding: 15px; border-radius: 5px;">';
                        html += `<p><strong>ID:</strong> ${bug.id}</p>`;
                        html += `<p><strong>Title:</strong> ${bug.title}</p>`;
                        html += `<p><strong>Description:</strong> ${bug.description || 'N/A'}</p>`;
                        html += `<p><strong>Status:</strong> <span class="status-badge status-${bug.status.toLowerCase()}">${bug.status}</span></p>`;
                        html += `<p><strong>Severity:</strong> <span class="severity-${bug.severity.toLowerCase()}">${bug.severity}</span></p>`;
                        html += `<p><strong>Priority:</strong> ${bug.priority}</p>`;
                        html += `<p><strong>Module ID:</strong> ${bug.moduleId || 'N/A'}</p>`;
                        html += `<p><strong>Reopen Count:</strong> ${bug.reopenCount}</p>`;
                        html += `<p><strong>Due Date:</strong> ${dueDate}</p>`;
                        html += `<p><strong>Created:</strong> ${createdDate}</p>`;
                        html += `<p><strong>Updated:</strong> ${updatedDate}</p>`;
                        html += '</div></div>';
                        document.getElementById('contentArea').innerHTML = html;
                    }
                });
        }

        // Open update bug modal
        function openUpdateBugModal(bugId, currentStatus) {
            document.getElementById('bugId').value = bugId;
            document.getElementById('bugCurrentStatus').value = currentStatus;
            document.getElementById('newStatus').value = '';
            document.getElementById('updateBugModal').classList.add('show');
        }

        function closeUpdateBugModal() {
            document.getElementById('updateBugModal').classList.remove('show');
        }

        // Handle update bug form
        document.getElementById('updateBugForm').addEventListener('submit', function(e) {
            e.preventDefault();
            const bugId = document.getElementById('bugId').value;
            const newStatus = document.getElementById('newStatus').value;
            
            const formData = new FormData();
            formData.append('id', bugId);
            formData.append('status', newStatus);
            
            fetch('/bugtracer/api/bug', {
                method: 'PUT',
                body: formData
            }).then(r => r.json()).then(data => {
                if (data.success) {
                    showMessage('Bug status updated successfully', 'success');
                    closeUpdateBugModal();
                    loadMyBugs();
                } else {
                    showMessage(data.message || 'Error updating bug', 'error');
                }
            }).catch(err => {
                showMessage('Error updating bug', 'error');
            });
        });

        // Load statistics
        function loadStatistics() {
            fetch(`/bugtracer/api/bug?assigneeId=${developerId}`)
                .then(r => r.json())
                .then(data => {
                    if (data.data) {
                        const bugs = data.data;
                        const openCount = bugs.filter(b => b.status === 'OPEN').length;
                        const inProgressCount = bugs.filter(b => b.status === 'IN_PROGRESS').length;
                        const closedCount = bugs.filter(b => b.status === 'CLOSED').length;
                        const criticalCount = bugs.filter(b => b.severity === 'CRITICAL').length;
                        
                        let html = '<div class="section"><h2>Statistics</h2>';
                        html += '<div class="stats-grid">';
                        html += `<div class="stat-box"><div class="number">${bugs.length}</div><div class="label">Total Bugs</div></div>`;
                        html += `<div class="stat-box"><div class="number" style="color: #c33;">${openCount}</div><div class="label">Open</div></div>`;
                        html += `<div class="stat-box"><div class="number" style="color: #ff9900;">${inProgressCount}</div><div class="label">In Progress</div></div>`;
                        html += `<div class="stat-box"><div class="number" style="color: #3c3;">${closedCount}</div><div class="label">Closed</div></div>`;
                        html += `<div class="stat-box"><div class="number" style="color: #900;">${criticalCount}</div><div class="label">Critical</div></div>`;
                        html += '</div></div>';
                        document.getElementById('contentArea').innerHTML = html;
                    }
                });
        }

        // Search Modal
        function showSearchModal() {
            document.getElementById('searchModal').classList.add('show');
        }

        function closeSearchModal() {
            document.getElementById('searchModal').classList.remove('show');
        }

        document.getElementById('searchForm').addEventListener('submit', function(e) {
            e.preventDefault();
            const searchId = document.getElementById('searchBugId').value;
            
            fetch(`/bugtracer/api/bug?action=binarySearch&searchById=${searchId}`)
                .then(r => r.json())
                .then(result => {
                    if (result.data) {
                        const bug = result.data;
                        let html = '<div class="section"><h2>Search Result (Binary Search)</h2>';
                        html += '<button class="btn btn-primary" style="margin-bottom: 15px;" onclick="loadMyBugs()">Back</button>';
                        html += '<div style="background: #f0f8ff; padding: 15px; border-radius: 5px; border-left: 4px solid #667eea;">';
                        html += `<h3 style="margin-bottom: 10px;">Found: Bug #${bug.id}</h3>`;
                        html += `<p><strong>Title:</strong> ${bug.title}</p>`;
                        html += `<p><strong>Status:</strong> <span class="status-badge status-${bug.status.toLowerCase()}">${bug.status}</span></p>`;
                        html += `<p><strong>Severity:</strong> <span class="severity-${bug.severity.toLowerCase()}">${bug.severity}</span></p>`;
                        html += `<p><strong>Priority:</strong> ${bug.priority}</p>`;
                        html += `<button class="btn btn-secondary btn-small" onclick="openUpdateBugModal(${bug.id}, '${bug.status}')" style="margin-top: 10px;">Update Status</button>`;
                        html += '</div></div>';
                        document.getElementById('contentArea').innerHTML = html;
                    } else {
                        showMessage('Bug not found', 'error');
                    }
                    closeSearchModal();
                });
        });

        // Sort Modal
        function showSortModal() {
            document.getElementById('sortModal').classList.add('show');
        }

        function closeSortModal() {
            document.getElementById('sortModal').classList.remove('show');
        }

        document.getElementById('sortForm').addEventListener('submit', function(e) {
            e.preventDefault();
            const sortBy = document.getElementById('sortByField').value;
            const sortOrder = document.getElementById('sortOrder').value;
            
            fetch(`/bugtracer/api/bug?assigneeId=${developerId}&sortBy=${sortBy}&sortOrder=${sortOrder}`)
                .then(r => r.json())
                .then(data => {
                    if (data.data) {
                        let html = `<div class="section"><h2>Sorted Bugs (${sortBy}, ${sortOrder})</h2>`;
                        html += '<button class="btn btn-primary" style="margin-bottom: 15px;" onclick="loadMyBugs()">Back</button>';
                        html += '<table><thead><tr><th>ID</th><th>Title</th><th>Status</th><th>Severity</th><th>Priority</th><th>Due Date</th><th>Actions</th></tr></thead><tbody>';
                        
                        data.data.forEach(bug => {
                            const statusClass = bug.status === 'OPEN' ? 'status-open' : bug.status === 'IN_PROGRESS' ? 'status-in-progress' : 'status-closed';
                            const severityClass = 'severity-' + bug.severity.toLowerCase();
                            const dueDate = bug.dueDate ? new Date(bug.dueDate).toLocaleDateString() : '-';
                            html += `<tr>
                                <td>${bug.id}</td>
                                <td>${bug.title}</td>
                                <td><span class="status-badge ${statusClass}">${bug.status}</span></td>
                                <td><span class="${severityClass}">${bug.severity}</span></td>
                                <td>${bug.priority}</td>
                                <td>${dueDate}</td>
                                <td><button class="btn btn-secondary btn-small" onclick="openUpdateBugModal(${bug.id}, '${bug.status}')">Update</button></td>
                            </tr>`;
                        });
                        
                        html += '</tbody></table></div>';
                        document.getElementById('contentArea').innerHTML = html;
                    } else {
                        showMessage('No bugs found', 'error');
                    }
                    closeSortModal();
                });
        });

        // Load initial data
        window.addEventListener('load', () => {
            loadMyBugs();
        });
    </script>
</body>
</html>
        }

        // Handle Update Bug Form
        document.getElementById('updateBugForm').addEventListener('submit', function(e) {
            e.preventDefault();
            
            const formData = new FormData();
            formData.append('id', currentBugId);
            formData.append('status', document.getElementById('newStatus').value);
            
            fetch('/bugtracer/api/bug', {
                method: 'PUT',
                body: formData
            }).then(r => r.json()).then(data => {
                if (data.success) {
                    alert('Bug updated successfully!');
                    closeUpdateBugModal();
                    loadMyBugs();
                } else {
                    alert('Error: ' + data.message);
                }
            });
        });

        // Handle Search Form
        document.getElementById('searchForm').addEventListener('submit', function(e) {
            e.preventDefault();
            
            const bugId = document.getElementById('searchBugId').value;
            
            fetch('/bugtracer/api/bug?action=binarySearch&searchById=' + bugId)
                .then(r => r.json())
                .then(data => {
                    closeSearchModal();
                    
                    let html = '<div class="section"><h2>Search Result</h2>';
                    if (data.success) {
                        const bug = data.data;
                        html += '<table><tr><th>ID</th><th>Title</th><th>Status</th><th>Severity</th><th>Priority</th><th>Created</th></tr>';
                        html += '<tr>';
                        html += '<td>' + bug.id + '</td>';
                        html += '<td>' + bug.title + '</td>';
                        html += '<td>' + bug.status + '</td>';
                        html += '<td>' + bug.severity + '</td>';
                        html += '<td>' + bug.priority + '</td>';
                        html += '<td>' + (bug.createdAt ? bug.createdAt.substring(0, 10) : '-') + '</td>';
                        html += '</tr></table>';
                    } else {
                        html += '<p>Bug not found</p>';
                    }
                    html += '</div>';
                    document.getElementById('contentArea').innerHTML = html;
                });
        });

        // Handle Sort Form
        document.getElementById('sortForm').addEventListener('submit', function(e) {
            e.preventDefault();
            
            const sortBy = document.getElementById('sortBy').value;
            const sortOrder = document.getElementById('sortOrder').value;
            
            fetch('/bugtracer/api/bug?sortBy=' + sortBy + '&sortOrder=' + sortOrder)
                .then(r => r.json())
                .then(data => {
                    closeSortModal();
                    
                    let html = '<div class="section"><h2>Sorted Bugs (by ' + sortBy + ', ' + sortOrder + ')</h2>';
                    
                    if (data.data && data.data.length > 0) {
                        html += '<table><tr><th>ID</th><th>Title</th><th>Status</th><th>Severity</th><th>Priority</th></tr>';
                        
                        data.data.forEach(bug => {
                            html += '<tr>';
                            html += '<td>' + bug.id + '</td>';
                            html += '<td>' + bug.title + '</td>';
                            html += '<td>' + bug.status + '</td>';
                            html += '<td>' + bug.severity + '</td>';
                            html += '<td>' + bug.priority + '</td>';
                            html += '</tr>';
                        });
                        
                        html += '</table>';
                    } else {
                        html += '<p>No bugs found</p>';
                    }
                    
                    html += '</div>';
                    document.getElementById('contentArea').innerHTML = html;
                });
        });

        // Load initial data
        window.addEventListener('load', function() {
            loadMyBugs();
        });
    </script>
</body>
</html>
