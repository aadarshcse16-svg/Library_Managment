package com.aadarsh.library.repo;
import java.sql.*;
import java.util.*;
import javax.sql.DataSource;
import org.springframework.stereotype.Repository;
/** Plain JDBC on purpose: a reporting join without entity overhead. */
@Repository
public class OverdueReportDao {
  private final DataSource ds;
  public OverdueReportDao(DataSource ds){this.ds=ds;}
  public List<String[]> findOverdue(java.time.LocalDate today) throws SQLException {
    String sql = "SELECT m.email, b.title, l.due_on FROM loans l JOIN members m ON m.id=l.member_id " +
      "JOIN copies c ON c.id=l.copy_id JOIN books b ON b.id=c.book_id " +
      "WHERE l.returned_on IS NULL AND l.due_on < ? ORDER BY l.due_on";
    try (Connection con=ds.getConnection(); PreparedStatement ps=con.prepareStatement(sql)) {
      ps.setDate(1, java.sql.Date.valueOf(today));
      try (ResultSet rs=ps.executeQuery()) {
        List<String[]> rows=new ArrayList<>();
        while(rs.next()) rows.add(new String[]{rs.getString(1), rs.getString(2), rs.getString(3)});
        return rows;
      }
    }
  }
}
