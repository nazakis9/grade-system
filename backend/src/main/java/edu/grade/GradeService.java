package edu.grade;

import jakarta.servlet.http.HttpSession;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GradeService {
  public record Score(int studentId, Integer usual, Integer exam) {}

  private final GradeMapper db;
  private final AccountService accounts;

  public GradeService(GradeMapper db, AccountService accounts) {
    this.db = db;
    this.accounts = accounts;
  }

  public Object tasks(HttpSession session) {
    var user = accounts.current(session);
    return db.tasks((int) user.get("id"), (String) user.get("role"));
  }

  private void check(int id, HttpSession session, boolean write) {
    var user = accounts.current(session);
    var task = db.lock(id);
    if (task == null) throw new IllegalArgumentException("教学任务不存在");
    if (!write && "admin".equals(user.get("role"))) return;
    if (!"teacher".equals(user.get("role")) || !user.get("id").equals(task.get("ownerId")))
      throw new SecurityException();
    if (write && (int) task.get("published") == 1) throw new IllegalArgumentException("已发布成绩不能再修改");
  }

  @Transactional
  public List<Map<String, Object>> roster(int id, HttpSession session) {
    check(id, session, false);
    return db.roster(id);
  }

  private void validate(Integer score) {
    if (score != null && (score < 0 || score > 100))
      throw new IllegalArgumentException("成绩应为 0 至 100 的整数");
  }

  @Transactional
  public void save(int id, List<Score> scores, boolean publish, HttpSession session) {
    check(id, session, true);
    Set<Integer> members = new HashSet<>();
    for (var row : db.roster(id)) members.add((int) row.get("studentId"));
    if (members.isEmpty()) throw new IllegalArgumentException("班级尚无学生");
    for (Score s : scores) {
      if (!members.remove(s.studentId())) throw new IllegalArgumentException("学生不属于该班或重复提交");
      validate(s.usual());
      validate(s.exam());
      if (publish && (s.usual() == null || s.exam() == null))
        throw new IllegalArgumentException("请先补齐全班成绩");
      db.put(id, s.studentId(), s.usual(), s.exam());
    }
    if (!members.isEmpty()) throw new IllegalArgumentException("班级名单发生变化，请刷新后重试");
    if (publish) db.publish(id);
  }
}
