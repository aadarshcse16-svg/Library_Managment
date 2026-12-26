package com.aadarsh.library.repo;
import com.aadarsh.library.model.*;
import org.springframework.data.jpa.repository.*;
import java.util.*;
import jakarta.persistence.LockModeType;
public interface LoanRepository extends JpaRepository<Loan,Long> {
  boolean existsByCopyIdAndReturnedOnIsNull(Long copyId);
  @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select l from Loan l where l.id = :id")
  Optional<Loan> lockById(@org.springframework.data.repository.query.Param("id") Long id);
  @EntityGraph(attributePaths="copy.book") List<Loan> findByMemberEmail(String email);
}
