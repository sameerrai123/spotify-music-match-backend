package spotify.music.match.entity;

import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import spotify.music.match.enums.SyncStatus;

import java.time.LocalDateTime;
import java.util.List;

@Document(collection = "user_music")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserMusic {

    @Id
    private String id;

    // Reference to User.id
    @Indexed(unique = true)
    private String userId;

    // ===== Spotify Music Data =====

    private List<String> topArtists;

    private List<String> favouriteArtists;

    private List<String> topTracks;

    private List<String> genres;

    // ===== Spotify Audio Features =====

    private Double danceability;

    private Double energy;

    private Double valence;

    private Double acousticness;

    private Double instrumentalness;

    private Double speechiness;

    private Double tempo;

    // ===== Listening Habits =====

    private Integer averageListeningMinutes;

    private Integer listeningDaysPerWeek;

    private Integer totalSavedTracks;

    private Integer playlistCount;

    private Integer followerCount;

    // ===== User Preferences =====

    private List<String> preferredLanguages;

    private String favouriteEra;

    private List<String> playlists;

    // ===== Spotify Sync =====

    private LocalDateTime lastSyncedAt;

    private SyncStatus syncStatus;

    // ===== Auditing =====

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;
}

//afer two month lets spotify return other artist then how will konw data is old or new so updating timestam[ps

//updatedAt tracks database changes, while lastSyncedAt tracks synchronization with the external Spotify API. They serve different purposes and should not be used interchangeably.
