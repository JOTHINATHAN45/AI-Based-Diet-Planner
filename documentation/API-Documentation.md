# AI-Based Diet Planner - REST API Documentation

Base URL: `http://localhost:8080/api/v1`

---

## 1. Authentication (`/auth`)

### Register User
* **Method:** `POST`
* **Path:** `/auth/register`
* **Request Body:**
  ```json
  {
    "name": "John Doe",
    "email": "john@example.com",
    "password": "Password123!"
  }
  ```
* **Success Response (200 OK):**
  ```json
  {
    "success": true,
    "data": {
      "id": "603d2b...",
      "name": "John Doe",
      "email": "john@example.com",
      "role": "USER",
      "healthProfile": null
    },
    "message": "User registered successfully"
  }
  ```

### Login User
* **Method:** `POST`
* **Path:** `/auth/login`
* **Request Body:**
  ```json
  {
    "email": "john@example.com",
    "password": "Password123!"
  }
  ```
* **Success Response (200 OK):**
  *(Also sets a `refreshToken` httpOnly Cookie)*
  ```json
  {
    "success": true,
    "data": {
      "accessToken": "eyJhbGciOi...",
      "refreshToken": "eyJhbGciOi...",
      "tokenType": "Bearer",
      "role": "USER",
      "name": "John Doe",
      "email": "john@example.com"
    },
    "message": "Login successful"
  }
  ```

### Refresh Token
* **Method:** `POST`
* **Path:** `/auth/refresh`
* **Request Body:** *(Optional if cookie is present)*
  ```json
  {
    "refreshToken": "eyJhbGci..."
  }
  ```
* **Success Response (200 OK):**
  ```json
  {
    "success": true,
    "data": {
      "accessToken": "eyJhbGciOi...",
      "refreshToken": "eyJhbGciOi..."
    },
    "message": "Token refreshed successfully"
  }
  ```

### Forgot Password (OTP Request)
* **Method:** `POST`
* **Path:** `/auth/forgot-password`
* **Request Body:**
  ```json
  {
    "email": "john@example.com"
  }
  ```
* **Success Response (200 OK):**
  ```json
  {
    "success": true,
    "message": "OTP sent to registered email"
  }
  ```

### Reset Password
* **Method:** `POST`
* **Path:** `/auth/reset-password`
* **Request Body:**
  ```json
  {
    "email": "john@example.com",
    "otp": "123456",
    "newPassword": "NewPassword123!"
  }
  ```
* **Success Response (200 OK):**
  ```json
  {
    "success": true,
    "message": "Password reset successfully"
  }
  ```

---

## 2. Health Profile (`/profile`)
*Requires `Authorization: Bearer <accessToken>` header*

### Get Current Profile
* **Method:** `GET`
* **Path:** `/profile`
* **Success Response (200 OK):**
  ```json
  {
    "success": true,
    "data": {
      "id": "603d2b...",
      "name": "John Doe",
      "email": "john@example.com",
      "role": "USER",
      "healthProfile": {
        "age": 28,
        "gender": "Male",
        "height": 178.0,
        "weight": 75.0,
        "activityLevel": "Moderately active",
        "foodPreference": "Non-Veg",
        "allergies": ["Nuts"],
        "fitnessGoal": "Weight Loss"
      }
    }
  }
  ```

### Update Profile
* **Method:** `PUT`
* **Path:** `/profile`
* **Request Body:**
  ```json
  {
    "name": "John Doe Updated",
    "age": 28,
    "gender": "Male",
    "height": 178.0,
    "weight": 72.0,
    "activityLevel": "Moderately active",
    "foodPreference": "Non-Veg",
    "allergies": ["Nuts"],
    "fitnessGoal": "Weight Loss"
  }
  ```
* **Success Response (200 OK):**
  ```json
  {
    "success": true,
    "data": { ...updated user... },
    "message": "Profile updated successfully"
  }
  ```

