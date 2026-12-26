package com.aadarsh.library.model;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
@Entity @Table(name="loans")
public class Loan {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
  @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="copy_id") BookCopy copy;
  @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="member_id") Member member;
  LocalDate issuedOn, dueOn, returnedOn;
  @Column(precision=8, scale=2) BigDecimal fine;
  protected Loan() {}
  public Loan(BookCopy c, Member m, LocalDate today){copy=c; member=m; issuedOn=today; dueOn=today.plusDays(14);}
  public void close(LocalDate on, BigDecimal f){returnedOn=on; fine=f;}
  public Long getId(){return id;} public BookCopy getCopy(){return copy;}
  public LocalDate getDueOn(){return dueOn;} public LocalDate getReturnedOn(){return returnedOn;}
  public BigDecimal getFine(){return fine;}
}
