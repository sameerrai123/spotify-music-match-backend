package spotify.music.match.service;

import spotify.music.match.dto.MatchRecommendationResponse;
import spotify.music.match.entity.User;

import java.util.List;

public interface MatchService {

    double calculateMatchScore(String userId1, String userId2);

    List<MatchRecommendationResponse> getRecommendedMatches(String userId);

    spotify.music.match.dto.MatchDetailResponse getMatchDetails(String userIdentifier, String targetUserId);
}