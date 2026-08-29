package spotify.music.match.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import spotify.music.match.entity.SharedPlaylist;

import java.util.List;

public interface SharedPlaylistRepository extends MongoRepository<SharedPlaylist, String> {

    List<SharedPlaylist> findByOwnerIdOrCollaboratorIdsContaining(String ownerId, String collaboratorId);
}
