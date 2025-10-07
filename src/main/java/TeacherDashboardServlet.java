import java.io.*;
import java.sql.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/TeacherDashboardServlet")
public class TeacherDashboardServlet extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || !"teacher".equals(session.getAttribute("role"))) {
            response.sendRedirect("login.html");
            return;
        }

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();
        out.println("<h2>Welcome " + session.getAttribute("name") + " (Teacher)</h2>");
        out.println("<a href='LogoutServlet'>Logout</a><hr>");

        out.println("<h3>Mark Attendance</h3>");
        out.println("<form method='post'>");
        out.println("Student ID: <input type='number' name='student_id' required>");
        out.println(" Subject: <input type='text' name='subject' required>");
        out.println(" Status: <select name='status'><option>Present</option><option>Absent</option></select>");
        out.println(" Date: <input type='date' name='date' required>");
        out.println("<button type='submit' name='action' value='attendance'>Mark</button></form><hr>");

        out.println("<h3>Enter Marks</h3>");
        out.println("<form method='post'>");
        out.println("Student ID: <input type='number' name='student_id' required>");
        out.println(" Subject: <input type='text' name='subject' required>");
        out.println(" Semester: <input type='number' name='semester' required>");
        out.println(" Marks: <input type='number' name='marks' required>");
        out.println("<button type='submit' name='action' value='marks'>Submit</button></form><hr>");

        out.println("<h3>Manage Timetable</h3>");
        out.println("<form method='post'>");
        out.println("Day: <input type='text' name='day' required>");
        out.println(" Period: <input type='text' name='period' required>");
        out.println(" Subject: <input type='text' name='subject' required>");
        out.println("<button type='submit' name='action' value='timetable'>Add</button></form>");
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || !"teacher".equals(session.getAttribute("role"))) {
            response.sendRedirect("login.html");
            return;
        }

        int teacherId = (int) session.getAttribute("userId");
        String action = request.getParameter("action");

        try (Connection con = DBConnection.getConnection()) {
            if ("attendance".equals(action)) {
                PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO Attendance(student_id,subject,status,date) VALUES(?,?,?,?)");
                ps.setInt(1, Integer.parseInt(request.getParameter("student_id")));
                ps.setString(2, request.getParameter("subject"));
                ps.setString(3, request.getParameter("status"));
                ps.setDate(4, Date.valueOf(request.getParameter("date")));
                ps.executeUpdate();
            } else if ("marks".equals(action)) {
                PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO Marks(student_id,subject,semester,marks) VALUES(?,?,?,?)");
                ps.setInt(1, Integer.parseInt(request.getParameter("student_id")));
                ps.setString(2, request.getParameter("subject"));
                ps.setInt(3, Integer.parseInt(request.getParameter("semester")));
                ps.setInt(4, Integer.parseInt(request.getParameter("marks")));
                ps.executeUpdate();
            } else if ("timetable".equals(action)) {
                PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO TimeTable(teacher_id,day,period,subject) VALUES(?,?,?,?)");
                ps.setInt(1, teacherId);
                ps.setString(2, request.getParameter("day"));
                ps.setString(3, request.getParameter("period"));
                ps.setString(4, request.getParameter("subject"));
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        response.sendRedirect("TeacherDashboardServlet");
    }
}
