Spotify Music Match – Backend

A Spring Boot REST backend that connects to Spotify and helps users find people with similar music taste, then chat and share music with them.

Features
Registration and login with JWT authentication and BCrypt password hashing
Spotify account connection (OAuth2) and sync of top artists and tracks
Match recommendations from 9 scorers, including artists, tracks, genres, mood, location and concerts
Friend requests and friend suggestions
Real-time chat over WebSocket (STOMP)
Concerts, concert buddies and shared playlists
Notifications, user search, nearby users and conversation starters
Tech Stack

Java 17, Spring Boot 3.5, Spring Security, Spring Data MongoDB, WebSocket, JWT (jjwt), Maven, springdoc OpenAPI

Getting Started
Prerequisites
JDK 17
MongoDB (local or Atlas)
An app created in the Spotify Developer Dashboard
Setup
bash
git clone https://github.com/sameerrai123/spotify-music-match-backend.git
cd "spotify-music-match-backend/match - Copy/match"
cp src/main/resources/application-example.yml src/main/resources/application.yml

Set these environment variables:

Variable	Description
SPRING_DATA_MONGODB_URI	MongoDB connection string
JWT_SECRET	Secret key for signing tokens
JWT_EXPIRATION	Token lifetime in ms (default 86400000)
SPOTIFY_CLIENT_ID	Spotify app client ID
SPOTIFY_CLIENT_SECRET	Spotify app client secret
SPOTIFY_REDIRECT_URI	For local use: http://127.0.0.1:8085/api/api/spotify/callback
PORT	Server port (default 8085)

Add the same redirect URI in your Spotify app settings, then run:

bash
./mvnw spring-boot:run

Swagger UI: http://127.0.0.1:8085/api/swagger-ui.html

Main Endpoints

Paths are relative to http://127.0.0.1:8085/api.

Area	Base path
Authentication	/api/auth (/register, /login)
Users	/api/users
Spotify	/api/spotify (/login, /callback, /sync)
Matching	/match (/recommendations)
Friends	/friend
Chat history	/chat
Concerts	/api/concerts
Playlists	/api/playlists
Notifications	/api/notifications
Search	/api/search
Icebreaker	/api/icebreaker/{targetUserId}

WebSocket: connect to /ws, send to /app/chat.

Author

Sameer Rai: GitHub · LinkedIn
