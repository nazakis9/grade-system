package edu.grade;

import java.util.*;
import org.apache.ibatis.annotations.*;

@Mapper
public interface SchoolMapper {
  @Select("SELECT id,name FROM major ORDER BY id DESC")
  List<Map<String, Object>> majors();

  @Select(
      "SELECT c.id,c.name,c.major_id majorId,c.year_no yearNo,m.name majorName FROM school_class c"
          + " JOIN major m ON c.major_id=m.id ORDER BY c.id DESC")
  List<Map<String, Object>> classes();

  @Select(
      "SELECT s.id,s.name,s.gender,s.class_id classId,c.name className,u.username FROM student s"
          + " JOIN sys_user u ON s.user_id=u.id JOIN school_class c ON s.class_id=c.id ORDER BY"
          + " s.id DESC")
  List<Map<String, Object>> students();

  @Select(
      "SELECT t.id,t.name,t.title,u.username FROM teacher t JOIN sys_user u ON u.id=t.user_id ORDER"
          + " BY t.id DESC")
  List<Map<String, Object>> teachers();

  @Select("SELECT * FROM course ORDER BY id DESC")
  List<Map<String, Object>> courses();

  @Insert("INSERT INTO major(name) VALUES(#{name})")
  void addMajor(Map<String, Object> d);

  @Update("UPDATE major SET name=#{name} WHERE id=#{id}")
  int editMajor(Map<String, Object> d);

  @Insert("INSERT INTO school_class(name,major_id,year_no) VALUES(#{name},#{majorId},#{yearNo})")
  void addClass(Map<String, Object> d);

  @Update(
      "UPDATE school_class SET name=#{name},major_id=#{majorId},year_no=#{yearNo} WHERE id=#{id}")
  int editClass(Map<String, Object> d);

  @Insert("INSERT INTO course(name,code,credit) VALUES(#{name},#{code},#{credit})")
  void addCourse(Map<String, Object> d);

  @Update("UPDATE course SET name=#{name},code=#{code},credit=#{credit} WHERE id=#{id}")
  int editCourse(Map<String, Object> d);

  @Insert("INSERT INTO teacher(name,user_id,title) VALUES(#{name},#{uid},#{title})")
  void addTeacher(Map<String, Object> d);

  @Update("UPDATE teacher SET name=#{name},title=#{title} WHERE id=#{id}")
  int editTeacher(Map<String, Object> d);

  @Insert(
      "INSERT INTO student(name,user_id,gender,class_id)"
          + " VALUES(#{name},#{uid},#{gender},#{classId})")
  void addStudent(Map<String, Object> d);

  @Update("UPDATE student SET name=#{name},gender=#{gender},class_id=#{classId} WHERE id=#{id}")
  int editStudent(Map<String, Object> d);

  @Select("SELECT COUNT(*) FROM grade WHERE student_id=#{id}")
  int history(int id);

  @Select("SELECT class_id FROM student WHERE id=#{id}")
  Integer classOf(int id);

  @Select("SELECT user_id FROM student WHERE id=#{id}")
  Integer studentUser(int id);

  @Select("SELECT user_id FROM teacher WHERE id=#{id}")
  Integer teacherUser(int id);

  @Delete("DELETE FROM major WHERE id=#{id}")
  int removeMajor(int id);

  @Delete("DELETE FROM school_class WHERE id=#{id}")
  int removeClass(int id);

  @Delete("DELETE FROM course WHERE id=#{id}")
  int removeCourse(int id);

  @Delete("DELETE FROM teaching_task WHERE id=#{id} AND published=0")
  int removeTask(int id);

  @Insert(
      "INSERT INTO teaching_task(semester,class_id,teacher_id,course_id)"
          + " VALUES(#{semester},#{classId},#{teacherId},#{courseId})")
  void addTask(Map<String, Object> d);

  @Update(
      "UPDATE teaching_task SET"
          + " semester=#{semester},class_id=#{classId},teacher_id=#{teacherId},course_id=#{courseId}"
          + " WHERE id=#{id} AND published=0 AND NOT EXISTS(SELECT 1 FROM grade WHERE"
          + " task_id=#{id})")
  int editTask(Map<String, Object> d);

  @Delete("DELETE FROM grade WHERE task_id=#{id} AND usual IS NULL AND exam IS NULL")
  void clearBlank(int id);
}
