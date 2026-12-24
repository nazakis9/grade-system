package edu.grade;

import jakarta.servlet.http.HttpSession;
import java.util.Map;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AccountService {
  private final UserMapper users;
  private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

  public AccountService(UserMapper users) {
    this.users = users;
  }

  public Map<String, Object> current(HttpSession session) {
    Integer id = (Integer) session.getAttribute("uid");
    var user = id == null ? null : users.profile(id);
    if (user == null) throw new SecurityException();
    return user;
  }

  public void admin(HttpSession session) {
    if (!"admin".equals(current(session).get("role"))) throw new SecurityException();
  }

  public int verify(String username, String password) {
    var user = users.byName(username);
    if (user == null || password == null || !encoder.matches(password, (String) user.get("pwd")))
      throw new IllegalArgumentException("账号或密码错误");
    return (int) user.get("id");
  }

  public void create(Map<String, Object> data, String role) {
    data.put("role", role);
    data.put("pwd", encoder.encode("123456"));
    users.create(data);
  }

  public void change(HttpSession session, String oldPwd, String newPwd) {
    int id = verify((String) current(session).get("username"), oldPwd);
    if (newPwd == null || newPwd.isBlank() || newPwd.length() < 6 || newPwd.length() > 20)
      throw new IllegalArgumentException("新密码须为 6 到 20 位");
    users.password(id, encoder.encode(newPwd));
    session.invalidate();
  }
}