---

## 3. Standalone Calculators (`/calculators`)
*Public/Unauthenticated access*

### BMI Calculator
* **Method:** `GET`
* **Path:** `/calculators/bmi?weight=75&height=178`
* **Response:**
  ```json
  {
    "success": true,
    "data": {
      "bmi": 23.67,
      "category": "Normal"
    }
  }
  ```

### BMR Calculator
* **Method:** `GET`
* **Path:** `/calculators/bmr?weight=75&height=178&age=28&gender=Male`
* **Response:**
  ```json
  {
    "success": true,
    "data": {
      "bmr": 1677.5
    }
  }
  ```

### Calories & Target Calculator
* **Method:** `GET`
* **Path:** `/calculators/calories?weight=75&height=178&age=28&gender=Male&activityLevel=Moderately active&fitnessGoal=Weight Loss`
* **Response:**
  ```json
  {
    "success": true,
    "data": {
      "bmr": 1677.5,
      "tdee": 2600.13,
      "targetCalories": 2100.13,
      "macroSplit": { "protein": 35.0, "carbs": 35.0, "fat": 30.0 },
      "proteinGrams": 183.8,
      "carbsGrams": 183.8,
      "fatGrams": 70.0
    }
  }
  ```

---

## 4. Diet Planner (`/meal-plans`)
*Requires `Authorization: Bearer <accessToken>` header*

### Get Today's Meal Plan
* **Method:** `GET`
* **Path:** `/meal-plans/today?date=2026-08-07`
* **Response:**
  ```json
  {
    "success": true,
    "data": {
      "id": "603f0b...",
      "userId": "603d2b...",
      "date": "2026-08-07",
      "breakfast": [ ...food items... ],
      "lunch": [ ...food items... ],
      "dinner": [ ...food items... ],
      "snacks": [ ...food items... ]
    }
  }
  ```

### Regenerate Meal Plan
* **Method:** `POST`
* **Path:** `/meal-plans/regenerate?date=2026-08-07`

### Swap Food Item
* **Method:** `POST`
* **Path:** `/meal-plans/swap`
* **Request Body:**
  ```json
  {
    "date": "2026-08-07",
    "category": "lunch",
    "foodId": "603e9b..."
  }
  ```

---

## 5. Favorites (`/meal-plans/favorites`)
*Requires `Authorization: Bearer <accessToken>` header*

### Get Favorites
* **Method:** `GET`
* **Path:** `/meal-plans/favorites`

### Save Favorite
* **Method:** `POST`
* **Path:** `/meal-plans/favorites`
* **Request Body:** `{ "foodItemId": "603e9b..." }`

### Delete Favorite
* **Method:** `DELETE`
* **Path:** `/meal-plans/favorites/{foodId}`

---

## 6. Progress Log (`/progress`)
*Requires `Authorization: Bearer <accessToken>` header*

### Get Logs History
* **Method:** `GET`
* **Path:** `/progress`

### Log Progress
* **Method:** `POST`
* **Path:** `/progress`
* **Request Body:**
  ```json
  {
    "weight": 74.5,
    "caloriesConsumed": 1950.0,
    "date": "2026-08-07"
  }
  ```

---

## 7. Water Tracker (`/water-tracker`)
*Requires `Authorization: Bearer <accessToken>` header*

### Log/Update Water Consumption
* **Method:** `POST`
* **Path:** `/water-tracker`
* **Request Body:**
  ```json
  {
    "consumedMl": 1250,
    "date": "2026-08-07",
    "targetMl": 2000
  }
  ```

---

## 8. Admin Panel (`/admin`)
*Requires `Authorization: Bearer <accessToken>` header AND user role `ADMIN`*

### Get Registered Users List
* **Method:** `GET`
* **Path:** `/admin/users?name=John&page=0&size=10`

### Get Platform Statistics
* **Method:** `GET`
* **Path:** `/admin/stats`
