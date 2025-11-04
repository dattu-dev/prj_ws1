<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="model.HumanDTO" %>
<%@ page import="model.HumanTypeDTO" %>
<%@ page import="java.util.List" %>
<%@ page import="java.text.SimpleDateFormat" %>
<%
    String username = (String) session.getAttribute("username");
    String role = (String) session.getAttribute("role");
    if (username == null) {
        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }

    // Lấy isCreate flag từ servlet
    Boolean isCreate = (Boolean) request.getAttribute("isCreate");
    HumanDTO human = (HumanDTO) request.getAttribute("human");
    List<HumanTypeDTO> types = (List<HumanTypeDTO>) request.getAttribute("types");
    Integer nextId = (Integer) request.getAttribute("nextId");

    // Xác định chế độ: true = Edit, false = Create
    boolean isEdit = (isCreate != null && !isCreate);
    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

    // Lấy giá trị mặc định cho các trường (để giữ lại khi có lỗi)
    String humanName = (human != null) ? human.getHumanName() : "";
    String dob = (human != null) ? sdf.format(human.getDob()) : "";
    boolean gender = (human != null) ? human.isGender() : true;
    int typeId = (human != null) ? human.getTypeId() : 0;
    String userHuman = (human != null) ? human.getUserHuman() : "";
    String passHuman = (human != null) ? human.getPassHuman() : "";
    String roleValue = (human != null) ? human.getRole() : "mem";
    boolean isActive = (human != null) ? human.isActive() : true;
