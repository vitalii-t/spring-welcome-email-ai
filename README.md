# Spring Welcome Email AI

A Spring Boot 3.4 app that collects a signup profile, asks Anthropic Claude for personalized welcome email copy through Spring AI, and sends the result using Mailtrap API. Delivery mode is controlled only by environment variables:

- `MAILTRAP_SANDBOX=true` sends to a Mailtrap Sandbox inbox for preview
- `MAILTRAP_SANDBOX=false` sends through Mailtrap transactional sending

If Anthropic is unavailable, the app falls back to a generic welcome email. If Mailtrap fails, the signup flow still succeeds and the error is logged.

## Stack

- Java 21
- Spring Boot 3.4.13
- Spring AI Anthropic starter
- `io.mailtrap:mailtrap-java`
- Thymeleaf

## What the app does

1. User opens `/signup`
2. User submits `name`, `email`, `role`, `company size`, and `use case`
3. The app tries to generate personalized email copy with Anthropic Claude
4. If AI fails or is not configured, the app uses generic welcome copy
5. The app sends a Mailtrap template with these variables:
   - `user_name`
   - `headline`
   - `body`
   - `cta_text`

## Prerequisites

- Java 21
- A Mailtrap account
- A Mailtrap template UUID
- For AI personalization: an Anthropic API key

## Run locally

### 1. Install dependencies

```bash
./gradlew build
```

On Windows PowerShell:

```powershell
.\gradlew.bat build
```

### 2. Configure environment variables

The app reads configuration from environment variables only.

macOS/Linux:

```bash
export SERVER_PORT=8080
export MAILTRAP_API_TOKEN=your_mailtrap_api_token
export MAILTRAP_TEMPLATE_UUID=your_mailtrap_template_uuid
export MAILTRAP_SANDBOX=true
export MAILTRAP_INBOX_ID=your_mailtrap_sandbox_inbox_id
```

Windows PowerShell:

```powershell
$env:SERVER_PORT="8080"
$env:MAILTRAP_API_TOKEN="your_mailtrap_api_token"
$env:MAILTRAP_TEMPLATE_UUID="your_mailtrap_template_uuid"
$env:MAILTRAP_SANDBOX="true"
$env:MAILTRAP_INBOX_ID="your_mailtrap_sandbox_inbox_id"
```

Required to send emails in any mode:

```text
MAILTRAP_API_TOKEN=your_mailtrap_api_token
MAILTRAP_TEMPLATE_UUID=your_mailtrap_template_uuid
```

Required only when `MAILTRAP_SANDBOX=true`:

```text
MAILTRAP_INBOX_ID=your_mailtrap_sandbox_inbox_id
```

Optional Mailtrap settings:

```text
MAIL_FROM_ADDRESS=welcome@example.com
MAIL_FROM_NAME=Welcome Team
MAILTRAP_SANDBOX=true
SERVER_PORT=8080
```

To enable Anthropic personalization:

```text
SPRING_AI_MODEL_CHAT=anthropic
ANTHROPIC_API_KEY=your_anthropic_api_key
```

Optional Anthropic settings:

```text
ANTHROPIC_MODEL=claude-3-5-sonnet-latest
ANTHROPIC_TEMPERATURE=0.7
ANTHROPIC_MAX_TOKENS=300
```

Production mode for real delivery:

```text
MAILTRAP_SANDBOX=false
```

If `SPRING_AI_MODEL_CHAT` is unset or set to `none`, the app still starts and sends a generic welcome email without calling Anthropic.

### 3. Start the app

```bash
./gradlew bootRun
```

On Windows PowerShell:

```powershell
.\gradlew.bat bootRun
```

### 4. Open the signup form

Open `http://localhost:8080/signup` by default, or use whatever port you set in `SERVER_PORT`.

## Mailtrap template setup

Create a Mailtrap template that uses these variables:

| Variable | Example |
|---|---|
| `user_name` | `Jane Doe` |
| `headline` | `Welcome, Jane - let's get you shipping` |
| `body` | `As a Developer at an 11-50 person company...` |
| `cta_text` | `Explore the API` |

When `MAILTRAP_SANDBOX=true`, emails appear in your Mailtrap Sandbox inbox. When `MAILTRAP_SANDBOX=false`, the same code path sends through Mailtrap transactional sending.

## Endpoints

- `GET /` redirects to `/signup`
- `GET /signup` renders the form
- `POST /signup` validates input, personalizes the welcome email, sends it through Mailtrap, and redirects back with a status message

## Project structure

```text
src/main/java/com/welcome/email
  config/MailtrapProperties.java
  domain/UserProfile.java
  domain/WelcomeEmailContent.java
  service/AnthropicWelcomeEmailPersonalizer.java
  service/MailtrapWelcomeEmailSender.java
  service/WelcomeEmailPersonalizer.java
  service/WelcomeEmailSender.java
  web/SignupController.java
  web/SignupForm.java

src/main/resources
  application.yaml
  templates/signup.html
```

## Failure behavior

- Anthropic unavailable or disabled: generic welcome email is used
- Mailtrap template UUID missing: email send is skipped and logged
- Mailtrap token missing: email send is skipped and logged
- Sender address and sender name fall back to `welcome@example.com` and `Welcome Team`
- Mailtrap delivery error: error is logged, app does not crash
- Sandbox selected without inbox ID: email send is skipped and logged

## Tests

Run:

```bash
./gradlew test
```

The test suite is intentionally minimal and covers real request flow:

- successful signup builds template variables and redirects
- AI failure falls back to generic content
