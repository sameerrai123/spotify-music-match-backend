package spotify.music.match;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class MatchApplication {

	public static void main(String[] args) {
		SpringApplication.run(MatchApplication.class, args);
	}

}


/* Architecture
1. User clicks "Login with Spotify".
2. Spotify authenticates the user and returns an Access Token.
3. Backend uses the Access Token to fetch the user's profile, top artists, and top tracks from Spotify.
4. Backend saves/updates the user's data in MongoDB.
5. Our matching algorithm compares users based on common artists, genres, and tracks.
6. Backend returns compatibility scores and recommended music buddies to the frontend.
7. Frontend displays the profile, matches, and allows users to connect.
 */


/*
Databse design
users
│
├── Basic profile

user_music
│
├── Top artists
├── Top tracks
├── Genres

matches
│
├── userA
├── userB
├── score

friend_requests
│
├── sender
├── receiver

 */


/*
architecture

                    MusicMatch
                           │
──────────────────────────────────────────────────────
                    Authentication
──────────────────────────────────────────────────────
Spotify OAuth
JWT Authentication
Refresh Token
User Profile

                           │
──────────────────────────────────────────────────────
                  Music Intelligence
──────────────────────────────────────────────────────
Weekly Spotify Sync
Top Artists
Top Tracks
Genres
Albums
Listening Habits
Recently Played
Audio Features
Mood Detection

                           │
──────────────────────────────────────────────────────
               Recommendation Engine
──────────────────────────────────────────────────────
Artist Similarity
Track Similarity
Genre Similarity
Mood Similarity
Listening Habit Similarity
Location Similarity
Concert Similarity
Community Similarity

                           │
──────────────────────────────────────────────────────
                  Social Features
──────────────────────────────────────────────────────
Recommended Users
Friend Requests
Friends
Real-time Chat
Shared Playlists
AI Icebreakers
Profile Likes

                           │
──────────────────────────────────────────────────────
                  Discovery
──────────────────────────────────────────────────────
Nearby Music Lovers
Concert Buddy Finder
Local Music Communities
Events Near You
Trending Nearby Artists

                           │
──────────────────────────────────────────────────────
                  AI Layer
──────────────────────────────────────────────────────
Why You Matched
Conversation Starters
Playlist Recommendation
Compatibility Explanation
Weekly Music Report

                           │
──────────────────────────────────────────────────────
                  Notifications
──────────────────────────────────────────────────────
Friend Request
Concert Nearby
Weekly Spotify Sync
New Match
Community Activity
 */

/*
problem solved
Problems we'll solve
1. Cold Start Problem ✅

If there are no nearby users:

Show users with similar music from nearby cities.
Recommend public music communities.
Suggest trending concerts.
Encourage profile completion.
2. User Retention ✅

Instead of only matching people once, we'll continuously provide value:

Weekly Spotify sync
Monthly compatibility updates
New nearby listeners
Concert alerts
AI playlist suggestions
Community discussions
3. Trust Building ✅

Instead of:

82% Match

We'll show:

82% Match

Why?

• Both love Coldplay
• Both listen to Indie Rock
• Both play music mostly at night
• Both have "Yellow" in Top Tracks
• Both are attending Coldplay Delhi Tour
• Only 8 km apart
 */


/*
design
users
-------
id
spotifyId
displayName
email
country
imageUrl

user_music
----------
id
userId
topArtists[]
topTracks[]
genres[]
lastSyncedAt

matches
-------
id
userA
userB
score
commonArtists[]

friend_requests
---------------
id
senderId
receiverId
status


Why user_music?

Because every operation starts with a user.

User logs in
      ↓
Fetch Spotify data
      ↓
Save into user_music
      ↓
Run matching algorithm
 */