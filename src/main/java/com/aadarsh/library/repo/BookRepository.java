package com.aadarsh.library.repo;
import com.aadarsh.library.model.*;
import org.springframework.data.jpa.repository.*;
import java.util.*;
public interface BookRepository extends JpaRepository<Book,Long> {}
