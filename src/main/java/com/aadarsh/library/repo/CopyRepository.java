package com.aadarsh.library.repo;
import com.aadarsh.library.model.*;
import org.springframework.data.jpa.repository.*;
import java.util.*;
import jakarta.persistence.LockModeType;
public interface CopyRepository extends JpaRepository<BookCopy,Long> {
  @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select c from BookCopy c where c.id = :id")
  Optional<BookCopy> lockById(@org.springframework.data.repository.query.Param("id") Long id);
}
