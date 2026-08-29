package spotify.music.match.event;

import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DomainEventPublisher {

    private final ApplicationEventPublisher applicationEventPublisher;

    public void publishEvent(Object event) {
        try {
            applicationEventPublisher.publishEvent(event);
        } catch (Exception e) {
            System.err.println("Failed to publish domain event: " + e.getMessage());
        }
    }
}
