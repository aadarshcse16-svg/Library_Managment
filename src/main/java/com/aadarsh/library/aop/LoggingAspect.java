package com.aadarsh.library.aop;
import org.aspectj.lang.*;
import org.aspectj.lang.annotation.*;
import org.slf4j.*;
import org.springframework.stereotype.Component;
@Aspect @Component
public class LoggingAspect {
  private static final Logger log = LoggerFactory.getLogger(LoggingAspect.class);
  @Around("execution(* com.aadarsh.library.service..*(..))")
  public Object time(ProceedingJoinPoint p) throws Throwable {
    long start=System.nanoTime();
    try { return p.proceed(); }
    finally { log.info("{} took {} ms", p.getSignature().toShortString(), (System.nanoTime()-start)/1_000_000); }
  }
  @AfterThrowing(pointcut="execution(* com.aadarsh.library.service..*(..))", throwing="ex")
  public void failed(JoinPoint p, Exception ex){ log.warn("{} failed: {}", p.getSignature().toShortString(), ex.getMessage()); }
}
