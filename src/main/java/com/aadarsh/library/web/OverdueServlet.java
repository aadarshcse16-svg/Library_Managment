package com.aadarsh.library.web;
import com.aadarsh.library.repo.OverdueReportDao;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import java.io.IOException;
public class OverdueServlet extends HttpServlet {
  private final transient OverdueReportDao dao;
  public OverdueServlet(OverdueReportDao dao){this.dao=dao;}
  @Override protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
    try {
      var rows = dao.findOverdue(java.time.LocalDate.now());
      res.setContentType("text/csv;charset=UTF-8");
      res.getWriter().println("email,title,due_on");
      for (String[] r : rows) res.getWriter().println(csv(r[0])+","+csv(r[1])+","+r[2]);
    } catch (java.sql.SQLException e) { throw new ServletException(e); }
  }
  private String csv(String s){
    if (s.matches("^[=+\\-@].*")) s="'"+s; // block spreadsheet formula injection
    return "\""+s.replace("\"","\"\"")+"\"";
  }
}
