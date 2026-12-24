package edu.grade;

import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice
public class Errors {
  @ExceptionHandler({IllegalArgumentException.class, DataIntegrityViolationException.class})
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public Map<String, String> badInput(Exception ex) {
    String msg = "存在关联记录或数据不符合要求，请检查后再操作";
    if (ex instanceof DuplicateKeyException) msg = "账号、名称、编号或教学安排重复";
    if (ex instanceof IllegalArgumentException) msg = ex.getMessage();
    return Map.of("message", msg);
  }

  @ExceptionHandler(SecurityException.class)
  @ResponseStatus(HttpStatus.FORBIDDEN)
  public Map<String, String> denied() {
    return Map.of("message", "没有访问权限");
  }
}
