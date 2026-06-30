# 🚀 FileShare Collab

> A production-inspired cloud file sharing and collaboration platform built with **Spring Boot**, **PostgreSQL**, **JWT Authentication**, and **Cloudinary**.

FileShare Collab enables users to securely upload, organize, manage, and share files and folders with role-based permissions. The project follows clean architecture principles and is designed to demonstrate backend engineering skills including authentication, authorization, recursive data management, cloud storage integration, pagination, search, and REST API design.

---

# ✨ Features

## 🔐 Authentication & Authorization

- JWT Authentication
- User Registration
- User Login
- Password Encryption using BCrypt
- Protected REST APIs
- Current Logged-in User Retrieval

---

## 📁 Folder Management

- Root Folder Creation
- Nested Folder Structure
- Create Folder
- Rename Folder
- Recursive Folder Deletion
- View Folder Contents

---

## 📄 File Management

- Upload Files
- Cloudinary Storage Integration
- Download Files
- Delete Files
- File Metadata Management
- Content Type Detection
- File Size Tracking

---

## 👥 File Sharing

- Share Files
- Share Folders
- Share via User Email
- Permission Based Access

Permissions Supported:

- VIEW
- WRITE

---

## 🔒 Permission Enforcement

Resource access is verified before every operation.

Supported checks include:

- Owner Access
- Shared Access
- File Permission Validation
- Folder Permission Validation

---

## 📜 Activity Logs

Every important user action is recorded.

Supported Activities:

- File Uploaded
- File Deleted
- Folder Created
- Folder Deleted
- Resource Shared

---

## 🔍 Search

Search folders by name

Search files by name

Case-insensitive search

Owner-based filtering

---

## 📑 Pagination

Pagination supported for:

- Folder Contents
- File Listings
- Search Results

---

## ☁ Cloud Storage

Files are stored securely using Cloudinary.

Stored Metadata:

- Storage Key
- File URL
- Content Type
- File Size

---

## 💾 Storage Quota Management

Each user has:

- Storage Limit
- Storage Used
- Remaining Storage

Upload validation prevents exceeding the allocated quota.

---

## ⚠ Global Exception Handling

Custom Exceptions include:

- ResourceNotFoundException
- AccessDeniedException
- AlreadySharedException
- StorageLimitExceededException

---

# 🏗 Architecture

```
                Client
                   │
                   ▼
             REST Controllers
                   │
                   ▼
              Service Layer
                   │
        ┌──────────┴──────────┐
        ▼                     ▼
 Activity Service      Storage Service
        │                     │
        ▼                     ▼
    Repositories         Cloudinary
        │
        ▼
    PostgreSQL
```

---

# 🛠 Tech Stack

## Backend

- Java 21
- Spring Boot
- Spring Security
- Spring Data JPA
- Hibernate
- PostgreSQL
- Maven

---

## Authentication

- JWT
- BCrypt

---

## Cloud Storage

- Cloudinary

---

## Database

- PostgreSQL

---

## Frontend *(In Progress)*

- Next.js
- TypeScript
- Tailwind CSS
- Shadcn UI
- React Query
- Zustand

---

# 📂 Project Structure

```
src
│
├── config
│
├── controller
│
├── dto
│
├── entity
│
├── enums
│
├── exception
│
├── repository
│
├── security
│
├── service
│
├── storage
│
└── util
```

---

# 📊 Database Design

Main Entities

- User
- Folder
- FileMetaData
- SharePermission
- ActivityLog

Relationships

```
User
 ├── Folder
 ├── FileMetaData
 ├── ActivityLog
 └── SharePermission

Folder
 ├── Child Folders
 └── Files

FileMetaData
 └── Folder

SharePermission
 ├── Shared By
 └── Shared With
```

---

# 🔄 API Flow Example

### Upload File

```
Authenticate User
        │
        ▼
Validate Storage Quota
        │
        ▼
Validate Folder Access
        │
        ▼
Upload to Cloudinary
        │
        ▼
Save File Metadata
        │
        ▼
Update User Storage
        │
        ▼
Create Activity Log
        │
        ▼
Return Response
```

---

# 🔒 Security Features

- JWT Authentication
- Password Encryption
- Authorization Checks
- Permission Enforcement
- Owner Validation
- Shared Resource Validation
- Global Exception Handling

---



``

---

## Run

```bash
mvn spring-boot:run
```

---

# 📚 API Modules

- Authentication
- User
- Folder
- File
- Share Permission
- Activity Log
- Storage Quota

---

# 🧪 Testing

All APIs are tested using:

- Postman

---

# 📈 Future Improvements

- File Versioning
- Real-Time Collaboration
- AWS S3 Migration
- Docker Deployment
- Kubernetes Deployment
- Redis Caching
- Email Notifications
- Public Share Links
- Role-Based Administration
- File Preview
- Drag & Drop Upload
- WebSocket Notifications
- Virus Scanning
- Audit Dashboard

---

# 🎯 Learning Outcomes

This project demonstrates practical knowledge of:

- Spring Boot
- REST API Design
- Authentication & Authorization
- Cloud Storage Integration
- Recursive Algorithms
- Database Design
- Permission Management
- Clean Architecture
- Exception Handling
- Search
- Pagination
- File Management
- Production-inspired Backend Development

---

# 👨‍💻 Author

**Adithyan MS**

Backend Developer | Java | Spring Boot | PostgreSQL | Next.js | Cloud Computing Enthusiast

---

⭐ If you found this project useful, consider giving it a star!