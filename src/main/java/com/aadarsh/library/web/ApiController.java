package com.aadarsh.library.web;
import com.aadarsh.library.model.*;
import com.aadarsh.library.repo.*;
import com.aadarsh.library.service.LoanService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api")
public class ApiController {
  record Register(@NotBlank String name, @Email @NotBlank String email, @NotNull @Size(min=8,max=72) String password){}
  record Login(String email, String password){}
  record Issue(@NotNull Long copyId, @NotNull Long memberId){}
  record BookDto(Long id, String isbn, String title, String author){}
  record LoanDto(Long id, String title, LocalDate dueOn, LocalDate returnedOn, java.math.BigDecimal fine){}
  private final LoanService service; private final BookRepository books; private final MemberRepository members;
  private final PasswordEncoder enc; private final AuthenticationManager auth; private final JwtEncoder jwt;
  public ApiController(LoanService s, BookRepository b, MemberRepository m, PasswordEncoder e, AuthenticationManager a, JwtEncoder j){
    service=s; books=b; members=m; enc=e; auth=a; jwt=j; }
  @PostMapping("/auth/register") public Map<String,Long> register(@Valid @RequestBody Register r){
    return Map.of("id", members.save(new Member(r.name(), r.email(), enc.encode(r.password()), "MEMBER")).getId());
  }
  @PostMapping("/auth/login") public Map<String,String> login(@RequestBody Login l){
    auth.authenticate(new UsernamePasswordAuthenticationToken(l.email(), l.password()));
    Member m = members.findByEmail(l.email()).orElseThrow();
    var claims = JwtClaimsSet.builder().subject(m.getEmail()).claim("role", m.getRole())
      .issuedAt(Instant.now()).expiresAt(Instant.now().plusSeconds(3600)).build();
    return Map.of("token", jwt.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue());
  }
  @GetMapping("/books") public List<BookDto> books(){
    return books.findAll().stream().map(b -> new BookDto(b.getId(), b.getIsbn(), b.getTitle(), b.getAuthor())).toList();
  }
  @PostMapping("/loans") public Map<String,Long> issue(@Valid @RequestBody Issue i){
    return Map.of("loanId", service.issue(i.copyId(), i.memberId()).getId());
  }
  @PostMapping("/loans/{id}/return") public Map<String,Object> giveBack(@PathVariable("id") Long id){
    return Map.of("fine", service.giveBack(id).getFine());
  }
  @GetMapping("/loans/mine") public List<LoanDto> mine(java.security.Principal p){
    return service.loansOf(p.getName()).stream().map(l -> new LoanDto(l.getId(), l.getCopy().getBook().getTitle(),
      l.getDueOn(), l.getReturnedOn(), l.getFine())).toList();
  }
}
