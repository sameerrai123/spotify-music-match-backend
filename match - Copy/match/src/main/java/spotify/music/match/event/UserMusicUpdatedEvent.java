package spotify.music.match.event;

import lombok.Getter;

@Getter
public class UserMusicUpdatedEvent extends DomainEvent {

    private final String userId;

    public UserMusicUpdatedEvent(String userId) {
        this.userId = userId;
    }
}
