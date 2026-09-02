# AI-Based Diet Planner

A professional Java Full Stack Web Application that computes Basal Metabolic Rate (BMR), Total Daily Energy Expenditure (TDEE), and daily calorie targets to recommend personalized meals. Features secure JWT Authentication, weight/BMI progress logs with interactive line charts, water intake trackers, and complete food databases (with Admin CRUD capabilities).

---

## 🛠 Technology Stack

### Backend
- **Java 21**
- **Spring Boot 3.4.x** (Web, Security, Validation, Mail)
- **Maven**
- **MongoDB** (Spring Data MongoDB)
- **JWT (Json Web Tokens)** for stateless authentication

### Frontend
- **HTML5 & CSS3**
- **JavaScript (ES6)** (Fetch API for REST integration)
- **Tailwind CSS** (compiled via local CLI)
- **Chart.js** for history trends line charts

---

## 🚀 Setup & Execution Instructions

### Prerequisites
1. Ensure **Java 21** is installed and configured in your environment path.
2. Have a **MongoDB** server running locally on the default port `27017` (e.g. via MongoDB Community Edition).
3. Ensure **Node.js & npm** are installed on your machine (for Tailwind CSS compile command).

---

### Step 1: Backend Configuration & Run
1. Open the file `backend/src/main/resources/application.properties` (or copy `.env.example` values if using environment variables).
2. Start the Spring Boot backend using the portable maven binary provided in the root folder:
   ```bash
   cd backend
   ..\maven\bin\mvn spring-boot:run
   ```
3. The server will launch on `http://localhost:8080`.
4. **Seed Data:** The database seeder will automatically import the 50 sample food items from the resources json file into the `foodItems` MongoDB collection if the collection is empty on startup.

---

### Step 2: Frontend Setup & Run
1. Run the Tailwind CSS compiler watcher from the root folder:
   ```bash
   npm install
   npm run build:css
   ```
2. Launch the frontend by opening `frontend/pages/login.html` inside your browser or by serving it via a local development server (e.g., Live Server extension in VS Code or running `npx http-server .` inside the workspace root).
3. Common local server origins (such as `http://localhost:5500`, `http://127.0.0.1:5500`, etc.) are pre-configured in the backend CORS filters.

---

## 🔑 Default Accounts for Testing

To make testing easier:
1. The **first** user to register on the platform will automatically be assigned the `ADMIN` role.
2. Alternatively, any user registering with the email **`admin@dietplanner.com`** will also receive the `ADMIN` role.
3. Subsequent registrations default to the `USER` role.
