import java.io.*;
import java.sql.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/AdminDashboardServlet")
public class AdminDashboardServlet extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || !"admin".equals(session.getAttribute("role"))) {
            response.sendRedirect("login.html");
            return;
        }

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();
        out.println("<h2>Welcome " + session.getAttribute("name") + " (Admin)</h2>");
        out.println("<a href='LogoutServlet'>Logout</a><hr>");

        out.println("<h3>Add New User</h3>");
        out.println("<form method='post'>");
        out.println("Name: <input type='text' name='name' required>");
        out.println(" Email: <input type='email' name='email' required>");
        out.println(" Password: <input type='password' name='password' required>");
        out.println(" Mobile: <input type='text' name='mobile' required>");
        out.println(" Role: <select name='role'><option value='student'>Student</option><option value='teacher'>Teacher</option></select>");
        out.println("<button type='submit' name='action' value='add'>Add User</button></form><hr>");

        // Display all users
        try (Connection con = DBConnection.getConnection()) {
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM Users");
            out.println("<h3>All Users</h3>");
            out.println("<table border='1'><tr><th>ID</th><th>Name</th><th>Email</th><th>Role</th><th>Mobile</th><th>Action</th></tr>");
            while (rs.next()) {
                out.println("<tr><td>" + rs.getInt("user_id") + "</td>");
                out.println("<td>" + rs.getString("name") + "</td>");
                out.println("<td>" + rs.getString("email") + "</td>");
                out.println("<td>" + rs.getString("role") + "</td>");
                out.println("<td>" + rs.getString("mobile") + "</td>");
                out.println("<td><a href='AdminDashboardServlet?action=delete&id=" + rs.getInt("user_id") + "'>Delete</a></td></tr>");
            }
            out.println("</table>");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");

        try (Connection con = DBConnection.getConnection()) {
            if ("add".equals(action)) {
                PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO Users(name,email,password,role,mobile) VALUES(?,?,?,?,?)");
                ps.setString(1, request.getParameter("name"));
                ps.setString(2, request.getParameter("email"));
                ps.setString(3, request.getParameter("password"));
                ps.setString(4, request.getParameter("role"));
                ps.setString(5, request.getParameter("mobile"));
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        response.sendRedirect("AdminDashboardServlet");
    }

    protected void doDelete(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Optional if using AJAX or form with method=POST to delete
    }
}
