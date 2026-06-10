# Salesforce Validation Rule Manager

A Salesforce Switch-style metadata management dashboard for the Cloud Vandana ASE assignment. The app connects to a Salesforce Developer Org through OAuth 2.0, reads Account validation rules through the Tooling API, lets an admin enable or disable rules from one dashboard, and provides a Metadata API deploy action.

The reference video describes Salesforce Switch as a broader metadata platform for Validation Rules, Flows, Workflows, and Triggers. This assignment implementation focuses on the required Account Validation Rules scope.

## Tech Stack

| Layer | Technology |
|---|---|
| Frontend | React, Vite, Tailwind CSS, Axios, React Router |
| Backend | Java 21, Spring Boot 3, Maven, Spring Security, WebClient, Lombok |
| Salesforce | OAuth 2.0, Connected App, Tooling API v59.0, Metadata API |
| Deployment | Docker, Docker Compose, Nginx |

## Features

- Login with Salesforce using a Connected App and OAuth 2.0 Authorization Code Flow.
- Fetch Account object validation rules from Salesforce.
- Show rule name, status, formula, error message, and object details.
- Enable or disable one rule.
- Enable or disable selected rules.
- Enable or disable all rules.
- Deploy current rule metadata to Salesforce.
- Docker setup for local full-stack deployment.

## Project Structure

```text
sfdc-validation-manager/
  backend/                 Spring Boot API
  frontend/                React dashboard
  docker-compose.yml       Full-stack local Docker setup
  .env.example             Salesforce credential template
  README.md
```

## Salesforce Setup

1. Create a Salesforce Developer Org at https://developer.salesforce.com/signup.
2. In Salesforce Setup, go to App Manager and create a new Connected App.
3. Enable OAuth settings.
4. Set Callback URL to `http://localhost:8080/oauth/callback`.
5. Add OAuth scopes: `api`, `refresh_token`, and `offline_access`.
6. Save the app and wait a few minutes for Salesforce propagation.
7. Copy the Consumer Key and Consumer Secret.
8. Create 4-5 validation rules on `Object Manager > Account > Validation Rules`.

## Environment Variables

Copy `.env.example` to `.env` and fill in your Salesforce Connected App credentials.

```env
SF_CLIENT_ID=your_connected_app_consumer_key
SF_CLIENT_SECRET=your_connected_app_consumer_secret
SF_REDIRECT_URI=http://localhost:8080/oauth/callback
FRONTEND_URL=http://localhost:5173
```

## Run Locally

### Backend

```bash
cd backend
mvn spring-boot:run
```

Backend URL: `http://localhost:8080`

### Frontend

```bash
cd frontend
npm install
npm run dev
```

Frontend URL: `http://localhost:5173`

## Docker Run

```bash
docker compose up --build
```

Frontend: `http://localhost:5173`
Backend: `http://localhost:8080`

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| GET | `/oauth/authorize` | Redirect to Salesforce login |
| GET | `/oauth/callback` | Salesforce OAuth callback |
| GET | `/oauth/status` | Check login status |
| POST | `/oauth/logout` | Clear and revoke session token |
| GET | `/api/rules` | Fetch Account validation rules |
| PUT | `/api/rules/{id}/enable` | Enable one rule |
| PUT | `/api/rules/{id}/disable` | Disable one rule |
| PUT | `/api/rules/toggle-all` | Enable or disable all rules |
| PUT | `/api/rules/toggle-batch` | Enable or disable selected rules |
| POST | `/api/rules/deploy` | Deploy validation rule metadata |

## Assignment Checklist

- Salesforce Developer Org created.
- 4-5 Account validation rules created.
- Salesforce Connected App configured.
- Web app login button connects to Salesforce.
- Validation rules are fetched from Salesforce.
- Rules show active/inactive state.
- Single rule toggle is available.
- Bulk toggle is available.
- Deploy button is available.
- App can be deployed and shared with repository link.