package edu.grade;

import jakarta.servlet.http.*;
import java.util.Map;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class AccountController {
  private final AccountService accounts;

  public AccountController(AccountService accounts) {
    this.accounts = accounts;
  }

  @PostMapping("/login")
  public Map<String, Object> login(@RequestBody Map<String, String> data, HttpServletRequest req) {
    int id = accounts.verify(data.get("username"), data.get("password"));
    if (req.getSession(false) != null) req.getSession().invalidate();
    HttpSession session = req.getSession(true);
    session.setAttribute("uid", id);
    return accounts.current(session);
  }

  @GetMapping("/me")
  public Map<String, Object> me(HttpSession session) {
    return accounts.current(session);
  }

  @PostMapping("/password")
  public void change(@RequestBody Map<String, String> data, HttpSession session) {
    accounts.change(session, data.get("oldPwd"), data.get("newPwd"));
  }

  @PostMapping("/logout")
  public void logout(HttpSession session) {
    session.invalidate();
  }
}
