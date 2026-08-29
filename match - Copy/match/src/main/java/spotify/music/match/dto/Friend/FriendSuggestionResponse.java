package spotify.music.match.dto.Friend;

import lombok.*;

/**
 * Flat "person" shape used by the Friends page's "Suggested friends" section.
 * Field names are intentionally aligned with what the frontend PersonCard
 * component expects (id, displayName, profileImage, location).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FriendSuggestionResponse {

    private String id;

    private String displayName;

    private String profileImage;

    private String location;
}
