package controller;

import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.HumanDAO;
import model.HumanDTO;
import model.HumanTypeDAO;
import model.HumanTypeDTO;

public class HumanController extends HttpServlet {

    private final HumanDAO humanDAO = new HumanDAO();
    private final HumanTypeDAO typeDAO = new HumanTypeDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.setContentType("text/html; charset=UTF-8");

        String action = request.getParameter("action");

        if (action == null) {
            action = "list";
        }

        switch (action) {
            case "list":
                listHumans(request, response);
                break;
            case "new":
                showNewForm(request, response);
                break;
            case "edit":
                showEditForm(request, response);
                break;
            case "delete":
                deleteHuman(request, response);
                break;
            case "activate":
                activateHuman(request, response);
                break;
            default:
                listHumans(request, response);
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.setContentType("text/html; charset=UTF-8");

        String action = request.getParameter("action");

        if ("create".equals(action)) {
            createHuman(request, response);
        } else if ("update".equals(action)) {
            updateHuman(request, response);
        }
    }

    private void listHumans(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<HumanDTO> humans = humanDAO.getAllHumans();
        List<HumanTypeDTO> types = typeDAO.getAllTypes();

        request.setAttribute("humans", humans);
        request.setAttribute("types", types);
        request.getRequestDispatcher("/list.jsp").forward(request, response);
    }

    private void showNewForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        String role = (String) session.getAttribute("role");

        if (!"adm".equals(role)) {
            session.setAttribute("error", "Only administrators can add new users!");
            response.sendRedirect(request.getContextPath() + "/human?action=list");
            return;
        }

        // Tự động lấy ID tiếp theo
        int nextId = humanDAO.getNextHumanId();
        request.setAttribute("nextId", nextId);
        request.setAttribute("isCreate", true); // Đánh dấu đây là form tạo mới

