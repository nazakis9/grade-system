package edu.grade;

import jakarta.servlet.http.*;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.*;

@SpringBootApplication
public class GradeApplication implements WebMvcConfigurer {
  public static void main(String[] args) {
    SpringApplication.run(GradeApplication.class, args);
  }

  @Override
  public void addInterceptors(InterceptorRegistry registry) {
    registry
        .addInterceptor(
            new HandlerInterceptor() {
              @Override
              public boolean preHandle(
                  HttpServletRequest req, HttpServletResponse res, Object handler) {
                res.setContentType("application/json;charset=UTF-8");
                res.setHeader("Cache-Control", "no-store");
                if (!req.getMethod().equals("GET")
                    && !"grade-ui".equals(req.getHeader("X-Client"))) {
                  res.setStatus(403);
                  return false;
                }
                if (req.getRequestURI().equals("/api/login")) return true;
                HttpSession session = req.getSession(false);
                if (session == null || session.getAttribute("uid") == null) {
                  res.setStatus(401);
                  return false;
                }
                return true;
              }
            })
        .addPathPatterns("/api/**");
  }
}
