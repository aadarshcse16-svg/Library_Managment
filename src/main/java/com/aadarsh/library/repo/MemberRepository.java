package com.aadarsh.library.repo;
import com.aadarsh.library.model.*;
import org.springframework.data.jpa.repository.*;
import java.util.*;
public interface MemberRepository extends JpaRepository<Member,Long> { Optional<Member> findByEmail(String email); }
