<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%
    // Check if user is logged in and is admin
    if (session.getAttribute("userRole") == null || !session.getAttribute("userRole").equals("ADMIN")) {
        response.sendRedirect("/bugtracer/jsp/login.jsp");
        return;
    }
    
    String username = (String) session.getAttribute("username");
    String fullName = (String) session.getAttribute("fullName");
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Admin Dashboard - Bug Tracker</title>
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
    </style>
</head>
<body>
    <div class="navbar">
        <h1>🐛 Bug Tracker - Admin Dashboard</h1>
        <div class="navbar-right">
            <div class="user-info">
                <div><%= fullName %></div>
                <div class="role">Admin</div>
            </div>
            <button class="logout-btn" onclick="logout()">Logout</button>
        </div>
    </div>

    <div class="container">
        <div class="dashboard-grid">
            <div class="card">
                <h2>👥 Manage Admins</h2>
                <p>Create, view, update, and delete admin accounts</p>
                <div class="btn-group">
                    <button class="btn btn-primary" onclick="openAdminModal()">Add Admin</button>
                    <button class="btn btn-secondary" onclick="loadAdmins()">View All</button>
                </div>
            </div>
            
            <div class="card">
                <h2>👨‍💻 Manage Developers</h2>
                <p>Create, view, update, and delete developer accounts</p>
                <div class="btn-group">
                    <button class="btn btn-primary" onclick="openDeveloperModal()">Add Developer</button>
                    <button class="btn btn-secondary" onclick="loadDevelopers()">View All</button>
                </div>
            </div>
            
            <div class="card">
                <h2>📦 Manage Modules</h2>
                <p>Create, view, update, and delete project modules</p>
                <div class="btn-group">
                    <button class="btn btn-primary" onclick="openModuleModal()">Add Module</button>
                    <button class="btn btn-secondary" onclick="loadModules()">View All</button>
                </div>
            </div>
            
            <div class="card">
                <h2>🐞 Manage Bugs</h2>
                <p>Create, view, update, and delete bug reports</p>
                <div class="btn-group">
                    <button class="btn btn-primary" onclick="openBugModal()">Add Bug</button>
                    <button class="btn btn-secondary" onclick="loadBugs()">View All</button>
                </div>
            </div>
        </div>

        <div id="contentArea"></div>
    </div>

    <!-- Admin Modal -->
    <div id="adminModal" class="modal">
        <div class="modal-content">
            <div class="modal-header">
                <h2>Add Admin</h2>
            </div>
            <form id="adminForm">
                <div class="form-group">
                    <label>Username</label>
                    <input type="text" id="adminUsername" required>
                </div>
                <div class="form-group">
                    <label>Password</label>
                    <input type="password" id="adminPassword" required>
                </div>
                <div class="form-group">
                    <label>Full Name</label>
                    <input type="text" id="adminFullName" required>
                </div>
                <div class="form-group">
                    <label>Email</label>
                    <input type="email" id="adminEmail" required>
                </div>
                <div class="form-group">
                    <label>Phone Number</label>
                    <input type="tel" id="adminPhone">
                </div>
                <div class="modal-footer">
                    <button type="button" class="close-modal" onclick="closeAdminModal()">Cancel</button>
                    <button type="submit" class="submit-modal">Create Admin</button>
                </div>
            </form>
        </div>
    </div>

    <!-- Developer Modal -->
    <div id="developerModal" class="modal">
        <div class="modal-content">
            <div class="modal-header">
                <h2>Add Developer</h2>
            </div>
            <form id="developerForm">
                <div class="form-group">
                    <label>Username</label>
                    <input type="text" id="devUsername" required>
                </div>
                <div class="form-group">
                    <label>Password</label>
                    <input type="password" id="devPassword" required>
                </div>
                <div class="form-group">
                    <label>Full Name</label>
                    <input type="text" id="devFullName" required>
                </div>
                <div class="form-group">
                    <label>Email</label>
                    <input type="email" id="devEmail" required>
                </div>
                <div class="form-group">
                    <label>Position</label>
                    <input type="text" id="devPosition">
                </div>
                <div class="form-group">
                    <label>Phone Number</label>
                    <input type="tel" id="devPhone">
                </div>
                <div class="modal-footer">
                    <button type="button" class="close-modal" onclick="closeDeveloperModal()">Cancel</button>
                    <button type="submit" class="submit-modal">Create Developer</button>
                </div>
            </form>
        </div>
    </div>

    <!-- Module Modal -->
    <div id="moduleModal" class="modal">
        <div class="modal-content">
            <div class="modal-header">
                <h2>Add Module</h2>
            </div>
            <form id="moduleForm">
                <div class="form-group">
                    <label>Module Name</label>
                    <input type="text" id="moduleName" required>
                </div>
                <div class="form-group">
                    <label>Description</label>
                    <textarea id="moduleDesc"></textarea>
                </div>
                <div class="form-group">
                    <label>Owner</label>
                    <input type="text" id="moduleOwner">
                </div>
                <div class="form-group">
                    <label>Core Module</label>
                    <select id="moduleCoreModule">
                        <option value="false">No</option>
                        <option value="true">Yes</option>
                    </select>
                </div>
                <div class="form-group">
                    <label>Criticality Level</label>
                    <select id="moduleCriticality">
                        <option value="LOW">Low</option>
                        <option value="MEDIUM">Medium</option>
                        <option value="HIGH">High</option>
                        <option value="CRITICAL">Critical</option>
                    </select>
                </div>
                <div class="modal-footer">
                    <button type="button" class="close-modal" onclick="closeModuleModal()">Cancel</button>
                    <button type="submit" class="submit-modal">Create Module</button>
                </div>
            </form>
        </div>
    </div>

    <!-- Bug Modal -->
    <div id="bugModal" class="modal">
        <div class="modal-content" style="max-height: 90vh; overflow-y: auto;">
            <div class="modal-header">
                <h2>Add Bug</h2>
            </div>
            <form id="bugForm">
                <div class="form-group">
                    <label>Title</label>
                    <input type="text" id="bugTitle" required>
                </div>
                <div class="form-group">
                    <label>Description</label>
                    <textarea id="bugDesc"></textarea>
                </div>
                <div class="form-group">
                    <label>Module</label>
                    <select id="bugModuleId" required>
                        <option value="">-- Select Module --</option>
                    </select>
                </div>
                <div class="form-group">
                    <label>Assignee</label>
                    <select id="bugAssigneeId">
                        <option value="">-- Unassigned --</option>
                    </select>
                </div>
                <div class="form-group" id="statusGroup" style="display: none;">
                    <label>Status</label>
                    <select id="bugStatus">
                        <option value="OPEN">Open</option>
                        <option value="IN_PROGRESS">In Progress</option>
                        <option value="CLOSED">Closed</option>
                    </select>
                </div>
                <div class="form-group">
                    <label>Due Date</label>
                    <input type="datetime-local" id="bugDueDate">
                </div>
                <div class="modal-footer">
                    <button type="button" class="close-modal" onclick="closeBugModal()">Cancel</button>
                    <button type="submit" class="submit-modal">Save Bug</button>
                </div>
            </form>
        </div>
    </div>

    <script>
        let currentEditingId = null;
        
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

        // ========== ADMIN CRUD ==========
        function openAdminModal(id = null) {
            currentEditingId = id;
            const modal = document.getElementById('adminModal');
            const form = document.getElementById('adminForm');
            const header = modal.querySelector('.modal-header h2');
            form.reset();
            
            if (id) {
                header.textContent = 'Edit Admin';
                fetch(`/bugtracer/api/admin?id=${id}`)
                    .then(res => res.json())
                    .then(data => {
                        document.getElementById('adminUsername').value = data.data.username;
                        document.getElementById('adminFullName').value = data.data.fullName;
                        document.getElementById('adminEmail').value = data.data.email;
                        document.getElementById('adminPhone').value = data.data.phoneNumber || '';
                        document.getElementById('adminPassword').parentElement.style.display = 'none';
                    });
            } else {
                header.textContent = 'Add Admin';
                document.getElementById('adminPassword').parentElement.style.display = 'block';
            }
            modal.classList.add('show');
        }

        function closeAdminModal() {
            document.getElementById('adminModal').classList.remove('show');
            currentEditingId = null;
        }

        document.getElementById('adminForm')?.addEventListener('submit', async (e) => {
            e.preventDefault();
            const data = new FormData();
            data.append('username', document.getElementById('adminUsername').value);
            data.append('fullName', document.getElementById('adminFullName').value);
            data.append('email', document.getElementById('adminEmail').value);
            data.append('phoneNumber', document.getElementById('adminPhone').value);
            
            if (!currentEditingId) {
                data.append('password', document.getElementById('adminPassword').value);
            }

            const method = currentEditingId ? 'PUT' : 'POST';
            const url = currentEditingId 
                ? `/bugtracer/api/admin?id=${currentEditingId}` 
                : '/bugtracer/api/admin';

            const res = await fetch(url, { method, body: data });
            const result = await res.json();
            
            if (result.success) {
                showMessage(currentEditingId ? 'Admin updated successfully' : 'Admin created successfully', 'success');
                closeAdminModal();
                loadAdmins();
            } else {
                showMessage(result.message, 'error');
            }
        });

        function deleteAdmin(id) {
            if (confirm('Are you sure you want to delete this admin?')) {
                fetch(`/bugtracer/api/admin?id=${id}`, { method: 'DELETE' })
                    .then(res => res.json())
                    .then(result => {
                        if (result.success) {
                            showMessage('Admin deleted successfully', 'success');
                            loadAdmins();
                        } else {
                            showMessage(result.message, 'error');
                        }
                    });
            }
        }

        async function loadAdmins() {
            try {
                const res = await fetch('/bugtracer/api/admin');
                const result = await res.json();
                
                let html = '<div class="section"><h2>All Admins</h2>';
                html += '<button class="btn btn-primary" style="margin-bottom: 15px;" onclick="openAdminModal()">+ Add Admin</button>';
                
                if (result.data && result.data.length > 0) {
                    html += '<table><thead><tr><th>ID</th><th>Username</th><th>Full Name</th><th>Email</th><th>Created</th><th>Actions</th></tr></thead><tbody>';
                    result.data.forEach(admin => {
                        const date = new Date(admin.createdAt).toLocaleDateString();
                        html += `<tr>
                            <td>${admin.id}</td>
                            <td>${admin.username}</td>
                            <td>${admin.fullName}</td>
                            <td>${admin.email}</td>
                            <td>${date}</td>
                            <td>
                                <button class="btn btn-secondary" style="padding: 5px 10px; font-size: 12px;" onclick="openAdminModal(${admin.id})">Edit</button>
                                <button class="btn btn-secondary" style="padding: 5px 10px; font-size: 12px; background: #ffcccc;" onclick="deleteAdmin(${admin.id})">Delete</button>
                            </td>
                        </tr>`;
                    });
                    html += '</tbody></table>';
                } else {
                    html += '<p style="padding: 20px; text-align: center; color: #999;">No admins found</p>';
                }
                html += '</div>';
                document.getElementById('contentArea').innerHTML = html;
            } catch (error) {
                showMessage('Error loading admins: ' + error.message, 'error');
            }
        }

        // ========== DEVELOPER CRUD ==========
        function openDeveloperModal(id = null) {
            currentEditingId = id;
            const modal = document.getElementById('developerModal');
            const form = document.getElementById('developerForm');
            const header = modal.querySelector('.modal-header h2');
            form.reset();
            
            if (id) {
                header.textContent = 'Edit Developer';
                fetch(`/bugtracer/api/developer?id=${id}`)
                    .then(res => res.json())
                    .then(data => {
                        document.getElementById('devUsername').value = data.data.username;
                        document.getElementById('devFullName').value = data.data.fullName;
                        document.getElementById('devEmail').value = data.data.email;
                        document.getElementById('devPosition').value = data.data.position || '';
                        document.getElementById('devPhone').value = data.data.phoneNumber || '';
                        document.getElementById('devPassword').parentElement.style.display = 'none';
                    });
            } else {
                header.textContent = 'Add Developer';
                document.getElementById('devPassword').parentElement.style.display = 'block';
            }
            modal.classList.add('show');
        }

        function closeDeveloperModal() {
            document.getElementById('developerModal').classList.remove('show');
            currentEditingId = null;
        }

        document.getElementById('developerForm')?.addEventListener('submit', async (e) => {
            e.preventDefault();
            const data = new FormData();
            data.append('username', document.getElementById('devUsername').value);
            data.append('fullName', document.getElementById('devFullName').value);
            data.append('email', document.getElementById('devEmail').value);
            data.append('position', document.getElementById('devPosition').value);
            data.append('phoneNumber', document.getElementById('devPhone').value);
            
            if (!currentEditingId) {
                data.append('password', document.getElementById('devPassword').value);
            }

            const method = currentEditingId ? 'PUT' : 'POST';
            const url = currentEditingId 
                ? `/bugtracer/api/developer?id=${currentEditingId}` 
                : '/bugtracer/api/developer';

            const res = await fetch(url, { method, body: data });
            const result = await res.json();
            
            if (result.success) {
                showMessage(currentEditingId ? 'Developer updated successfully' : 'Developer created successfully', 'success');
                closeDeveloperModal();
                loadDevelopers();
            } else {
                showMessage(result.message, 'error');
            }
        });

        function deleteDeveloper(id) {
            if (confirm('Are you sure you want to delete this developer?')) {
                fetch(`/bugtracer/api/developer?id=${id}`, { method: 'DELETE' })
                    .then(res => res.json())
                    .then(result => {
                        if (result.success) {
                            showMessage('Developer deleted successfully', 'success');
                            loadDevelopers();
                        } else {
                            showMessage(result.message, 'error');
                        }
                    });
            }
        }

        async function loadDevelopers() {
            try {
                const res = await fetch('/bugtracer/api/developer');
                const result = await res.json();
                
                let html = '<div class="section"><h2>All Developers</h2>';
                html += '<button class="btn btn-primary" style="margin-bottom: 15px;" onclick="openDeveloperModal()">+ Add Developer</button>';
                
                if (result.data && result.data.length > 0) {
                    html += '<table><thead><tr><th>ID</th><th>Username</th><th>Full Name</th><th>Position</th><th>Email</th><th>Actions</th></tr></thead><tbody>';
                    result.data.forEach(dev => {
                        html += `<tr>
                            <td>${dev.id}</td>
                            <td>${dev.username}</td>
                            <td>${dev.fullName}</td>
                            <td>${dev.position || '-'}</td>
                            <td>${dev.email}</td>
                            <td>
                                <button class="btn btn-secondary" style="padding: 5px 10px; font-size: 12px;" onclick="openDeveloperModal(${dev.id})">Edit</button>
                                <button class="btn btn-secondary" style="padding: 5px 10px; font-size: 12px; background: #ffcccc;" onclick="deleteDeveloper(${dev.id})">Delete</button>
                            </td>
                        </tr>`;
                    });
                    html += '</tbody></table>';
                } else {
                    html += '<p style="padding: 20px; text-align: center; color: #999;">No developers found</p>';
                }
                html += '</div>';
                document.getElementById('contentArea').innerHTML = html;
            } catch (error) {
                showMessage('Error loading developers: ' + error.message, 'error');
            }
        }

        // ========== MODULE CRUD ==========
        function openModuleModal(id = null) {
            currentEditingId = id;
            const modal = document.getElementById('moduleModal');
            const form = document.getElementById('moduleForm');
            const header = modal.querySelector('.modal-header h2');
            form.reset();
            
            if (id) {
                header.textContent = 'Edit Module';
                fetch(`/bugtracer/api/module?id=${id}`)
                    .then(res => res.json())
                    .then(data => {
                        document.getElementById('moduleName').value = data.data.name;
                        document.getElementById('moduleDesc').value = data.data.description || '';
                        document.getElementById('moduleOwner').value = data.data.owner || '';
                        document.getElementById('moduleCoreModule').value = data.data.coreModule;
                        document.getElementById('moduleCriticality').value = data.data.criticalityLevel;
                    });
            } else {
                header.textContent = 'Add Module';
            }
            modal.classList.add('show');
        }

        function closeModuleModal() {
            document.getElementById('moduleModal').classList.remove('show');
            currentEditingId = null;
        }

        document.getElementById('moduleForm')?.addEventListener('submit', async (e) => {
            e.preventDefault();
            const data = new FormData();
            data.append('name', document.getElementById('moduleName').value);
            data.append('description', document.getElementById('moduleDesc').value);
            data.append('owner', document.getElementById('moduleOwner').value);
            data.append('coreModule', document.getElementById('moduleCoreModule').value);
            data.append('criticalityLevel', document.getElementById('moduleCriticality').value);

            const method = currentEditingId ? 'PUT' : 'POST';
            const url = currentEditingId 
                ? `/bugtracer/api/module?id=${currentEditingId}` 
                : '/bugtracer/api/module';

            const res = await fetch(url, { method, body: data });
            const result = await res.json();
            
            if (result.success) {
                showMessage(currentEditingId ? 'Module updated successfully' : 'Module created successfully', 'success');
                closeModuleModal();
                loadModules();
            } else {
                showMessage(result.message, 'error');
            }
        });

        function deleteModule(id) {
            if (confirm('Are you sure you want to delete this module?')) {
                fetch(`/bugtracer/api/module?id=${id}`, { method: 'DELETE' })
                    .then(res => res.json())
                    .then(result => {
                        if (result.success) {
                            showMessage('Module deleted successfully', 'success');
                            loadModules();
                        } else {
                            showMessage(result.message, 'error');
                        }
                    });
            }
        }

        async function loadModules() {
            try {
                const res = await fetch('/bugtracer/api/module');
                const result = await res.json();
                
                let html = '<div class="section"><h2>All Modules</h2>';
                html += '<button class="btn btn-primary" style="margin-bottom: 15px;" onclick="openModuleModal()">+ Add Module</button>';
                
                if (result.data && result.data.length > 0) {
                    html += '<table><thead><tr><th>ID</th><th>Name</th><th>Owner</th><th>Core</th><th>Criticality</th><th>Created</th><th>Actions</th></tr></thead><tbody>';
                    result.data.forEach(mod => {
                        const date = new Date(mod.createdAt).toLocaleDateString();
                        const criticityColor = mod.criticalityLevel === 'CRITICAL' ? '#c33' : 
                                             mod.criticalityLevel === 'HIGH' ? '#ff9900' : '#333';
                        html += `<tr>
                            <td>${mod.id}</td>
                            <td>${mod.name}</td>
                            <td>${mod.owner || '-'}</td>
                            <td>${mod.coreModule ? '✓' : '-'}</td>
                            <td><span style="color: ${criticityColor}; font-weight: 600;">${mod.criticalityLevel}</span></td>
                            <td>${date}</td>
                            <td>
                                <button class="btn btn-secondary" style="padding: 5px 10px; font-size: 12px;" onclick="openModuleModal(${mod.id})">Edit</button>
                                <button class="btn btn-secondary" style="padding: 5px 10px; font-size: 12px; background: #ffcccc;" onclick="deleteModule(${mod.id})">Delete</button>
                            </td>
                        </tr>`;
                    });
                    html += '</tbody></table>';
                } else {
                    html += '<p style="padding: 20px; text-align: center; color: #999;">No modules found</p>';
                }
                html += '</div>';
                document.getElementById('contentArea').innerHTML = html;
            } catch (error) {
                showMessage('Error loading modules: ' + error.message, 'error');
            }
        }

        // ========== BUG CRUD ==========
        function openBugModal(id = null) {
            currentEditingId = id;
            const modal = document.getElementById('bugModal');
            const form = document.getElementById('bugForm');
            const header = modal.querySelector('.modal-header h2');
            
            // Load developers and modules for dropdowns
            loadDevelopersSelect();
            loadModulesSelect();
            
            form.reset();
            
            if (id) {
                header.textContent = 'Edit Bug';
                fetch(`/bugtracer/api/bug?id=${id}`)
                    .then(res => res.json())
                    .then(data => {
                        document.getElementById('bugTitle').value = data.data.title;
                        document.getElementById('bugDesc').value = data.data.description || '';
                        document.getElementById('bugModuleId').value = data.data.moduleId || '';
                        document.getElementById('bugAssigneeId').value = data.data.assigneeId || '';
                        if (data.data.dueDate) {
                            document.getElementById('bugDueDate').value = data.data.dueDate.substring(0, 16);
                        }
                        document.getElementById('bugStatus').value = data.data.status;
                    });
            } else {
                header.textContent = 'Create Bug';
            }
            modal.classList.add('show');
        }

        function closeBugModal() {
            document.getElementById('bugModal').classList.remove('show');
            currentEditingId = null;
        }

        async function loadDevelopersSelect() {
            const res = await fetch('/bugtracer/api/developer');
            const result = await res.json();
            let options = '<option value="">-- Select Developer --</option>';
            if (result.data) {
                result.data.forEach(dev => {
                    options += `<option value="${dev.id}">${dev.fullName}</option>`;
                });
            }
            const select = document.getElementById('bugAssigneeId');
            if (select.type === 'text') {
                select.remove();
                const newSelect = document.createElement('select');
                newSelect.id = 'bugAssigneeId';
                newSelect.innerHTML = options;
                select.parentElement.appendChild(newSelect);
            } else if (select.tagName === 'SELECT') {
                select.innerHTML = options;
            }
        }

        async function loadModulesSelect() {
            const res = await fetch('/bugtracer/api/module');
            const result = await res.json();
            let options = '<option value="">-- Select Module --</option>';
            if (result.data) {
                result.data.forEach(mod => {
                    options += `<option value="${mod.id}">${mod.name}</option>`;
                });
            }
            const select = document.getElementById('bugModuleId');
            if (select.type === 'text') {
                select.remove();
                const newSelect = document.createElement('select');
                newSelect.id = 'bugModuleId';
                newSelect.innerHTML = options;
                select.parentElement.appendChild(newSelect);
            } else if (select.tagName === 'SELECT') {
                select.innerHTML = options;
            }
        }

        document.getElementById('bugForm')?.addEventListener('submit', async (e) => {
            e.preventDefault();
            const data = new FormData();
            data.append('title', document.getElementById('bugTitle').value);
            data.append('description', document.getElementById('bugDesc').value);
            data.append('moduleId', document.getElementById('bugModuleId').value);
            data.append('assigneeId', document.getElementById('bugAssigneeId').value || '0');
            data.append('dueDate', document.getElementById('bugDueDate').value);
            data.append('reporterId', <%= session.getAttribute("userId") %>);
            
            if (currentEditingId) {
                data.append('status', document.getElementById('bugStatus')?.value || 'OPEN');
            }

            const method = currentEditingId ? 'PUT' : 'POST';
            const url = currentEditingId 
                ? `/bugtracer/api/bug?id=${currentEditingId}` 
                : '/bugtracer/api/bug';

            const res = await fetch(url, { method, body: data });
            const result = await res.json();
            
            if (result.success) {
                showMessage(currentEditingId ? 'Bug updated successfully' : 'Bug created successfully', 'success');
                closeBugModal();
                loadBugs();
            } else {
                showMessage(result.message, 'error');
            }
        });

        function deleteBug(id) {
            if (confirm('Are you sure you want to delete this bug?')) {
                fetch(`/bugtracer/api/bug?id=${id}`, { method: 'DELETE' })
                    .then(res => res.json())
                    .then(result => {
                        if (result.success) {
                            showMessage('Bug deleted successfully', 'success');
                            loadBugs();
                        } else {
                            showMessage(result.message, 'error');
                        }
                    });
            }
        }

        async function loadBugs() {
            try {
                const res = await fetch('/bugtracer/api/bug');
                const result = await res.json();
                
                let html = '<div class="section"><h2>All Bugs</h2>';
                html += '<button class="btn btn-primary" style="margin-bottom: 15px;" onclick="openBugModal()">+ Add Bug</button>';
                html += '<div class="filter-controls" style="margin-bottom: 15px;">';
                html += '<select onchange="loadBugsByStatus(this.value)"><option value="">All Status</option><option value="OPEN">Open</option><option value="IN_PROGRESS">In Progress</option><option value="CLOSED">Closed</option></select>';
                html += '<select onchange="loadBugsBySeverity(this.value)"><option value="">All Severity</option><option value="LOW">Low</option><option value="MEDIUM">Medium</option><option value="HIGH">High</option><option value="CRITICAL">Critical</option></select>';
                html += '</div>';
                
                if (result.data && result.data.length > 0) {
                    html += '<table><thead><tr><th>ID</th><th>Title</th><th>Status</th><th>Severity</th><th>Priority</th><th>Assignee</th><th>Module</th><th>Due Date</th><th>Actions</th></tr></thead><tbody>';
                    result.data.forEach(bug => {
                        const statusClass = bug.status === 'OPEN' ? 'status-open' : bug.status === 'IN_PROGRESS' ? 'status-in-progress' : 'status-closed';
                        const severityClass = 'severity-' + bug.severity.toLowerCase();
                        const dueDate = bug.dueDate ? new Date(bug.dueDate).toLocaleDateString() : '-';
                        html += `<tr>
                            <td>${bug.id}</td>
                            <td>${bug.title}</td>
                            <td><span class="status-badge ${statusClass}">${bug.status}</span></td>
                            <td><span class="${severityClass}">${bug.severity}</span></td>
                            <td>${bug.priority}</td>
                            <td>${bug.assigneeId || '-'}</td>
                            <td>${bug.moduleId || '-'}</td>
                            <td>${dueDate}</td>
                            <td>
                                <button class="btn btn-secondary" style="padding: 5px 10px; font-size: 12px;" onclick="openBugModal(${bug.id})">Edit</button>
                                <button class="btn btn-secondary" style="padding: 5px 10px; font-size: 12px; background: #ffcccc;" onclick="deleteBug(${bug.id})">Delete</button>
                            </td>
                        </tr>`;
                    });
                    html += '</tbody></table>';
                } else {
                    html += '<p style="padding: 20px; text-align: center; color: #999;">No bugs found</p>';
                }
                html += '</div>';
                document.getElementById('contentArea').innerHTML = html;
            } catch (error) {
                showMessage('Error loading bugs: ' + error.message, 'error');
            }
        }

        async function loadBugsByStatus(status) {
            if (!status) {
                loadBugs();
                return;
            }
            try {
                const res = await fetch(`/bugtracer/api/bug?status=${status}`);
                const result = await res.json();
                let html = `<div class="section"><h2>Bugs (${status})</h2><button class="btn btn-primary" style="margin-bottom: 15px;" onclick="loadBugs()">Back</button>`;
                
                if (result.data && result.data.length > 0) {
                    html += '<table><thead><tr><th>ID</th><th>Title</th><th>Severity</th><th>Priority</th><th>Assignee</th><th>Module</th><th>Actions</th></tr></thead><tbody>';
                    result.data.forEach(bug => {
                        const severityClass = 'severity-' + bug.severity.toLowerCase();
                        html += `<tr>
                            <td>${bug.id}</td>
                            <td>${bug.title}</td>
                            <td><span class="${severityClass}">${bug.severity}</span></td>
                            <td>${bug.priority}</td>
                            <td>${bug.assigneeId || '-'}</td>
                            <td>${bug.moduleId || '-'}</td>
                            <td>
                                <button class="btn btn-secondary" style="padding: 5px 10px; font-size: 12px;" onclick="openBugModal(${bug.id})">Edit</button>
                                <button class="btn btn-secondary" style="padding: 5px 10px; font-size: 12px; background: #ffcccc;" onclick="deleteBug(${bug.id})">Delete</button>
                            </td>
                        </tr>`;
                    });
                    html += '</tbody></table>';
                }
                html += '</div>';
                document.getElementById('contentArea').innerHTML = html;
            } catch (error) {
                showMessage('Error loading bugs: ' + error.message, 'error');
            }
        }

        async function loadBugsBySeverity(severity) {
            if (!severity) {
                loadBugs();
                return;
            }
            try {
                const res = await fetch(`/bugtracer/api/bug?severity=${severity}`);
                const result = await res.json();
                let html = `<div class="section"><h2>Bugs (${severity})</h2><button class="btn btn-primary" style="margin-bottom: 15px;" onclick="loadBugs()">Back</button>`;
                
                if (result.data && result.data.length > 0) {
                    html += '<table><thead><tr><th>ID</th><th>Title</th><th>Status</th><th>Priority</th><th>Assignee</th><th>Module</th><th>Actions</th></tr></thead><tbody>';
                    result.data.forEach(bug => {
                        const statusClass = bug.status === 'OPEN' ? 'status-open' : bug.status === 'IN_PROGRESS' ? 'status-in-progress' : 'status-closed';
                        html += `<tr>
                            <td>${bug.id}</td>
                            <td>${bug.title}</td>
                            <td><span class="status-badge ${statusClass}">${bug.status}</span></td>
                            <td>${bug.priority}</td>
                            <td>${bug.assigneeId || '-'}</td>
                            <td>${bug.moduleId || '-'}</td>
                            <td>
                                <button class="btn btn-secondary" style="padding: 5px 10px; font-size: 12px;" onclick="openBugModal(${bug.id})">Edit</button>
                                <button class="btn btn-secondary" style="padding: 5px 10px; font-size: 12px; background: #ffcccc;" onclick="deleteBug(${bug.id})">Delete</button>
                            </td>
                        </tr>`;
                    });
                    html += '</tbody></table>';
                }
                html += '</div>';
                document.getElementById('contentArea').innerHTML = html;
            } catch (error) {
                showMessage('Error loading bugs: ' + error.message, 'error');
            }
        }
    </script>

        function openModuleModal() {
            document.getElementById('moduleModal').classList.add('show');
        }

        function closeModuleModal() {
            document.getElementById('moduleModal').classList.remove('show');
        }

        function openBugModal() {
            document.getElementById('bugModal').classList.add('show');
        }

        function closeBugModal() {
            document.getElementById('bugModal').classList.remove('show');
        }

        // Handle Admin Form Submission
        document.getElementById('adminForm').addEventListener('submit', function(e) {
            e.preventDefault();
            
            const formData = new FormData();
            formData.append('username', document.getElementById('adminUsername').value);
            formData.append('password', document.getElementById('adminPassword').value);
            formData.append('fullName', document.getElementById('adminFullName').value);
            formData.append('email', document.getElementById('adminEmail').value);
            formData.append('phoneNumber', document.getElementById('adminPhone').value);
            
            fetch('/bugtracer/api/admin', {
                method: 'POST',
                body: formData
            }).then(r => r.json()).then(data => {
                if (data.success) {
                    alert('Admin created successfully!');
                    closeAdminModal();
                    loadAdmins();
                } else {
                    alert('Error: ' + data.message);
                }
            });
        });

        // Handle Developer Form Submission
        document.getElementById('developerForm').addEventListener('submit', function(e) {
            e.preventDefault();
            
            const formData = new FormData();
            formData.append('username', document.getElementById('devUsername').value);
            formData.append('password', document.getElementById('devPassword').value);
            formData.append('fullName', document.getElementById('devFullName').value);
            formData.append('email', document.getElementById('devEmail').value);
            formData.append('position', document.getElementById('devPosition').value);
            formData.append('phoneNumber', document.getElementById('devPhone').value);
            
            fetch('/bugtracer/api/developer', {
                method: 'POST',
                body: formData
            }).then(r => r.json()).then(data => {
                if (data.success) {
                    alert('Developer created successfully!');
                    closeDeveloperModal();
                    loadDevelopers();
                } else {
                    alert('Error: ' + data.message);
                }
            });
        });

        // Handle Module Form Submission
        document.getElementById('moduleForm').addEventListener('submit', function(e) {
            e.preventDefault();
            
            const formData = new FormData();
            formData.append('name', document.getElementById('moduleName').value);
            formData.append('description', document.getElementById('moduleDesc').value);
            formData.append('owner', document.getElementById('moduleOwner').value);
            formData.append('coreModule', document.getElementById('moduleCoreModule').value);
            formData.append('criticalityLevel', document.getElementById('moduleCriticality').value);
            
            fetch('/bugtracer/api/module', {
                method: 'POST',
                body: formData
            }).then(r => r.json()).then(data => {
                if (data.success) {
                    alert('Module created successfully!');
                    closeModuleModal();
                    loadModules();
                } else {
                    alert('Error: ' + data.message);
                }
            });
        });

        // Handle Bug Form Submission
        document.getElementById('bugForm').addEventListener('submit', function(e) {
            e.preventDefault();
            
            const formData = new FormData();
            formData.append('title', document.getElementById('bugTitle').value);
            formData.append('description', document.getElementById('bugDesc').value);
            formData.append('reporterId', <%= session.getAttribute("userId") %>);
            formData.append('moduleId', document.getElementById('bugModuleId').value);
            formData.append('assigneeId', document.getElementById('bugAssigneeId').value);
            formData.append('dueDate', document.getElementById('bugDueDate').value);
            
            fetch('/bugtracer/api/bug', {
                method: 'POST',
                body: formData
            }).then(r => r.json()).then(data => {
                if (data.success) {
                    alert('Bug created successfully!');
                    closeBugModal();
                    loadBugs();
                } else {
                    alert('Error: ' + data.message);
                }
            });
        });

        // Load functions
        function loadAdmins() {
            fetch('/bugtracer/api/admin')
                .then(r => r.json())
                .then(data => {
                    displayData('Admins', data.data);
                });
        }

        function loadDevelopers() {
            fetch('/bugtracer/api/developer')
                .then(r => r.json())
                .then(data => {
                    displayData('Developers', data.data);
                });
        }

        function loadModules() {
            fetch('/bugtracer/api/module')
                .then(r => r.json())
                .then(data => {
                    displayData('Modules', data.data);
                });
        }

        function loadBugs() {
            fetch('/bugtracer/api/bug')
                .then(r => r.json())
                .then(data => {
                    displayData('Bugs', data.data);
                });
        }

        function displayData(title, data) {
            let html = '<div class="section"><h2>' + title + '</h2>';
            
            if (data && data.length > 0) {
                html += '<table><tr>';
                
                // Get headers from first object
                const keys = Object.keys(data[0]);
                keys.forEach(key => {
                    html += '<th>' + key + '</th>';
                });
                html += '</tr>';
                
                // Add rows
                data.forEach(item => {
                    html += '<tr>';
                    keys.forEach(key => {
                        let value = item[key];
                        if (value === null || value === undefined) value = '-';
                        html += '<td>' + value + '</td>';
                    });
                    html += '</tr>';
                });
                html += '</table>';
            } else {
                html += '<p>No data found</p>';
            }
            
            html += '</div>';
            document.getElementById('contentArea').innerHTML = html;
        }
    </script>
</body>
</html>
