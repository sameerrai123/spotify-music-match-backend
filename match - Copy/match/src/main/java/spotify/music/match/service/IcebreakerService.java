package spotify.music.match.service;

import spotify.music.match.dto.IcebreakerResponse;

public interface IcebreakerService {

    IcebreakerResponse generateIcebreaker(String userEmail, String targetUserId);
}
