# 🚀 Chat Realtime Backend (Spring Boot 3 + WebSocket + MongoDB + Gemini AI)

[![Java](https://img.shields.io/badge/Java-21-orange.svg?logo=openjdk)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.x-brightgreen.svg?logo=springboot)](https://spring.io/projects/spring-boot)
[![Spring Security](https://img.shields.io/badge/Security-JWT%20OAuth2-blue.svg?logo=springsecurity)](https://spring.io/projects/spring-security)
[![WebSocket](https://img.shields.io/badge/WebSocket-STOMP-blueviolet.svg)](https://spring.io/guides/gs/messaging-stomp-websocket/)
[![MongoDB](https://img.shields.io/badge/Database-MongoDB-green.svg?logo=mongodb)](https://www.mongodb.com/)
[![Google Gemini](https://img.shields.io/badge/AI-Gemini%202.5%20Flash-4285F4.svg?logo=google)](https://ai.google.dev/)
[![Docker](https://img.shields.io/badge/Docker-Enabled-2496ED.svg?logo=docker)](https://www.docker.com/)

A production-ready, high-performance real-time chat backend system built with **Java 21**, **Spring Boot 3**, **Spring WebSocket (STOMP)**, **Spring Data MongoDB**, and **Google Gemini Generative AI**.

---

## 📑 Table of Contents
- [Architecture & Key Highlights](#-architecture--key-highlights)
- [Core Features](#-core-features)
- [System Architecture Flow](#-system-architecture-flow)
- [API Reference](#-api-reference)
  - [Authentication](#1-authentication)
  - [Chat & Room Management](#2-chat--room-management)
  - [Friendship Management](#3-friendship-management)
  - [User Profile](#4-user-profile)
- [WebSocket & Realtime Protocol](#-websocket--realtime-protocol)
- [Environment Configuration](#-environment-configuration)
- [Installation & Getting Started](#-installation--getting-started)
- [Project Structure](#-project-structure)
- [Author](#-author)

---

## ⚡ Architecture & Key Highlights

* **Real-time Engine**: Built with Spring WebSocket and **STOMP protocol**, featuring dual-channel delivery: broadcasting to room channels (`/topic/room/{roomId}`) for active participants and private queues (`/user/{userId}/queue/notifications`) for non-active members.
* **Presence & Session Management**: Custom connection tracking using thread-safe `ConcurrentHashMap` across multi-tab sessions, preventing online/offline status flickering.
* **Database Optimization (MongoDB)**: Scalable message persistence leveraging **Compound Indexing** (`{'roomId': 1, 'createdAt': -1}`) for sub-millisecond cursor-based and paginated chat history queries.
* **Generative AI Chat Summarization**: Integrated **Google Gemini 2.5 Flash** with context filtering (excluding recalled/deleted messages), nickname mapping, and smart **5-minute caching** to minimize latency and token costs.
* **Cloudinary Media Storage**: Asynchronous image and avatar upload processing with CDN delivery.
* **Security & Token Management**: Stateless JWT Authentication with **Nimbus JOSE JWT**, Refresh Token rotation, and Redis/In-memory token invalidation on logout.

---

## ✨ Core Features

* 🔐 **Authentication & Authorization**: Registration, login, JWT token issuance, refresh token, secure token invalidation upon logout.
* 💬 **Real-time Messaging**: Instant text delivery, message replies, message recall ("Tin nhắn đã được thu hồi"), and soft-delete.
* 👥 **Chat Rooms**: Private 1-on-1 direct messages and multi-user group chat rooms with customizable room names and nicknames.
* 🤝 **Social & Friendship**: Send, accept, and reject friend requests; manage friend lists and real-time request notifications.
* 🟢 **Live Presence Detection**: Real-time user Online / Offline status tracking via STOMP connection events.
* 🤖 **AI-Powered Conversation Summary**: On-demand summarization of room messages powered by Google Gemini AI.
* 🖼️ **Media & Avatars**: Upload profile avatars and message attachments via Cloudinary integration.

---

## 🏛️ System Architecture Flow

```
[ Client (React + STOMP.js) ]
       │            │
  HTTP REST     WebSocket (STOMP)
       │            │
       ▼            ▼
 [ Spring Security & JwtHandshakeInterceptor ]
                    │
         ┌──────────┴──────────┐
         ▼                     ▼
   [ ChatController ]   [ ChatWebSocketController ]
         │                     │
         └──────────┬──────────┘
                    ▼
         [ ChatService / UserService ]
         ┌──────────┼───────────────────┐
         ▼          ▼                   ▼
    [ MongoDB ] [ Cloudinary ]  [ Google Gemini AI ]
 (Compound Index)   (CDN)        (Summarization Cache)
```

---

## 📡 API Reference

### 1. Authentication
Base Path: `/auth`

| Method | Endpoint | Description | Auth Required |
| :--- | :--- | :--- | :---: |
| `POST` | `/auth/register` | Register new user account | ❌ |
| `POST` | `/auth/token` | User login (returns Access Token & Refresh Token) | ❌ |
| `POST` | `/auth/refresh` | Refresh access token using valid refresh token | ❌ |
| `POST` | `/auth/logout` | Invalidate current JWT token | ✅ |

### 2. Chat & Room Management
Base Path: `/chat`

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/chat/private` | Create or get existing private 1-on-1 chat room |
| `POST` | `/chat/group` | Create a new group chat with initial members |
| `GET`  | `/chat/rooms` | Retrieve all chat rooms for current authenticated user |
| `POST` | `/chat/rooms/{roomId}/members` | Add new members to an existing group chat |
| `PUT`  | `/chat/room/name` | Update group chat room display name |
| `PUT`  | `/chat/room/{roomId}/nickname` | Update member nickname inside room |
| `GET`  | `/chat/{roomId}/messages` | Paginated message history retrieval |
| `POST` | `/chat/{roomId}/seen` | Mark all unread messages in room as seen |
| `PUT`  | `/chat/messages/{messageId}/recall` | Recall sent message |
| `DELETE` | `/chat/messages/{messageId}` | Soft delete message for current user |

### 3. Friendship Management
Base Path: `/friends`

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET`  | `/friends/` | Get list of accepted friends |
| `POST` | `/friends/request/{receiverId}` | Send a friend request |
| `PUT`  | `/friends/accept/{id}` | Accept incoming friend request |
| `PUT`  | `/friends/reject/{id}` | Reject incoming friend request |
| `GET`  | `/friends/incoming` | Get pending incoming friend requests |
| `GET`  | `/friends/outgoing` | Get pending outgoing friend requests |
| `DELETE` | `/friends/{id}` | Remove friend from friend list |

### 4. User Profile
Base Path: `/users`

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET`  | `/users/myInfo` | Get current authenticated user profile |
| `GET`  | `/users/id/{id}` | Get public profile by User ID |
| `GET`  | `/users/phone/{phone}` | Search user by phone number |
| `PUT`  | `/users/profile` | Update personal information (name, bio, gender, DOB) |
| `POST` | `/users/avatar` | Upload and update user avatar image |

---

## 🔌 WebSocket & Realtime Protocol

* **WebSocket Handshake URL**: `ws://localhost:8080/ws`
* **Authentication**: Handshake validates JWT via query param or header in `JwtHandshakeInterceptor`.

### STOMP Messaging Topics & Queues

| Type | Destination | Description |
| :--- | :--- | :--- |
| **SEND (Client)** | `/app/chat.send` | Send a chat message (text, attachment, reply) |
| **SEND (Client)** | `/app/chat.summarize` | Request AI conversation summary for a room |
| **SUBSCRIBE** | `/topic/room/{roomId}` | Real-time messages within a specific room |
| **SUBSCRIBE** | `/user/queue/notifications` | Direct private notifications (new message alerts) |
| **SUBSCRIBE** | `/user/queue/summary` | Receive generated AI conversation summary |
| **SUBSCRIBE** | `/topic/presence` | Global live user presence updates (ONLINE / OFFLINE) |

---

## ⚙️ Environment Configuration

Create a `.env` file in the root backend directory (or refer to `.env.example`):

```properties
# MongoDB Connection
MONGO_URI=mongodb://localhost:27017/chatapp

# JWT Secret (Min 64 characters / 512 bits)
JWT_SIGNER_KEY=your_secure_random_512_bit_secret_key_at_least_64_characters_long

# Google Gemini API
GEMINI_API_KEY=your_gemini_api_key_here

# Cloudinary Storage
CLOUDINARY_CLOUD_NAME=your_cloudinary_cloud_name
CLOUDINARY_API_KEY=your_cloudinary_api_key
CLOUDINARY_API_SECRET=your_cloudinary_api_secret
```

---

## 🛠️ Installation & Getting Started

### Prerequisites
* **Java 21** or higher
* **Maven 3.8+**
* **MongoDB** (Local instance or MongoDB Atlas)
* **Docker** *(Optional)*

### Option 1: Running with Local Maven
```bash
# 1. Clone the repository
git clone https://github.com/TranVanDang811/Chat-RealTime-Backend.git
cd Chat-RealTime-Backend

# 2. Configure environment variables (.env file)

# 3. Build application
mvn clean install -DskipTests

# 4. Start backend application
mvn spring-boot:run
```
The application will start on `http://localhost:8080`.

### Option 2: Running with Docker
```bash
# Build Docker image
docker build -t chat-realtime-backend:latest .

# Run container with environment file
docker run -d -p 8080:8080 --env-file .env --name chat-backend chat-realtime-backend:latest
```

---

## 📁 Project Structure

```
src/main/java/com/backend/chat/
├── auth/                 # Authentication, JWT issue/refresh, token invalidation
│   ├── controller/
│   ├── dto/
│   ├── entity/
│   └── service/
├── common/               # Enums, Global Exceptions, Utilities, Mappers
│   ├── enums/
│   ├── exception/
│   └── mapper/
├── config/               # Security, WebSocket STOMP, Gemini, Cloudinary configs
├── controller/           # REST & WebSocket Controllers (Chat, User, Friend, AI)
├── dto/                  # Request & Response Data Transfer Objects
├── entity/               # MongoDB Document Entities (User, Message, ChatRoom, AIRequestLog)
├── repository/           # Spring Data MongoDB Repositories
└── service/              # Business Logic Services & Implementations
```

---

## 👨‍💻 Author

* **Tran Van Dang**
* **Role**: Backend Developer
* **GitHub**: [@TranVanDang811](https://github.com/TranVanDang811)
* **Email**: tranvandang08112003a@gmail.com