        List<HumanTypeDTO> types = typeDAO.getAllTypes();
        request.setAttribute("types", types);
        request.getRequestDispatcher("/form.jsp").forward(request, response);
    }

    private void showEditForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        String role = (String) session.getAttribute("role");
        String sessionUsername = (String) session.getAttribute("username");

        int humanId = Integer.parseInt(request.getParameter("id"));
        HumanDTO human = humanDAO.getHumanById(humanId);

        // Members chỉ được sửa thông tin của mình
        if ("mem".equals(role) && !sessionUsername.equals(human.getUserHuman())) {
            session.setAttribute("error", "You can only edit your own information!");
            response.sendRedirect(request.getContextPath() + "/human?action=list");
            return;
        }

        List<HumanTypeDTO> types = typeDAO.getAllTypes();

        request.setAttribute("human", human);
        request.setAttribute("types", types);
        request.setAttribute("isCreate", false); // Đánh dấu đây là form chỉnh sửa
        request.getRequestDispatcher("/form.jsp").forward(request, response);
    }

    private void createHuman(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        String role = (String) session.getAttribute("role");

        if (!"adm".equals(role)) {
            session.setAttribute("error", "Only administrators can add new users!");
            response.sendRedirect(request.getContextPath() + "/human?action=list");
            return;
        }

        try {
            // Tự động lấy ID từ hidden field hoặc tính toán lại
            int humanId;
            String humanIdParam = request.getParameter("humanId");
            if (humanIdParam != null && !humanIdParam.isEmpty()) {
                humanId = Integer.parseInt(humanIdParam);
            } else {
                humanId = humanDAO.getNextHumanId();
            }

            String humanName = request.getParameter("humanName");
            String dobStr = request.getParameter("dob");
            boolean gender = "true".equals(request.getParameter("gender"));
            int typeId = Integer.parseInt(request.getParameter("typeId"));
            String userHuman = request.getParameter("userHuman");
            String passHuman = request.getParameter("passHuman");
            String roleParam = request.getParameter("role");
            boolean isActive = "true".equals(request.getParameter("isActive"));

            // Validate name không chứa kí tự đặc biệt
            if (humanName == null || humanName.trim().isEmpty() || !humanName.trim().matches("^[\\p{L}\\s]+$")) {
                request.setAttribute("error", "Name can only contain letters and spaces!");
                request.setAttribute("nextId", humanId);
                request.setAttribute("isCreate", true); // Đánh dấu vẫn là create
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                Date dob = sdf.parse(dobStr);
                HumanDTO human = new HumanDTO(humanId, humanName, dob, gender, typeId,
                        userHuman, passHuman, roleParam, isActive);
                request.setAttribute("human", human);
                List<HumanTypeDTO> types = typeDAO.getAllTypes();
                request.setAttribute("types", types);
                request.getRequestDispatcher("/form.jsp").forward(request, response);
                return;
            } else {
            }

            // Kiểm tra username không trùng nhau
            if (humanDAO.checkUsername(userHuman)) {
                request.setAttribute("error", "Username already exists! Please choose another username.");
                request.setAttribute("nextId", humanId);
                request.setAttribute("isCreate", true); // Đánh dấu vẫn là create
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                Date dob = sdf.parse(dobStr);
                HumanDTO human = new HumanDTO(humanId, humanName, dob, gender, typeId,
                        userHuman, passHuman, roleParam, isActive);
                request.setAttribute("human", human);
                List<HumanTypeDTO> types = typeDAO.getAllTypes();
                request.setAttribute("types", types);
                request.getRequestDispatcher("/form.jsp").forward(request, response);
                return;
            }

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Date dob = sdf.parse(dobStr);

            HumanDTO human = new HumanDTO(humanId, humanName, dob, gender, typeId,
                    userHuman, passHuman, roleParam, isActive);

            boolean success = humanDAO.createHuman(human);

            if (success) {
                session.setAttribute("message", "User created successfully!");
            } else {
                session.setAttribute("error", "Failed to create user!");
            }
        } catch (ParseException | NumberFormatException e) {
            request.setAttribute("error", "Invalid input: " + e.getMessage());
            int nextId = humanDAO.getNextHumanId();
            request.setAttribute("nextId", nextId);
            request.setAttribute("isCreate", true); // Đánh dấu vẫn là create
            List<HumanTypeDTO> types = typeDAO.getAllTypes();
            request.setAttribute("types", types);
            request.getRequestDispatcher("/form.jsp").forward(request, response);
            return;
        }

        response.sendRedirect(request.getContextPath() + "/human?action=list");
    }

    private void updateHuman(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        String role = (String) session.getAttribute("role");
        String sessionUsername = (String) session.getAttribute("username");

        try {
            int humanId = Integer.parseInt(request.getParameter("humanId"));

            // Get current user info - KIỂM TRA NULL
            HumanDTO currentHuman = humanDAO.getHumanById(humanId);

            if (currentHuman == null) {
                request.setAttribute("error", "User not found! Please try creating a new user instead.");
                int nextId = humanDAO.getNextHumanId();
                request.setAttribute("nextId", nextId);
                request.setAttribute("isCreate", true);
                List<HumanTypeDTO> types = typeDAO.getAllTypes();
                request.setAttribute("types", types);
                request.getRequestDispatcher("/form.jsp").forward(request, response);
                return;
            }

            String humanName = request.getParameter("humanName");
            String dobStr = request.getParameter("dob");
            boolean gender = "true".equals(request.getParameter("gender"));
            int typeId = Integer.parseInt(request.getParameter("typeId"));
            String userHuman = request.getParameter("userHuman");
            String passHuman = request.getParameter("passHuman");
            String roleParam = request.getParameter("role");
            boolean isActive = "true".equals(request.getParameter("isActive"));

            // Members chỉ được sửa thông tin của mình
            if ("mem".equals(role) && !sessionUsername.equals(currentHuman.getUserHuman())) {
                session.setAttribute("error", "You can only edit your own information!");
                response.sendRedirect(request.getContextPath() + "/human?action=list");
                return;
            }

            // Validate name không chứa kí tự đặt biệt
            if (humanName == null || humanName.trim().isEmpty() || !humanName.trim().matches("^[\\p{L}\\s]+$")) {
                request.setAttribute("error", "Name can only contain letters and spaces!");
                request.setAttribute("isCreate", false); // Đánh dấu là update
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                Date dob = sdf.parse(dobStr);
                HumanDTO human = new HumanDTO(humanId, humanName, dob, gender, typeId,
                        userHuman, passHuman, roleParam, isActive);
                request.setAttribute("human", human);
                List<HumanTypeDTO> types = typeDAO.getAllTypes();
                request.setAttribute("types", types);
                request.getRequestDispatcher("/form.jsp").forward(request, response);
                return;
            }

            // Kiểm tra username không trùng
            if (!userHuman.equals(currentHuman.getUserHuman()) && humanDAO.checkUsername(userHuman)) {
                request.setAttribute("error", "Username already exists! Please choose another username.");
                request.setAttribute("isCreate", false); // Đánh dấu là update
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                Date dob = sdf.parse(dobStr);
                HumanDTO human = new HumanDTO(humanId, humanName, dob, gender, typeId,
                        userHuman, passHuman, roleParam, isActive);
                request.setAttribute("human", human);
                List<HumanTypeDTO> types = typeDAO.getAllTypes();
                request.setAttribute("types", types);
                request.getRequestDispatcher("/form.jsp").forward(request, response);
                return;
            }

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Date dob = sdf.parse(dobStr);

            HumanDTO human = new HumanDTO(humanId, humanName, dob, gender, typeId,
                    userHuman, passHuman, roleParam, isActive);

            boolean success = humanDAO.updateHuman(human);

            if (success) {
                session.setAttribute("message", "User updated successfully!");
            } else {
                session.setAttribute("error", "Failed to update user!");
            }
        } catch (ParseException | NumberFormatException e) {
            request.setAttribute("error", "Invalid input: " + e.getMessage());
            try {
                int humanId = Integer.parseInt(request.getParameter("humanId"));
                HumanDTO human = humanDAO.getHumanById(humanId);
                request.setAttribute("human", human);
                request.setAttribute("isCreate", false);
            } catch (Exception ex) {
                // Nếu lỗi khi parse humanId, chuyển về create form
                int nextId = humanDAO.getNextHumanId();
                request.setAttribute("nextId", nextId);
                request.setAttribute("isCreate", true);
            }
            List<HumanTypeDTO> types = typeDAO.getAllTypes();
            request.setAttribute("types", types);
            request.getRequestDispatcher("/form.jsp").forward(request, response);
            return;
        }

        response.sendRedirect(request.getContextPath() + "/human?action=list");
    }

    private void deleteHuman(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        String role = (String) session.getAttribute("role");

        if (!"adm".equals(role)) {
            session.setAttribute("error", "Only administrators can delete users!");
            response.sendRedirect(request.getContextPath() + "/human?action=list");
            return;
        }

        int humanId = Integer.parseInt(request.getParameter("id"));
        boolean success = humanDAO.deleteHuman(humanId);

        if (success) {
            session.setAttribute("message", "User deleted successfully!");
        } else {
            session.setAttribute("error", "Failed to delete user!");
        }

        response.sendRedirect(request.getContextPath() + "/human?action=list");
    }

    private void activateHuman(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        String role = (String) session.getAttribute("role");

        if (!"adm".equals(role)) {
            session.setAttribute("error", "Only administrators can activate/lock accounts!");
            response.sendRedirect(request.getContextPath() + "/human?action=list");
            return;
        }

        int humanId = Integer.parseInt(request.getParameter("id"));
        boolean isActive = "true".equals(request.getParameter("status"));

        boolean success = humanDAO.updateStatus(humanId, isActive);

        if (success) {
            if (isActive) {
                HumanDTO human = humanDAO.getHumanById(humanId);
                if (human != null) {
                    humanDAO.resetFailedLoginAttempts(human.getUserHuman());
                }
            }
            session.setAttribute("message", isActive ? "Account activated successfully!" : "Account locked successfully!");
        } else {
            session.setAttribute("error", "Failed to update account status!");
        }

        response.sendRedirect(request.getContextPath() + "/human?action=list");
    }
}
