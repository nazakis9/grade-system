package edu.grade;

import jakarta.servlet.http.HttpSession;
import java.util.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
public class SchoolController {
  private final AccountService accounts;
  private final SchoolService school;

  public SchoolController(AccountService accounts, SchoolService school) {
    this.accounts = accounts;
    this.school = school;
  }

  @GetMapping
  public Object all(HttpSession session) {
    accounts.admin(session);
    return school.all();
  }

  @PostMapping("/{kind}")
  public void save(
      @PathVariable String kind, @RequestBody Map<String, Object> data, HttpSession session) {
    accounts.admin(session);
    school.save(kind, data);
  }

  @DeleteMapping("/{kind}/{id}")
  public void delete(@PathVariable String kind, @PathVariable int id, HttpSession session) {
    accounts.admin(session);
    school.remove(kind, id);
  }
}
