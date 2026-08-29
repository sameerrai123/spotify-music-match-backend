package spotify.music.match.event;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public abstract class DomainEvent {
    private final long timestamp = System.currentTimeMillis();
}
