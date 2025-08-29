package com.example.bfhl_sql_bot;

// Holds the final SQL string(s).
public class SqlLibrary {
  // Question 1 (Odd): per your SQL PDF—get highest salary (not on day 1) + name, age, department:contentReference[oaicite:5]{index=5}
  public static String question1FinalSqlMySql() {
    return """
      SELECT 
          p.AMOUNT AS SALARY,
          CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) AS NAME,
          TIMESTAMPDIFF(YEAR, e.DOB, CURDATE()) AS AGE,
          d.DEPARTMENT_NAME
      FROM PAYMENTS p
      JOIN EMPLOYEE e ON p.EMP_ID = e.EMP_ID
      JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID
      WHERE DAY(p.PAYMENT_TIME) <> 1
      ORDER BY p.AMOUNT DESC
      LIMIT 1;
    """;
  }
}
