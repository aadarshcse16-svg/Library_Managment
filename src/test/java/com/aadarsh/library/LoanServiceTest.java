package com.aadarsh.library;
import com.aadarsh.library.model.*;
import com.aadarsh.library.repo.*;
import com.aadarsh.library.service.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class LoanServiceTest {
  CopyRepository copies=mock(CopyRepository.class); LoanRepository loans=mock(LoanRepository.class);
  MemberRepository members=mock(MemberRepository.class);
  Clock clock=Clock.fixed(Instant.parse("2026-01-20T10:00:00Z"), ZoneOffset.UTC);
  LoanService service=new LoanService(copies, loans, members, new DailyFinePolicy(), clock);

  @Test void issuesFreeCopy(){
    when(copies.lockById(1L)).thenReturn(Optional.of(mock(BookCopy.class)));
    when(members.findById(2L)).thenReturn(Optional.of(mock(Member.class)));
    when(loans.save(any())).thenAnswer(i -> i.getArgument(0));
    assertEquals(LocalDate.of(2026,2,3), service.issue(1L,2L).getDueOn());
  }
  @Test void rejectsIssuedCopy(){
    when(copies.lockById(1L)).thenReturn(Optional.of(mock(BookCopy.class)));
    when(loans.existsByCopyIdAndReturnedOnIsNull(1L)).thenReturn(true);
    assertThrows(IllegalStateException.class, () -> service.issue(1L,2L));
    verify(loans, never()).save(any());
  }
  @Test void chargesLateReturn(){ // due 15 Jan, returned 20 Jan
    Loan loan=new Loan(null, null, LocalDate.of(2026,1,1));
    when(loans.lockById(9L)).thenReturn(Optional.of(loan));
    assertEquals(BigDecimal.valueOf(25), service.giveBack(9L).getFine());
  }
  @Test void noFineOnDueDate(){
    LocalDate d=LocalDate.of(2026,1,15);
    assertEquals(BigDecimal.ZERO, new DailyFinePolicy().fine(d,d));
  }
}
