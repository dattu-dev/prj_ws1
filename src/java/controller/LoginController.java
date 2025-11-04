package controller;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.HumanDAO;
import model.HumanDTO;

public class LoginController extends HttpServlet {

    private final HumanDAO humanDAO = new HumanDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        
        if ("logout".equals(action)) {
            HttpSession session = request.getSession(false);
            if (session != null) {
                session.invalidate();
            }
            response.sendRedirect(request.getContextPath() + "/login.jsp");
        } else {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        
        HttpSession session = request.getSession();
        
        Integer sessionFailedAttempts = (Integer) session.getAttribute("sessionFailedAttempts");
        if (sessionFailedAttempts != null && sessionFailedAttempts >= 5) {
            request.setAttribute("error", "Too many failed login attempts. Please wait for session timeout.");
            request.getRequestDispatcher("/login.jsp").forward(request, response);
            return;
        }
        
        HumanDTO user = humanDAO.getHumanByUsername(username);
        
        if (user == null) {
            incrementSessionFailedAttempts(session);
            request.setAttribute("error", "Invalid username or password");
            request.getRequestDispatcher("/login.jsp").forward(request, response);
            return;
        }
        
        if (!user.isActive()) {
            request.setAttribute("error", "Your account is locked. Please contact administrator.");
            request.getRequestDispatcher("/login.jsp").forward(request, response);
            return;
        }
        
        if (user.getPassHuman().equals(password)) {
            session.removeAttribute("sessionFailedAttempts");
            humanDAO.resetFailedLoginAttempts(username);
            
            session.setAttribute("user", user);
            session.setAttribute("username", username);
            session.setAttribute("role", user.getRole());
            
            response.sendRedirect(request.getContextPath() + "/human?action=list");
        } else {
            incrementSessionFailedAttempts(session);
            
            int attempts = humanDAO.getFailedLoginAttempts(username);
            attempts++;
            humanDAO.updateFailedLoginAttempts(username, attempts);
            
            if (attempts >= 3) {
                request.setAttribute("error", "Your account has been locked due to multiple failed login attempts. Please contact administrator.");
            } else {
                request.setAttribute("error", "Invalid username or password. Attempt " + attempts + " of 3.");
            }
            
            request.getRequestDispatcher("/login.jsp").forward(request, response);
        }
    }
    
    private void incrementSessionFailedAttempts(HttpSession session) {
        Integer attempts = (Integer) session.getAttribute("sessionFailedAttempts");
        if (attempts == null) {
            attempts = 0;
        }
        attempts++;
        session.setAttribute("sessionFailedAttempts", attempts);
    }
}
