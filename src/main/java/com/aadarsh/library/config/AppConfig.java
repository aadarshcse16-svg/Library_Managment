package com.aadarsh.library.config;
import com.aadarsh.library.model.Member;
import com.aadarsh.library.repo.*;
import com.aadarsh.library.web.OverdueServlet;
import java.time.Clock;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.*;
import org.springframework.security.crypto.password.PasswordEncoder;
@Configuration
public class AppConfig {
  @Bean Clock clock(){ return Clock.systemDefaultZone(); }
  @Bean ServletRegistrationBean<OverdueServlet> overdue(OverdueReportDao dao){
    return new ServletRegistrationBean<>(new OverdueServlet(dao), "/admin/overdue.csv");
  }
  @Bean CommandLineRunner admin(MemberRepository m, PasswordEncoder e, @Value("${app.admin-password}") String pw){
    return a -> { if (m.findByEmail("admin@library.local").isEmpty())
      m.save(new Member("Librarian","admin@library.local", e.encode(pw), "ADMIN")); };
  }
}
