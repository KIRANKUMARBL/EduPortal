import java.io.*;
import java.sql.*;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/LoginServlet")
public class LoginServlet extends HttpServlet {
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String email = request.getParameter("email");
        String password = request.getParameter("password");

        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement("SELECT * FROM Users WHERE email=? AND password=?");
            ps.setString(1, email);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                HttpSession session = request.getSession();
                session.setAttribute("userId", rs.getInt("user_id"));
                session.setAttribute("role", rs.getString("role"));
                session.setAttribute("name", rs.getString("name"));

                String role = rs.getString("role");
                if ("student".equals(role)) response.sendRedirect("StudentDashboardServlet");
                else if ("teacher".equals(role)) response.sendRedirect("TeacherDashboardServlet");
                else if ("admin".equals(role)) response.sendRedirect("AdminDashboardServlet");
            } else {
                response.setContentType("text/html");
                PrintWriter out = response.getWriter();
                out.println("<h3 style='color:red;'>Invalid email or password!</h3>");
                out.println("<a href='login.html'>Try again</a>");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
