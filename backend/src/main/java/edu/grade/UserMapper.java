package edu.grade;

import java.util.Map;
import org.apache.ibatis.annotations.*;

@Mapper
public interface UserMapper {
  @Select("SELECT * FROM sys_user WHERE username=#{username}")
  Map<String, Object> byName(String username);

  @Select(
      """
      SELECT u.id,u.username,u.role,coalesce(s.name,t.name,'教务管理员') AS name,
             coalesce(c.name,t.title,'教务处') AS info
      FROM sys_user u LEFT JOIN student s ON s.user_id=u.id
      LEFT JOIN school_class c ON s.class_id=c.id
      LEFT JOIN teacher t ON t.user_id=u.id WHERE u.id=#{id}
      """)
  Map<String, Object> profile(int id);

  @Insert("INSERT INTO sys_user(username,pwd,role) VALUES(#{username},#{pwd},#{role})")
  @Options(useGeneratedKeys = true, keyProperty = "uid")
  void create(Map<String, Object> data);

  @Update("UPDATE sys_user SET pwd=#{hash} WHERE id=#{uid}")
  void password(int uid, String hash);

  @Delete("DELETE FROM sys_user WHERE id=#{uid}")
  int remove(int uid);
}
