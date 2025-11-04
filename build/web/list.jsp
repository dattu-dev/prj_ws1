<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="model.HumanDTO" %>
<%@ page import="model.HumanTypeDTO" %>
<%@ page import="java.text.SimpleDateFormat" %>
<%@ page import="java.util.Map" %>
<%@ page import="java.util.HashMap" %>
<%
    String username = (String) session.getAttribute("username");
    String role = (String) session.getAttribute("role");
    if (username == null) {
        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }

    List<HumanDTO> humans = (List<HumanDTO>) request.getAttribute("humans");
    List<HumanTypeDTO> types = (List<HumanTypeDTO>) request.getAttribute("types");

    Map<Integer, String> typeMap = new HashMap<>();
    if (types != null) {
        for (HumanTypeDTO type : types) {
            typeMap.put(type.getTypeId(), type.getTypeName());
        }
    }

    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
%>  
<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Human List - Human Management System</title>
        <!-- Bootstrap CSS -->
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
        <!-- Bootstrap Icons -->
        <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.10.0/font/bootstrap-icons.css">
        <!-- Google Fonts -->
        <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@300;400;500;600;700&display=swap" rel="stylesheet">
        <style>
            * {
                font-family: 'Poppins', sans-serif;
            }

            body {
                background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
                min-height: 100vh;
                padding-bottom: 40px;
            }

            .navbar {
                background: rgba(255, 255, 255, 0.95);
                box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
                padding: 1rem 0;
            }

            .navbar-brand {
                font-weight: 700;
                font-size: 1.5rem;
                background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
                -webkit-background-clip: text;
                -webkit-text-fill-color: transparent;
            }

            .navbar-brand i {
                background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
                -webkit-background-clip: text;
                -webkit-text-fill-color: transparent;
            }

            .user-info {
                background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
                color: white;
                padding: 8px 20px;
                border-radius: 25px;
                font-weight: 500;
            }

            .content-wrapper {
                padding: 40px 0;
            }

            .main-card {
                border: none;
                border-radius: 20px;
                box-shadow: 0 10px 40px rgba(0, 0, 0, 0.15);
                overflow: hidden;
                background: white;
                animation: fadeInUp 0.6s ease;
            }

            @keyframes fadeInUp {
                from {
                    opacity: 0;
                    transform: translateY(30px);
                }
                to {
                    opacity: 1;
                    transform: translateY(0);
                }
            }

            .card-header {
                background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
                color: white;
                font-weight: 600;
                padding: 25px 30px;
                font-size: 1.3rem;
                border: none;
            }

            .card-body {
                padding: 30px;
            }

            .btn-add-new {
                background: white;
                color: #667eea;
                border: 2px solid white;
                font-weight: 600;
                padding: 10px 25px;
                border-radius: 25px;
                transition: all 0.3s ease;
            }

            .btn-add-new:hover {
                background: transparent;
                color: white;
                border-color: white;
                transform: translateY(-2px);
            }

            .table {
                margin-top: 20px;
            }

            .table thead th {
                background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
                color: #495057;
                font-weight: 600;
                border: none;
                padding: 15px;
                text-transform: uppercase;
                font-size: 0.85rem;
                letter-spacing: 0.5px;
            }

            .table tbody tr {
                transition: all 0.3s ease;
                border-bottom: 1px solid #f0f0f0;
            }

            .table tbody tr:hover {
                background: linear-gradient(135deg, #f8f9ff 0%, #f5f0ff 100%);
                transform: scale(1.01);
                box-shadow: 0 5px 15px rgba(102, 126, 234, 0.1);
            }

            .table tbody td {
                padding: 18px 15px;
                vertical-align: middle;
                border: none;
            }

            .badge {
                padding: 8px 15px;
                border-radius: 20px;
                font-weight: 500;
                font-size: 0.85rem;
                letter-spacing: 0.5px;
            }

            .badge-admin {
                background: linear-gradient(135deg, #ffd89b 0%, #19547b 100%);
                color: white;
            }

            .badge-member {
                background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
                color: white;
            }

            .badge-active {
                background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
                color: white;
            }

            .badge-locked {
                background: linear-gradient(135deg, #eb3349 0%, #f45c43 100%);
                color: white;
            }

            .btn-action {
                margin: 3px;
                border-radius: 8px;
                padding: 8px 12px;
                transition: all 0.3s ease;
                border: none;
            }

            .btn-action:hover {
                transform: translateY(-3px);
                box-shadow: 0 5px 15px rgba(0, 0, 0, 0.2);
            }

            .btn-primary {
                background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            }

            .btn-danger {
                background: linear-gradient(135deg, #eb3349 0%, #f45c43 100%);
            }

            .btn-success {
                background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
            }

            .btn-warning {
                background: linear-gradient(135deg, #ffd89b 0%, #19547b 100%);
            }

            .alert {
                border: none;
                border-radius: 15px;
                padding: 15px 20px;
                margin-bottom: 25px;
                animation: slideDown 0.5s ease;
            }

            @keyframes slideDown {
                from {
                    opacity: 0;
                    transform: translateY(-20px);
                }
                to {
                    opacity: 1;
                    transform: translateY(0);
                }
            }

            .alert-success {
                background: linear-gradient(135deg, #d4fc79 0%, #96e6a1 100%);
                color: #155724;
            }

            .alert-danger {
                background: linear-gradient(135deg, #ffeaa7 0%, #fab1a0 100%);
                color: #721c24;
            }

            .gender-icon {
                font-size: 1.2rem;
            }

            .btn-logout {
                background: linear-gradient(135deg, #eb3349 0%, #f45c43 100%);
                color: white;
                border: none;
                padding: 8px 20px;
                border-radius: 20px;
                font-weight: 500;
                transition: all 0.3s ease;
            }

            .btn-logout:hover {
                transform: translateY(-2px);
                box-shadow: 0 5px 15px rgba(235, 51, 73, 0.4);
                color: white;
            }

            .stats-card {
                background: linear-gradient(135deg, rgba(255, 255, 255, 0.9) 0%, rgba(255, 255, 255, 0.7) 100%);
                border-radius: 15px;
                padding: 20px;
                margin-bottom: 20px;
                box-shadow: 0 5px 20px rgba(0, 0, 0, 0.1);
            }

            .stats-number {
                font-size: 2.5rem;
                font-weight: 700;
                background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
                -webkit-background-clip: text;
                -webkit-text-fill-color: transparent;
            }

            .empty-state {
                text-align: center;
                padding: 60px 20px;
            }

            .empty-state i {
                font-size: 4rem;
                color: #dee2e6;
                margin-bottom: 20px;
            }
        </style>
    </head>
    <body>
        <!-- Navigation Bar -->
        <nav class="navbar navbar-expand-lg">
            <div class="container">
                <a class="navbar-brand" href="#">
                    <i class="bi bi-people-fill"></i> Human Management System
                </a>
                <div class="navbar-nav ms-auto d-flex align-items-center">
                    <div class="user-info me-3">
                        <i class="bi bi-person-circle"></i> <strong><%= username%></strong>
                        <% if ("adm".equals(role)) { %>
                        <span class="badge bg-warning text-dark ms-2">Admin</span>
                        <% } else { %>
                        <span class="badge bg-info ms-2">Member</span>
                        <% }%>
                    </div>
                    <a class="btn btn-logout btn-sm" href="<%= request.getContextPath()%>/login?action=logout">
                        <i class="bi bi-box-arrow-right"></i> Logout
                    </a>
                </div>
            </div>
        </nav>

        <div class="content-wrapper">
            <div class="container">
                <!-- Statistics -->
                <% if (humans != null) {%>
                <div class="row mb-4">
                    <div class="col-md-4">
                        <div class="stats-card">
                            <div class="d-flex align-items-center">
                                <i class="bi bi-people-fill text-primary me-3" style="font-size: 3rem;"></i>
                                <div>
                                    <div class="stats-number"><%= humans.size()%></div>
                                    <div class="text-muted">Total Users</div>
                                </div>
                            </div>
                        </div>
                    </div>
                    <div class="col-md-4">
                        <div class="stats-card">
                            <div class="d-flex align-items-center">
                                <i class="bi bi-check-circle-fill text-success me-3" style="font-size: 3rem;"></i>
                                <div>
                                    <div class="stats-number">
                                        <%= humans.stream().filter(h -> h.isActive()).count()%>
                                    </div>
                                    <div class="text-muted">Active Users</div>
                                </div>
                            </div>
                        </div>
                    </div>
                    <div class="col-md-4">
                        <div class="stats-card">
                            <div class="d-flex align-items-center">
                                <i class="bi bi-shield-fill-check text-warning me-3" style="font-size: 3rem;"></i>
                                <div>
                                    <div class="stats-number">
                                        <%= humans.stream().filter(h -> "adm".equals(h.getRole())).count()%>
                                    </div>
                                    <div class="text-muted">Administrators</div>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
                <% } %>

                <!-- Main Card -->
                <div class="main-card">
                    <div class="card-header d-flex justify-content-between align-items-center">
                        <span><i class="bi bi-list-ul me-2"></i>User Management</span>
                        <% if ("adm".equals(role)) {%>
                        <a href="<%= request.getContextPath()%>/human?action=new" class="btn btn-add-new">
                            <i class="bi bi-plus-circle me-2"></i>Add New User
                        </a>
                        <% } %>
                    </div>
                    <div class="card-body">
                        <% if (session.getAttribute("message") != null) {%>
                        <div class="alert alert-success alert-dismissible fade show" role="alert">
                            <i class="bi bi-check-circle-fill me-2"></i>
                            <%= session.getAttribute("message")%>
                            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                        </div>
                        <% session.removeAttribute("message"); %>
                        <% } %>

                        <% if (session.getAttribute("error") != null) {%>
                        <div class="alert alert-danger alert-dismissible fade show" role="alert">
                            <i class="bi bi-exclamation-triangle-fill me-2"></i>
                            <%= session.getAttribute("error")%>
                            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                        </div>
                        <% session.removeAttribute("error"); %>
                        <% } %>

                        <div class="table-responsive">
                            <table class="table table-hover">
                                <thead>
                                    <tr>
                                        <th><i class="bi bi-hash"></i> ID</th>
                                        <th><i class="bi bi-person"></i> Name</th>
                                        <th><i class="bi bi-calendar"></i> DOB</th>
                                        <th><i class="bi bi-gender-ambiguous"></i> Gender</th>
                                        <th><i class="bi bi-briefcase"></i> Type</th>
                                        <th><i class="bi bi-person-badge"></i> Username</th>
                                        <th><i class="bi bi-shield"></i> Role</th>
                                        <th><i class="bi bi-check-circle"></i> Status</th>
                                        <th><i class="bi bi-gear"></i> Actions</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <% if (humans != null && !humans.isEmpty()) {
                                        for (HumanDTO human : humans) {%>
                                    <tr>
                                        <td><strong>#<%= human.getHumanId()%></strong></td>
                                        <td><%= human.getHumanName()%></td>
                                        <td><%= sdf.format(human.getDob())%></td>
                                        <td>
                                            <% if (human.isGender()) { %>
                                            <i class="bi bi-gender-male text-primary gender-icon"></i> Male
                                            <% } else { %>
                                            <i class="bi bi-gender-female text-danger gender-icon"></i> Female
                                            <% }%>
                                        </td>
                                        <td><span class="badge bg-secondary"><%= typeMap.get(human.getTypeId())%></span></td>
                                        <td><code><%= human.getUserHuman()%></code></td>
                                        <td>
                                            <% if ("adm".equals(human.getRole())) { %>
                                            <span class="badge badge-admin">
                                                <i class="bi bi-star-fill"></i> Admin
                                            </span>
                                            <% } else { %>
                                            <span class="badge badge-member">
                                                <i class="bi bi-person"></i> Member
                                            </span>
                                            <% } %>
                                        </td>
                                        <td>
                                            <% if (human.isActive()) { %>
                                            <span class="badge badge-active">
                                                <i class="bi bi-unlock"></i> Active
                                            </span>
                                            <% } else { %>
                                            <span class="badge badge-locked">
                                                <i class="bi bi-lock"></i> Locked
                                            </span>
                                            <% } %>
                                        </td>
                                        <td>
                                            <% if ("adm".equals(role) || username.equals(human.getUserHuman())) {%>
                                            <a href="<%= request.getContextPath()%>/human?action=edit&id=<%= human.getHumanId()%>" 
                                               class="btn btn-sm btn-primary btn-action" title="Edit">
                                                <i class="bi bi-pencil-square"></i>
                                            </a>
                                            <% } %>

                                            <% if ("adm".equals(role)) {%>
                                            <a href="<%= request.getContextPath()%>/human?action=delete&id=<%= human.getHumanId()%>" 
                                               class="btn btn-sm btn-danger btn-action" title="Delete"
                                               onclick="return confirm('Are you sure you want to delete this user?');">
                                                <i class="bi bi-trash"></i>
                                            </a>

                                            <% if (!human.isActive()) {%>
                                            <a href="<%= request.getContextPath()%>/human?action=activate&id=<%= human.getHumanId()%>&status=true" 
                                               class="btn btn-sm btn-success btn-action" title="Activate"
                                               onclick="return confirm('Activate this account?');">
                                                <i class="bi bi-unlock"></i>
                                            </a>
                                            <% } else {%>
                                            <a href="<%= request.getContextPath()%>/human?action=activate&id=<%= human.getHumanId()%>&status=false" 
                                               class="btn btn-sm btn-warning btn-action" title="Lock"
                                               onclick="return confirm('Lock this account?');">
                                                <i class="bi bi-lock"></i>
                                            </a>
                                            <% } %>
                                            <% } %>
                                        </td>
                                    </tr>
                                    <% }
                                    } else { %>
                                    <tr>
                                        <td colspan="9">
                                            <div class="empty-state">
                                                <i class="bi bi-inbox"></i>
                                                <h4 class="text-muted">No users found</h4>
                                                <p class="text-muted">Start by adding a new user</p>
                                            </div>
                                        </td>
                                    </tr>
                                    <% }%>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </div>
            </div>
        </div>

        <!-- Bootstrap JS -->
        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
    </body>
</html>