package com.aadarsh.library.web;
import com.aadarsh.library.repo.BookRepository;
import com.aadarsh.library.service.LoanService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
@Controller
public class PageController {
  private final BookRepository books; private final LoanService loans;
  public PageController(BookRepository b, LoanService l){books=b; loans=l;}
  @GetMapping({"/","/books"}) public String books(Model m, java.security.Principal p){
    m.addAttribute("books", books.findAll()); m.addAttribute("loans", loans.loansOf(p.getName()));
    return "books";
  }
}
