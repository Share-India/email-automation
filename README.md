# Marine Policy Email Automation

This Java application automates the process of sending monthly Marine Policy declaration emails. It reads customer data from an Excel sheet, generates personalized emails with a rich HTML signature (including an inline logo), attaches a declaration format file, and sends them via Outlook SMTP.

## Features

- **Scheduled Sending**: runs automatically at **10:00 AM on the 1st of every month**.
- **Duplicate Prevention**: Uses a local file (`last_run.txt`) to ensure emails are sent only once per month, even if the application triggers or restarts multiple times.
- **Excel Integration**: Reads recipient details (Name, Email, Policy No) from `Copy of Marine Open STOP Active Policy.xls`.
- **Dynamic Content**:
  - Automatically calculates the "last day of the previous month" (e.g., "30th November 2025").
  - Inserts Policy Number and Customer Name into the email body.
- **Rich HTML Email**:
  - Professional HTML template with a sidebar layout.
  - Embeds your company logo (`pic.png`) directly into the email signature.
- **Attachments**: Automatically attaches `Copy of Marine Monthly declaration format.xlsx` to every email.
- **Manual Override**: Includes a `run-now` command to force immediate execution for testing or ad-hoc runs.

## Prerequisites

- **Java 17** or higher.
- **Maven** (for building the project).
- **Outlook/Office 365 Account** (for sending emails).

## Setup & Configuration

1.  **Place Required Files**:
    Ensure the following files are in the same directory where you run the application (or the project root during development):
    *   `Copy of Marine Open STOP Active Policy.xls` (Source data)
    *   `Copy of Marine Monthly declaration format.xlsx` (Attachment)
    *   `pic.png` (Company Logo for signature)

2.  **Configure SMTP**:
    Open `src/main/resources/application.properties` and update your credentials:
    ```properties
    smtp.host=smtp.office365.com
    smtp.port=587
    smtp.username=your-email@outlook.com
    smtp.password=your-app-password  <-- Use App Password if 2FA is on
    smtp.auth=true
    smtp.starttls=true
    
    # Schedule Configuration
    schedule.hour=10
    schedule.minute=00
    ```

## Building the Application

Open a terminal in the project folder and run:

```bash
mvn clean package
```

This creates an executable JAR file in the `target/` directory (e.g., `target/email-automation-1.0-SNAPSHOT.jar`).

## Running the Application

### 1. Automatic Scheduler Mode (Production)
Run the application as a background process. It will keep running and check the time every minute. It will trigger the email batch **only** when:
*   It is the **1st day of the month**.
*   The time is **10:00 AM** or later.
*   It has **not** already run today (checked via `last_run.txt`).

**Windows:**
```powershell
java -jar target/email-automation-1.0-SNAPSHOT.jar
```

**Linux (Background Daemon):**
```bash
nohup java -jar target/email-automation-1.0-SNAPSHOT.jar > output.log 2>&1 &
```

### 2. Manual Immediate Mode (Testing)
To force the emails to send *immediately* (ignoring date/time checks):

```bash
java -jar target/email-automation-1.0-SNAPSHOT.jar run-now
```

## specific Logic Notes

*   **`last_run.txt`**: When a batch finishes successfully, the application creates/updates this file with the current date (e.g., `2025-01-01`). If the scheduler wakes up again on the same day, it sees this file and skips execution.
*   **Column Mapping**: The application automatically maps these specific Excel headers:
### 3. Docker Deployment (Containerized)

You can run the application inside a Docker container.

**1. Build the Docker Image**
First, ensure you have built the JAR locally, then build the image:
```bash
mvn clean package
docker build -t email-automation .
```

**2. Run the Container**
Run the container in the background (Daemon mode).
*   `-d`: Run in detached mode.
*   `--restart unless-stopped`: Auto-restart on reboot.
*   `-v`: Mount the current directory to persist `last_run.txt` (Optional, but recommended so it remembers when it ran).
*   `-e`: Pass environment variables for sensitive data.

```bash
docker run -d --name marine-email-bot \
  --restart unless-stopped \
  -v "$(pwd):/app/data" \
  -e SMTP_PASSWORD="your-app-password" \
  email-automation
```

**Manual Test in Docker:**
```bash
docker run --rm email-automation run-now
```
