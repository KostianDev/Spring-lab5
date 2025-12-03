package lab2.service;

import lab2.model.Game;

import java.util.List;

public interface ScheduleService {
    
    List<Game> createMultipleGames(List<Game> games, boolean simulateError);
    
    void updateMultipleResults(List<Long> gameIds, List<Integer> homeScores, 
                               List<Integer> awayScores, boolean simulateError);
    
    int transferTeamGames(Long fromTeamId, Long toTeamId, boolean simulateError);
}
