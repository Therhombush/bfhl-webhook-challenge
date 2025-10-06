package com.bfhl.bajajwebhook;

import org.springframework.boot.CommandLineRunner;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Component
public class StartupRunner implements CommandLineRunner {

    @Override
    public void run(String... args) throws Exception {
        // Wait a bit for app to fully start
        Thread.sleep(2000);

        System.out.println("=== Starting Webhook Challenge ===");

        // Step 1: Generate webhook
        String generateUrl = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

        // Create request body with YOUR details
        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("name", "Amit Sirohi");
        requestBody.put("regNo", "112215019");
        requestBody.put("email", "112215019@cse.iiitp.ac.in");

        RestTemplate restTemplate = new RestTemplate();

        // Set headers
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, String>> request = new HttpEntity<>(requestBody, headers);

        System.out.println("Sending POST request to generate webhook...");

        try {
            // Send POST request
            ResponseEntity<Map> response = restTemplate.exchange(
                    generateUrl,
                    HttpMethod.POST,
                    request,
                    Map.class
            );

            System.out.println("Response received!");
            System.out.println("Status: " + response.getStatusCode());
            System.out.println("Body: " + response.getBody());

            // Extract webhook URL and token
            Map<String, Object> responseBody = response.getBody();
            String webhookUrl = (String) responseBody.get("webhook");
            String accessToken = (String) responseBody.get("accessToken");

            System.out.println("\nWebhook URL: " + webhookUrl);
            System.out.println("Access Token: " + accessToken);

            // Step 2: Determine which question based on regNo
            String regNo = requestBody.get("regNo");
            String lastTwoDigits = regNo.replaceAll("[^0-9]", ""); // Extract numbers
            int lastDigit = Integer.parseInt(lastTwoDigits.substring(lastTwoDigits.length() - 1));

            String sqlQuery;
            if (lastDigit % 2 == 1) {
                System.out.println("\nYour regNo ends in ODD - Using Question 1");
                sqlQuery = getQuestion1Solution();
            } else {
                System.out.println("\nYour regNo ends in EVEN - Using Question 2");
                sqlQuery = getQuestion2Solution();
            }

            System.out.println("\nFinal SQL Query:");
            System.out.println(sqlQuery);

            // Step 3: Submit the solution
            String submitUrl = "https://bfhldevapigw.healthrx.co.in/hiring/testWebhook/JAVA";

            Map<String, String> solutionBody = new HashMap<>();
            solutionBody.put("finalQuery", sqlQuery);

            HttpHeaders submitHeaders = new HttpHeaders();
            submitHeaders.setContentType(MediaType.APPLICATION_JSON);
            submitHeaders.set("Authorization", accessToken);

            HttpEntity<Map<String, String>> submitRequest = new HttpEntity<>(solutionBody, submitHeaders);

            System.out.println("\nSubmitting solution...");

            ResponseEntity<String> submitResponse = restTemplate.exchange(
                    submitUrl,
                    HttpMethod.POST,
                    submitRequest,
                    String.class
            );

            System.out.println("Submission Response:");
            System.out.println("Status: " + submitResponse.getStatusCode());
            System.out.println("Body: " + submitResponse.getBody());

            System.out.println("\n=== Challenge Complete! ===");

        } catch (Exception e) {
            System.err.println("Error occurred: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Question 1 solution (for ODD registration numbers)
    private String getQuestion1Solution() {
        // Find highest salary NOT on 1st day of month with employee details
        return "SELECT " +
                "p.AMOUNT AS SALARY, " +
                "CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) AS NAME, " +
                "TIMESTAMPDIFF(YEAR, e.DOB, CURDATE()) AS AGE, " +
                "d.DEPARTMENT_NAME " +
                "FROM PAYMENTS p " +
                "JOIN EMPLOYEE e ON p.EMP_ID = e.EMP_ID " +
                "JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID " +
                "WHERE DAY(p.PAYMENT_TIME) != 1 " +
                "ORDER BY p.AMOUNT DESC " +
                "LIMIT 1";
    }

    // Question 2 solution (for EVEN registration numbers - not needed for you)
    private String getQuestion2Solution() {
        // Not applicable - your regNo is ODD
        return "SELECT * FROM table_name WHERE condition";
    }
}