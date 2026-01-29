package com.automation.email;

import com.automation.email.config.Config;
import com.automation.email.service.EmailService;
import com.automation.email.service.ExcelLoader;
import com.automation.email.service.SchedulerService;
import com.automation.email.service.TemplateEngine;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class App {

    private final EmailService emailService = new EmailService();
    private final ExcelLoader excelLoader = new ExcelLoader();
    private final TemplateEngine templateEngine = new TemplateEngine();
    private final SchedulerService scheduler = new SchedulerService();

    public static void main(String[] args) {
        new App().start(args);
    }

    public void start(String[] args) {
        System.out.println("Starting Email Automation System...");

        if (args.length > 0 && "run-now".equalsIgnoreCase(args[0])) {
            System.out.println("CLI argument 'run-now' detected. Executing batch immediately...");
            runBatch();
            System.out.println("Manual batch run finished. Exiting.");
            return; // Exit after manual run
        }

        // Start the scheduler
        scheduler.start(() -> runBatch());

        // Keep the main thread alive (simple way for this daemon-like app)
        try {
            Thread.currentThread().join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    private void runBatch() {
        System.out.println("Running batch email job...");
        try {
            // Specific file requirement
            String contactsFile = "Copy of Marine Open  STOP Active Policy.xls";
            String attachmentFile = "Copy of Marine Monthly declaration format.xlsx";
            String templateFile = "src/main/resources/templates/email_template.html";
            String logoFile = "pic.png";

            List<Map<String, String>> contacts = excelLoader.loadContacts(contactsFile);
            String template = templateEngine.loadTemplate(templateFile);

            System.out.println("Loaded " + contacts.size() + " contacts.");

            // Calculate "every month last date" as YESTERDAY (last day of previous month)
            LocalDate yesterday = LocalDate.now().minusDays(1);
            String lastDateStr = formatOrdinalDate(yesterday);

            for (Map<String, String> contact : contacts) {
                // Ensure context has the date
                contact.put("every month last date", lastDateStr);

                String email = contact.get("Email");
                if (email == null || email.isEmpty()) {
                    System.err.println("Skipping contact with missing email: " + contact);
                    continue;
                }

                String body = templateEngine.render(template, contact);
                String subject = "Monthly Marine declaration " + contact.getOrDefault("Name", "Valued Customer") + ".";

                // Send with attachment
                emailService.sendEmail(email, subject, body, attachmentFile, logoFile);
            }
            System.out.println("Batch execution completed.");

        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Batch execution failed.");
        }
    }

    private String formatOrdinalDate(LocalDate date) {
        int day = date.getDayOfMonth();
        String suffix = getDayOfMonthSuffix(day);
        java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter
                .ofPattern(" d'" + suffix + "' MMMM yyyy");
        return date.format(formatter).trim();
    }

    private String getDayOfMonthSuffix(int n) {
        if (n >= 11 && n <= 13) {
            return "th";
        }
        switch (n % 10) {
            case 1:
                return "st";
            case 2:
                return "nd";
            case 3:
                return "rd";
            default:
                return "th";
        }
    }
}
