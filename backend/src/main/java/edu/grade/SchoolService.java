package edu.grade;

import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SchoolService {
  private final SchoolMapper db;
  private final UserMapper users;
  private final AccountService accounts;

  public SchoolService(SchoolMapper db, UserMapper users, AccountService accounts) {
    this.db = db;
    this.users = users;
    this.accounts = accounts;
  }

  public Object all() {
    return Map.of(
        "major",
        db.majors(),
        "classes",
        db.classes(),
        "student",
        db.students(),
        "teacher",
        db.teachers(),
        "course",
        db.courses());
  }

  private void required(Map<String, Object> d, String... fields) {
    for (String field : fields) {
      if (d.get(field) == null || d.get(field).toString().isBlank())
        throw new IllegalArgumentException("请填写所有必填项");
      if (d.get(field) instanceof String value) d.put(field, value.trim());
    }
  }

  @Transactional
  public void save(String kind, Map<String, Object> d) {
    boolean add = d.get("id") == null;
    int count = 1;
    if (!kind.equals("tasks")) required(d, "name");
    if (add && (kind.equals("student") || kind.equals("teacher"))) {
      required(d, "username");
      if (!d.get("username").toString().matches("[a-zA-Z0-9_-]{3,24}"))
        throw new IllegalArgumentException("账号须为 3 至 24 位字母、数字、下划线或短横线");
      accounts.create(d, kind);
    }
    switch (kind) {
      case "major" -> {
        if (add) db.addMajor(d);
        else count = db.editMajor(d);
      }
      case "classes" -> {
        required(d, "majorId", "yearNo");
        if (!d.get("yearNo").toString().matches("20[0-9]{2}"))
          throw new IllegalArgumentException("请填写四位入学年份");
        if (add) db.addClass(d);
        else count = db.editClass(d);
      }
      case "course" -> {
        required(d, "code", "credit");
        if (!d.get("credit").toString().matches("[0-9]{1,2}([.][0-9])?")
            || Double.parseDouble(d.get("credit").toString()) <= 0)
          throw new IllegalArgumentException("学分须大于零，最多一位小数");
        if (add) db.addCourse(d);
        else count = db.editCourse(d);
      }
      case "teacher" -> {
        required(d, "title");
        if (add) db.addTeacher(d);
        else count = db.editTeacher(d);
      }
      case "student" -> {
        required(d, "classId", "gender");
        if (add) db.addStudent(d);
        else {
          int id = Integer.parseInt(d.get("id").toString());
          if (!Objects.equals(db.classOf(id), d.get("classId")) && db.history(id) > 0)
            throw new IllegalArgumentException("学生已有成绩记录，不能直接调班");
          count = db.editStudent(d);
        }
      }
      case "tasks" -> {
        required(d, "semester", "teacherId", "classId", "courseId");
        String term = d.get("semester").toString();
        if (!term.matches("20[0-9]{2}-20[0-9]{2}-[12]")
            || Integer.parseInt(term.substring(0, 4)) + 1 != Integer.parseInt(term.substring(5, 9)))
          throw new IllegalArgumentException("学期格式示例 2026-2027-1");
        if (add) db.addTask(d);
        else {
          db.clearBlank(Integer.parseInt(d.get("id").toString()));
          count = db.editTask(d);
        }
      }
      default -> throw new IllegalArgumentException("无效类型");
    }
    if (count == 0) throw new IllegalArgumentException("记录不存在或已有成绩，无法更改");
  }

  @Transactional
  public void remove(String kind, int id) {
    int count =
        switch (kind) {
          case "major" -> db.removeMajor(id);
          case "classes" -> db.removeClass(id);
          case "course" -> db.removeCourse(id);
          case "teacher" -> users.remove(Optional.ofNullable(db.teacherUser(id)).orElse(-1));
          case "student" -> users.remove(Optional.ofNullable(db.studentUser(id)).orElse(-1));
          case "tasks" -> {
            db.clearBlank(id);
            yield db.removeTask(id);
          }
          default -> 0;
        };
    if (count == 0) throw new IllegalArgumentException("记录不存在或已发布");
  }
}
