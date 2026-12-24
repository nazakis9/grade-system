package edu.grade;

import java.util.*;
import org.apache.ibatis.annotations.*;

@Mapper
public interface GradeMapper {
  // 三种角色共用课程查询，学生只能看到自己班级或已有本人记录的课程。
  @Select(
      """
      SELECT a.id,a.class_id classId,a.teacher_id teacherId,a.course_id courseId,
          a.semester,a.published,c.name courseName,c.credit,b.name className,t.name teacherName,
          (SELECT COUNT(*) FROM student x WHERE x.class_id=b.id) classSize,g.usual,g.exam,g.total
      FROM teaching_task a
      JOIN course c ON c.id=a.course_id JOIN school_class b ON b.id=a.class_id
      JOIN teacher t ON a.teacher_id=t.id
      LEFT JOIN student s ON s.user_id=#{uid}
      LEFT JOIN grade g ON g.task_id=a.id AND g.student_id=s.id AND a.published=1
      WHERE #{role}='admin' OR t.user_id=#{uid} OR s.class_id=a.class_id OR g.id IS NOT NULL
      ORDER BY a.semester DESC,a.published,a.id
      """)
  List<Map<String, Object>> tasks(int uid, String role);

  @Select(
      """
      SELECT a.id,a.published,t.user_id ownerId FROM teaching_task a
      JOIN teacher t ON t.id=a.teacher_id WHERE a.id=#{id} FOR UPDATE
      """)
  Map<String, Object> lock(int id);

  @Select(
      """
      SELECT s.id studentId,u.username,s.name,g.usual,g.exam,g.total
      FROM teaching_task a JOIN student s ON s.class_id=a.class_id
      JOIN sys_user u ON s.user_id=u.id
      LEFT JOIN grade g ON g.task_id=a.id AND g.student_id=s.id
      WHERE a.id=#{id} AND (a.published=0 OR g.id IS NOT NULL) ORDER BY u.username
      """)
  List<Map<String, Object>> roster(int id);

  @Insert(
      """
      INSERT INTO grade(task_id,student_id,usual,exam) VALUES(#{task},#{student},#{usual},#{exam})
      ON DUPLICATE KEY UPDATE usual=#{usual},exam=#{exam}
      """)
  void put(int task, int student, Integer usual, Integer exam);

  @Update("UPDATE teaching_task SET published=1 WHERE id=#{id}")
  void publish(int id);
}
