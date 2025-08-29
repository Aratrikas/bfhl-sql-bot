package com.example.bfhl_sql_bot;

import com.example.bfhl_sql_bot.dto.FinalQueryRequest;
import com.example.bfhl_sql_bot.dto.WebhookResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class StartupRunner implements CommandLineRunner {

  private final WebClient http;
  private final String name, regNo, email, generateUrl;

  public StartupRunner(
      WebClient.Builder builder,
      @Value("${bfhl.name}") String name,
      @Value("${bfhl.regNo}") String regNo,
      @Value("${bfhl.email}") String email,
      @Value("${endpoints.generate}") String generateUrl) {
    this.http = builder.build();
    this.name = name;
    this.regNo = regNo;
    this.email = email;
    this.generateUrl = generateUrl;
  }

  @Override
  public void run(String... args) {
    // 1) Call Generate Webhook API (from the paper):contentReference[oaicite:6]{index=6}
    var payload = java.util.Map.of(
        "name", name,
        "regNo", regNo,
        "email", email
    );

    WebhookResponse resp = http.post()
        .uri(generateUrl)
        .contentType(MediaType.APPLICATION_JSON)
        .bodyValue(payload)
        .retrieve()
        .bodyToMono(WebhookResponse.class)
        .block();

    if (resp == null || resp.webhook() == null || resp.accessToken() == null) {
      throw new RuntimeException("Failed to get webhook/accessToken from generateWebhook API.");
    }

    // 2) Decide: Odd/Even by last two digits of regNo (paper rule):contentReference[oaicite:7]{index=7}
    String digits = regNo.replaceAll("\\D", "");
    String last2 = digits.length() >= 2 ? digits.substring(digits.length() - 2) : digits;
    boolean isOdd = Integer.parseInt(last2) % 2 == 1;

    // 3) Build final SQL for Question 1 (odd)
    String finalSql = isOdd ? SqlLibrary.question1FinalSqlMySql()
                            : "-- Not used for odd, placeholder for even";

    // 4) POST finalQuery to the webhook with Authorization: <accessToken> (JWT):contentReference[oaicite:8]{index=8}
    http.post()
        .uri(resp.webhook())
        .header("Authorization", resp.accessToken())   // Start with token as-is (paper shows this format)
        .contentType(MediaType.APPLICATION_JSON)
        .bodyValue(new FinalQueryRequest(finalSql))
        .retrieve()
        .toBodilessEntity()
        .block();

    System.out.println("Submitted final SQL successfully.");
  }
}
