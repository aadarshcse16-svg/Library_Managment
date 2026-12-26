package com.aadarsh.library;
import com.aadarsh.library.model.*;
import com.aadarsh.library.repo.*;
import com.aadarsh.library.service.LoanService;
import java.util.concurrent.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
@SpringBootTest @AutoConfigureMockMvc
class LibraryIntegrationTest {
  @Autowired MockMvc mvc; @Autowired LoanService service; @Autowired LoanRepository loans;
  @Autowired CopyRepository copies; @Autowired BookRepository books; @Autowired MemberRepository members;

  @Test void issuingNeedsToken() throws Exception {
    mvc.perform(post("/api/loans/1/return")).andExpect(status().isUnauthorized());
  }
  @Test void oneCopyCannotGoToTwoMembers() throws Exception {
    Long copy=copies.save(new BookCopy(books.save(new Book("1","T","A")))).getId();
    Long a=members.save(new Member("a","a@x.com",null,"MEMBER")).getId();
    Long b=members.save(new Member("b","b@x.com",null,"MEMBER")).getId();
    var start=new CountDownLatch(1);
    var pool=Executors.newFixedThreadPool(2);
    for (Long m : new Long[]{a,b}) pool.submit(() -> { start.await(); return service.issue(copy,m); });
    start.countDown(); pool.shutdown(); pool.awaitTermination(10, TimeUnit.SECONDS);
    assertEquals(1, loans.count());
  }
}
