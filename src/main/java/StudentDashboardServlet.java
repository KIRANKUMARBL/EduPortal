import java.io.*;
import java.sql.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
@WebServlet("/StudentDashboardServlet")
public class StudentDashboardServlet extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || !"student".equals(session.getAttribute("role"))) {
            response.sendRedirect("login.html");
            return;
        }

        int studentId = (int) session.getAttribute("userId");
        String subjectFilter = request.getParameter("subject");
        String semesterFilter = request.getParameter("semester");

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();
        out.println("<h2>Welcome " + session.getAttribute("name") + " (Student)</h2>");
        out.println("<a href='LogoutServlet'>Logout</a><hr>");

        try (Connection con = DBConnection.getConnection()) {
            // Attendance Table
            out.println("<h3>Attendance</h3>");
            String attQuery = "SELECT * FROM Attendance WHERE student_id=?";
            if (subjectFilter != null && !subjectFilter.isEmpty()) attQuery += " AND subject=?";
            PreparedStatement ps = con.prepareStatement(attQuery);
            ps.setInt(1, studentId);
            if (subjectFilter != null && !subjectFilter.isEmpty()) ps.setString(2, subjectFilter);
            ResultSet rs = ps.executeQuery();
            out.println("<table border='1'><tr><th>Subject</th><th>Date</th><th>Status</th></tr>");
            while (rs.next()) {
                out.println("<tr><td>" + rs.getString("subject") + "</td><td>" + rs.getDate("date") + "</td><td>" + rs.getString("status") + "</td></tr>");
            }
            out.println("</table>");

            // Marks Table
            out.println("<h3>Marks</h3>");
            String marksQuery = "SELECT * FROM Marks WHERE student_id=?";
            if (subjectFilter != null && !subjectFilter.isEmpty()) marksQuery += " AND subject=?";
            if (semesterFilter != null && !semesterFilter.isEmpty()) marksQuery += " AND semester=?";
            ps = con.prepareStatement(marksQuery);
            ps.setInt(1, studentId);
            int index = 2;
            if (subjectFilter != null && !subjectFilter.isEmpty()) ps.setString(index++, subjectFilter);
            if (semesterFilter != null && !semesterFilter.isEmpty()) ps.setInt(index++, Integer.parseInt(semesterFilter));
            rs = ps.executeQuery();
            out.println("<table border='1'><tr><th>Subject</th><th>Semester</th><th>Marks</th></tr>");
            while (rs.next()) {
                out.println("<tr><td>" + rs.getString("subject") + "</td><td>" + rs.getInt("semester") + "</td><td>" + rs.getInt("marks") + "</td></tr>");
            }
            out.println("</table>");

            // Timetable Table
            out.println("<h3>TimeTable</h3>");
            ps = con.prepareStatement("SELECT * FROM TimeTable WHERE teacher_id IN (SELECT user_id FROM Users WHERE role='teacher')");
            rs = ps.executeQuery();
            out.println("<table border='1'><tr><th>Day</th><th>Period</th><th>Subject</th></tr>");
            while (rs.next()) {
                out.println("<tr><td>" + rs.getString("day") + "</td><td>" + rs.getString("period") + "</td><td>" + rs.getString("subject") + "</td></tr>");
            }
            out.println("</table>");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
