package spotify.music.match.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SharedPlaylistResponse {

    private String id;
    private String name;
    private String description;
    private String ownerId;
    private String ownerDisplayName;
    private List<String> collaboratorIds;
    private List<String> tracks;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