%>
<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title><%= isEdit ? "Edit" : "Add New"%> Human - Human Management System</title>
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

            .content-wrapper {
                padding: 40px 0;
            }

            .form-card {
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
                padding: 40px;
            }

            .form-label {
                font-weight: 600;
                color: #495057;
                margin-bottom: 8px;
            }

            .form-control, .form-select {
                border: 2px solid #e9ecef;
                border-radius: 10px;
                padding: 12px 15px;
                transition: all 0.3s ease;
            }

            .form-control:focus, .form-select:focus {
                border-color: #667eea;
                box-shadow: 0 0 0 0.2rem rgba(102, 126, 234, 0.25);
            }

            .form-control:disabled {
                background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
                border-color: #dee2e6;
            }

            .btn {
                padding: 12px 30px;
                border-radius: 25px;
                font-weight: 600;
                transition: all 0.3s ease;
                border: none;
            }

            .btn-primary {
                background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            }

            .btn-primary:hover {
                transform: translateY(-3px);
                box-shadow: 0 10px 25px rgba(102, 126, 234, 0.4);
            }

            .btn-secondary {
                background: linear-gradient(135deg, #6c757d 0%, #495057 100%);
            }

            .btn-secondary:hover {
                transform: translateY(-3px);
                box-shadow: 0 10px 25px rgba(108, 117, 125, 0.4);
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

            .alert-danger {
                background: linear-gradient(135deg, #ffeaa7 0%, #fab1a0 100%);
                color: #721c24;
            }

            .badge-auto {
                background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
                color: white;
                padding: 5px 12px;
                border-radius: 15px;
                font-size: 0.75rem;
            }

            .form-text {
                color: #6c757d;
                font-size: 0.85rem;
            }

            .required-star {
                color: #eb3349;
                font-weight: bold;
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

            .user-info {
                background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
                color: white;
                padding: 8px 20px;
                border-radius: 25px;
                font-weight: 500;
            }
        </style>
    </head>
    <body>
        <!-- Navigation Bar -->
        <nav class="navbar navbar-expand-lg">
            <div class="container">
                <a class="navbar-brand" href="<%= request.getContextPath()%>/human?action=list">
                    <i class="bi bi-people-fill"></i> Human Management System
                </a>
                <div class="navbar-nav ms-auto d-flex align-items-center">
                    <div class="user-info me-3">
                        <i class="bi bi-person-circle"></i> <strong><%= username%></strong>
                    </div>
                    <a class="btn btn-logout btn-sm" href="<%= request.getContextPath()%>/login?action=logout">
                        <i class="bi bi-box-arrow-right"></i> Logout
                    </a>
                </div>
            </div>
        </nav>

        <div class="content-wrapper">
            <div class="container">
                <div class="row justify-content-center">
                    <div class="col-md-9">
                        <div class="form-card">
                            <div class="card-header">
                                <i class="bi bi-<%= isEdit ? "pencil-square" : "plus-circle"%> me-2"></i>
                                <%= isEdit ? "Edit User Information" : "Create New User"%>
                            </div>
                            <div class="card-body">
                                <%-- Display error message if exists --%>
                                <% if (request.getAttribute("error") != null) {%>
                                <div class="alert alert-danger alert-dismissible fade show" role="alert">
                                    <i class="bi bi-exclamation-triangle-fill me-2"></i>
                                    <strong>Error!</strong> <%= request.getAttribute("error")%>
                                    <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                                </div>
                                <% }%>

                                <form action="<%= request.getContextPath()%>/human" method="post">
                                    <input type="hidden" name="action" value="<%= isEdit ? "update" : "create"%>">

                                    <%-- Hidden field for humanId --%>
                                    <% if (isEdit && human != null) {%>
                                    <input type="hidden" name="humanId" value="<%= human.getHumanId()%>">
                                    <% } else if (nextId != null) {%>
                                    <input type="hidden" name="humanId" value="<%= nextId%>">
                                    <% } %>

                                    <div class="row mb-4">
                                        <div class="col-md-6">
                                            <label for="humanIdDisplay" class="form-label">
                                                <i class="bi bi-hash"></i> Human ID 
                                                <% if (!isEdit) { %>
                                                <span class="badge-auto ms-2">
                                                    <i class="bi bi-magic"></i> Auto-generated
                                                </span>
                                                <% }%>
                                            </label>
                                            <input type="text" class="form-control" id="humanIdDisplay" 
                                                   value="<%= isEdit && human != null ? human.getHumanId() : (nextId != null ? nextId : "Auto")%>" 
                                                   disabled>
                                            <small class="form-text">
                                                <i class="bi bi-info-circle"></i>
                                                <%= isEdit ? "ID cannot be changed" : "ID will be automatically assigned"%>
                                            </small>
                                        </div>
                                        <div class="col-md-6">
                                            <label for="humanName" class="form-label">
                                                <i class="bi bi-person"></i> Full Name 
                                                <span class="required-star">*</span>
                                            </label>
                                            <input type="text" class="form-control" id="humanName" name="humanName" 
                                                   value="<%= humanName%>" 
                                                   placeholder="Enter full name" required>
                                            <small class="form-text">
                                                <i class="bi bi-exclamation-circle"></i> Name Name can only contain letters
                                            </small>
                                        </div>
                                    </div>

                                    <div class="row mb-4">
                                        <div class="col-md-6">
                                            <label for="dob" class="form-label">
                                                <i class="bi bi-calendar"></i> Date of Birth 
                                                <span class="required-star">*</span>
                                            </label>
                                            <input type="date" class="form-control" id="dob" name="dob" 
                                                   value="<%= dob%>" required>
                                        </div>
                                        <div class="col-md-6">
                                            <label for="gender" class="form-label">
                                                <i class="bi bi-gender-ambiguous"></i> Gender 
                                                <span class="required-star">*</span>
                                            </label>
                                            <select class="form-select" id="gender" name="gender" required>
                                                <option value="true" <%= gender ? "selected" : ""%>>
                                                    Male
                                                </option>
                                                <option value="false" <%= !gender ? "selected" : ""%>>
                                                    Female
                                                </option>
                                            </select>
                                        </div>
                                    </div>

                                    <div class="row mb-4">
                                        <div class="col-md-6">
                                            <label for="typeId" class="form-label">
                                                <i class="bi bi-briefcase"></i> Type 
                                                <span class="required-star">*</span>
                                            </label>
                                            <select class="form-select" id="typeId" name="typeId" required>
                                                <option value="">-- Select Type --</option>
                                                <% if (types != null) {
                                                        for (HumanTypeDTO type : types) {%>
                                                <option value="<%= type.getTypeId()%>" 
                                                        <%= typeId == type.getTypeId() ? "selected" : ""%>>
                                                    <%= type.getTypeName()%>
                                                </option>
                                                <% }
                                                    }%>
                                            </select>
                                        </div>
                                        <div class="col-md-6">
                                            <label for="userHuman" class="form-label">
                                                <i class="bi bi-person-badge"></i> Username 
                                                <span class="required-star">*</span>
                                            </label>
                                            <input type="text" class="form-control" id="userHuman" name="userHuman" 
                                                   value="<%= userHuman%>" 
                                                   placeholder="Enter username" required>
                                            <small class="form-text">
                                                <i class="bi bi-shield-check"></i> Username must be unique
                                            </small>
                                        </div>
                                    </div>

                                    <div class="row mb-4">
                                        <div class="col-md-6">
                                            <label for="passHuman" class="form-label">
                                                <i class="bi bi-key"></i> Password 
                                                <span class="required-star">*</span>
                                            </label>
                                            <input type="password" class="form-control" id="passHuman" name="passHuman" 
                                                   value="<%= passHuman%>" 
                                                   placeholder="Enter password" required>
                                            <small class="form-text">
                                                <i class="bi bi-info-circle"></i>
                                                <%= isEdit ? "Leave as is to keep current password" : "Minimum 6 characters recommended"%>
                                            </small>
                                        </div>
                                        <div class="col-md-6">
                                            <label for="role" class="form-label">
                                                <i class="bi bi-shield"></i> Role 
                                                <span class="required-star">*</span>
                                            </label>
                                            <select class="form-select" id="role" name="role" required>
                                                <option value="mem" <%= "mem".equals(roleValue) ? "selected" : ""%>>
                                                    Member
                                                </option>
                                                <option value="adm" <%= "adm".equals(roleValue) ? "selected" : ""%>>
                                                    Administrator
                                                </option>
                                            </select>
                                        </div>
                                    </div>

                                    <div class="mb-4">
                                        <label for="isActive" class="form-label">
                                            <i class="bi bi-check-circle"></i> Account Status 
                                            <span class="required-star">*</span>
                                        </label>
                                        <select class="form-select" id="isActive" name="isActive" required>
                                            <option value="true" <%= isActive ? "selected" : ""%>>
                                                Active
                                            </option>
                                            <option value="false" <%= !isActive ? "selected" : ""%>>
                                                Locked
                                            </option>
                                        </select>
                                    </div>

                                    <hr style="margin: 30px 0;">

                                    <div class="d-flex justify-content-between align-items-center">
                                        <a href="<%= request.getContextPath()%>/human?action=list" class="btn btn-secondary">
                                            <i class="bi bi-arrow-left me-2"></i> Back to List
                                        </a>
                                        <button type="submit" class="btn btn-primary">
                                            <i class="bi bi-<%= isEdit ? "check-circle" : "plus-circle"%> me-2"></i> 
                                            <%= isEdit ? "Update User" : "Create User"%>
                                        </button>
                                    </div>
                                </form>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>

        <!-- Bootstrap JS -->
        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
    </body>
</html>