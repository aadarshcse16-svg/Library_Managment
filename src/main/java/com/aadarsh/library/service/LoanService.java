package com.aadarsh.library.service;
import com.aadarsh.library.model.*;
import com.aadarsh.library.repo.*;
import java.time.*;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
@Service
public class LoanService {
  private final CopyRepository copies; private final LoanRepository loans;
  private final MemberRepository members; private final FinePolicy policy; private final Clock clock;
  public LoanService(CopyRepository c, LoanRepository l, MemberRepository m, FinePolicy p, Clock clock){
    copies=c; loans=l; members=m; policy=p; this.clock=clock; }
  /** The row lock makes concurrent issues of one copy queue up: lock first, then check. */
  @Transactional(isolation=Isolation.READ_COMMITTED)
  public Loan issue(Long copyId, Long memberId) {
    BookCopy copy = copies.lockById(copyId).orElseThrow();
    if (loans.existsByCopyIdAndReturnedOnIsNull(copyId)) throw new IllegalStateException("Copy already issued");
    return loans.save(new Loan(copy, members.findById(memberId).orElseThrow(), LocalDate.now(clock)));
  }
  @Transactional
  public Loan giveBack(Long loanId) {
    Loan loan = loans.lockById(loanId).orElseThrow();
    if (loan.getReturnedOn()!=null) throw new IllegalStateException("Already returned");
    LocalDate today = LocalDate.now(clock);
    loan.close(today, policy.fine(loan.getDueOn(), today));
    return loan;
  }
  @Transactional(readOnly=true)
  public List<Loan> loansOf(String email){ return loans.findByMemberEmail(email); }
}
