# subscriptify-backend

# 🚀 Spring Boot User Management & Subscription Platform

A robust, secure, and scalable backend system built using **Spring Boot** that handles user authentication, profile management, and subscription-based access control with payment integration.

---

## 📌 Project Overview

This project is designed to simulate a real-world backend system where users can register, authenticate securely, manage their profiles, and subscribe to different plans. It also includes an admin panel for managing users and enforcing role-based access control.

---

## 🔐 Authentication & Security

* User Registration & Login
* JWT (JSON Web Token) based Authentication
* Multi-Factor Authentication (MFA)
* Password Reset Functionality
* Rate Limiting for API protection

---

## 👤 User Profile Management

* Update user profile securely
* Profile picture upload & retrieval
* Email update with OTP verification
* Password change functionality

---

## 💳 Subscription & Payment System

* Multiple subscription tiers:

  * Free
  * Basic
  * Premium
* Coupon code support for discounts
* Payment integration using **Stripe (Test Mode)**
* Subscription activation & validation

---

## 🛠️ Admin Panel Features

* View all users
* Lock / Unlock user accounts
* Delete users
* Monitor user activity

---

## 🔒 Data Access Control

* Role-Based Access Control (RBAC) → Admin / User
* Subscription-Based Access Control → Free / Basic / Premium

---

## ⚙️ Tech Stack

* **Backend:** Spring Boot
* **Security:** Spring Security, JWT
* **Database:** MySQL / PostgreSQL
* **Libraries:** Lombok
* **Payment Gateway:** Stripe API
* **Architecture:** RESTful APIs

---

## 📂 Project Structure (High-Level)

* Controller Layer → Handles API requests
* Service Layer → Business logic
* Repository Layer → Database interaction
* Security Layer → Authentication & authorization

---

## 🚀 Getting Started

### 1️⃣ Clone the Repository

```bash
git clone https://github.com/your-username/your-repo-name.git
```

### 2️⃣ Configure Database

Update `application.properties`:

```properties
spring.datasource.url=your_db_url
spring.datasource.username=your_username
spring.datasource.password=your_password
```

### 3️⃣ Run the Application

```bash
mvn spring-boot:run
```

---

## 🔑 API Highlights

* `/auth/register` → Register user
* `/auth/login` → Login user
* `/user/profile` → Get/update profile
* `/subscription/subscribe` → Activate plan
* `/admin/users` → Admin operations

---

## 💡 Key Learnings

* Implementing secure authentication using JWT & MFA
* Handling role-based and subscription-based authorization
* Integrating payment gateway (Stripe)
* Designing scalable REST APIs

---

## 📈 Future Enhancements

* Add frontend (React / Angular)
* Production-level payment handling
* Email service integration
* Docker & deployment

---

## 🤝 Contributing

Contributions are welcome! Feel free to fork the repo and submit a pull request.

---

## 📬 Contact

If you have any questions or suggestions, feel free to connect with me on LinkedIn.

---

⭐ If you found this project helpful, consider giving it a star!
