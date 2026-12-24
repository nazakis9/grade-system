package edu.grade;

import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tasks")
public class GradeController {
  private final GradeService grades;

  public GradeController(GradeService grades) {
    this.grades = grades;
  }

  @GetMapping
  public Object tasks(HttpSession session) {
    return grades.tasks(session);
  }

  @GetMapping("/{id}")
  public Object roster(@PathVariable int id, HttpSession session) {
    return grades.roster(id, session);
  }

  @PostMapping("/{id}")
  public void save(
      @PathVariable int id,
      @RequestBody List<GradeService.Score> scores,
      @RequestParam(defaultValue = "false") boolean publish,
      HttpSession session) {
    grades.save(id, scores, publish, session);
  }

  @GetMapping("/{id}/excel")
  public void export(@PathVariable int id, HttpSession session, HttpServletResponse response)
      throws IOException {
    var rows = grades.roster(id, session);
    try (var book = new XSSFWorkbook()) {
      var sheet = book.createSheet("成绩表");
      String[] headings = {"学号", "姓名", "平时成绩", "期末成绩", "总评成绩"};
      String[] keys = {"username", "name", "usual", "exam", "total"};
      var header = sheet.createRow(0);
      for (int i = 0; i < keys.length; i++) {
        header.createCell(i).setCellValue(headings[i]);
        sheet.setColumnWidth(i, 4500);
      }
      int line = 1;
      for (var data : rows) {
        var row = sheet.createRow(line++);
        for (int i = 0; i < keys.length; i++) {
          Object v = data.get(keys[i]);
          if (v instanceof Number n) row.createCell(i).setCellValue(n.doubleValue());
          else if (v != null) row.createCell(i).setCellValue(v.toString());
        }
      }
      response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
      response.setHeader("Content-Disposition", "attachment; filename=grades-" + id + ".xlsx");
      book.write(response.getOutputStream());
    }
  }
}
