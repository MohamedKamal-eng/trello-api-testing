# Trello API Testing Framework (Manual & Automation)

## 👋 Overview
This repository contains an **API testing framework** for the **Trello Public REST APIs**.
The project includes both **manual API testing** using **Postman** and **Newman**, and **automated API testing** using **Java, RestAssured, and TestNG**, with **Allure Reports** for detailed execution reporting.

The framework is designed to be **modular, maintainable, and scalable**, following clean API testing practices suitable for real-world projects and professional portfolios.

---

## 🎯 Objectives
- Validate core Trello API endpoints and workflows
- Perform manual and automated API testing
- Verify request/response behavior, status codes, and payloads
- Cover positive, negative, and end-to-end API scenarios
- Build a reusable and extensible API automation framework

---

## ✅ Test Coverage
The project includes test coverage for selected endpoints across the following Trello API modules  
*(not all endpoints are fully covered; representative requests are implemented for each module)*:

- Actions
- Boards
- Cards
- Checklists
- Comments
- Labels
- Lists
- Organizations
- Search
- Webhooks
- End-to-End API workflows

Coverage includes:
- Positive scenarios
- Negative scenarios
- Data validation
- End-to-end flows across multiple APIs

---

## 🧰 Tech Stack
- **Language:** Java
- **API Automation:** RestAssured
- **Test Framework:** TestNG
- **Build Tool:** Maven
- **Reporting:** Allure Reports
- **Manual Testing:** Postman
- **CLI Execution:** Newman

---

## 🔐 Authentication
All API requests are authenticated using:
- **Trello API Key**
- **Trello API Token**

Authentication is handled dynamically to avoid hard-coded credentials.

---

## 🏗️ Framework Architecture
The framework follows a layered and modular API testing design:

- **Configuration**
    - `api-config.properties` for API settings and credentials handling
    - `ApiConfig` loads configuration for tests and services

- **Core**
    - `BaseService` for shared service behaviors
    - `RequestFactory` for building requests/specifications
    - `AllureTestListener` for reporting integration

- **Service Layer**
    - Dedicated service classes per module (e.g., `BoardService`, `CardService`, `ChecklistService`, etc.)

- **Models**
    - Module-based models for payload mapping (e.g., `BoardModel`, `CardModel`, `WebhookModel`, etc.)

- **Test Layer**
    - Base test classes (e.g., `BaseApiTest`, `BaseSearchTest`)
    - Module test packages (actions, boards, cards, …) + an `e2e` package

---

## 🧪 Testing Types
### Manual API Testing
- Postman collections for Trello APIs
- Environment-based execution
- Data validation and negative scenarios
- Automated execution using **Newman**

### Automated API Testing
- Java-based automation using **RestAssured**
- Test execution and grouping using **TestNG**
- Structured test layers and reusable services
- Reporting using **Allure**
    
---

## ⭐ Project Highlights
- Modular **Service Layer** for Trello API endpoints
- Organized **model classes per module** for payload mapping
- Centralized request building via `RequestFactory`
- Allure reporting integration via `AllureTestListener` and attachments utilities
- Clear TestNG-based structure with module tests + E2E tests
- Postman collection + environment available for manual and Newman execution

---

## 📁 Project Structure (High Level)
- `src/main/java/com/trello/api`
    - `config/` → API configuration loading
    - `core/` → base service + request factory + allure listener
    - `models/` → request/response models per module
    - `services/` → API services per module
    - `utils/` → Allure attachments utilities
- `src/main/resources/` → `api-config.properties`
- `src/test/java/com/trello/api/tests/` → module test packages + base tests + e2e tests
- `postman/` → Postman collection + environment

---

## ▶️ How to Run

### Prerequisites
- Java installed
- Maven installed
- Postman installed
- Newman installed
- Allure installed (for report generation)

### Steps

***1. Clone the repository***
```
git clone https://github.com/MohamedKamal-eng/trello-api-testing.git
cd trello-api-testing
```

***2. Manual API Testing (Postman)***
- Import `postman/Trello_API_Collection.json`
- Create a local Postman environment and set your API Key/Token variables
- Ensure API Key/Token variables are set in the environment
- Run requests manually or using Collection Runner

***3. Run Postman tests using Newman***
```
newman run postman/Trello_API_Collection.json -e <YOUR_LOCAL_ENV_FILE>.json
```

***4. Run automated API tests***
```
mvn clean test
```
Tests are organized by module with additional End-to-End (E2E) API tests.


---

## 📊 Test Reports
- **Allure Reports** are generated after automated test execution
- Reports provide:
    - Execution status and test grouping
    - Request/response attachments (where applicable)
    - Detailed failure information

To generate and view the Allure report:
```bash
  allure serve
```
---

## 🚀 Future Enhancements
- Expand test coverage and add more negative/edge-case scenarios
- Integrate CI pipelines (GitHub Actions / Jenkins)
- Improve data-driven testing support
- Add schema/contract validation for critical responses

---

## 👤 Author
**Mohamed Kamal**  
Software Test Engineer | API Testing | Manual & Automation | RestAssured | Java | TestNG | Postman | Newman | Allure

**Ahmed Tawfik**  
Software Test Engineer | API Testing | Manual & Automation | RestAssured | Java | TestNG | Postman | Newman | Allure

