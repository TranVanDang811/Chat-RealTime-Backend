# Chat Realtime Backend (Spring Boot + WebSocket + AI)

## A real-time chat backend system built with Spring Boot, supporting:

💬 Real-time messaging (WebSocket - STOMP)

🔐 JWT Authentication

👥 Private & Group Chat

🤝 Friend system

🤖 AI Chat Summary (tóm tắt hội thoại)

## Key Features

## Authentication
  Register / Login (JWT)

  Refresh Token

  Logout (invalidate token)
  
| Method | Endpoint    | Description       |
| ------ | ----------- | ----------------- |
| POST   | `/register` | Register new user |
| POST   | `/token`    | Login             |
| POST   | `/refresh`  | Refresh token     |
| POST   | `/logout`   | Logout            |

## Chat (REST API)
#### Create Chat
| Method | Endpoint   | Description         |
| ------ | ---------- | ------------------- |
| POST   | `/private` | Create private chat |
| POST   | `/group`   | Create group chat   |
#### Room Management
| Method | Endpoint                  | Description    |
| ------ | ------------------------- | -------------- |
| POST   | `/rooms/{roomId}/members` | Add members    |
| PUT    | `/room/name`              | Rename room    |
| GET    | `/rooms`                  | Get user rooms |
#### Message
| Method | Endpoint             | Description                  |
| ------ | -------------------- | ---------------------------- |
| GET    | `/{roomId}/messages` | Get messages (pagination)    |
#### Seen
| Method | Endpoint         | Description           |
| ------ | ---------------- | --------------------- |
| POST   | `/{roomId}/seen` | Mark messages as seen |
### User
| Method | Endpoint         | Description      |
| ------ | ---------------- | ---------------- |
| GET    | `/myInfo`        | Get current user |
| GET    | `/id/{id}`       | Get user by ID   |
| GET    | `/phone/{phone}` | Find by phone    |
| GET    | `/`              | Get all users    |
| PUT    | `/profile`       | Update profile   |
| POST   | `/avatar`        | Upload avatar    |
| DELETE | `/{id}`          | Delete user      |

### Friend
| Method | Endpoint                | Description         |
| ------ | ----------------------- | ------------------- |
| POST   | `/request/{receiverId}` | Send friend request |
| PUT    | `/accept/{id}`          | Accept request      |
| PUT    | `/reject/{id}`          | Reject request      |
| GET    | `/`                     | Get friends list    |
| GET    | `/incoming`             | Incoming requests   |
| GET    | `/outgoing`             | Outgoing requests   |
| DELETE | `/{id}`                 | Remove friend       |

## WebSocket (Realtime)

### Connect
ws://localhost:8080/ws
### Send
/app/chat.send

/app/chat.summarize
### Receive
/topic/room/{roomId}          # message in room

/user/{userId}/queue/messages # notification

/user/{userId}/queue/summary  # AI summary

###🧠 Realtime Logic

When sending a message:

Save the message to the database

Broadcast to:

/topic/room/{roomId} → users currently viewing the chat room

Send private notifications:

/user/{userId}/queue/messages → users not currently in the room

## 📦 Technologies
Spring Boot

Spring Security (JWT)

WebSocket (STOMP)

MongoDB

Lombok

AI Integration (Chat Summary)

## Future Improvements
Typing indicator

Seen/Delivered realtime

File/image message

Voice/video call (WebRTC)

👨‍💻 Author
Backend Developer: Van Dang
