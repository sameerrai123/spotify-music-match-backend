package spotify.music.match.service;

import spotify.music.match.dto.ConcertBuddyResponse;
import spotify.music.match.dto.ConcertRequest;
import spotify.music.match.dto.ConcertResponse;
import spotify.music.match.dto.UserProfileResponse;

import java.util.List;

public interface ConcertService {

    ConcertResponse createConcert(ConcertRequest request);

    List<ConcertResponse> getAllConcerts(String search, String userEmail);

    ConcertResponse getConcertById(String concertId, String userEmail);

    void joinConcert(String userEmail, String concertId);

    void leaveConcert(String userEmail, String concertId);

    List<UserProfileResponse> getConcertAttendees(String concertId);

    List<ConcertBuddyResponse> getConcertBuddies(String userEmail, String concertId);
}
