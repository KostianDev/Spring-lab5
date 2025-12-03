package lab2.service.impl;

import lab2.model.Game;
import lab2.model.GameResult;
import lab2.repository.GameRepository;
import lab2.repository.GameResultRepository;
import lab2.service.ScheduleService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class ScheduleServiceImpl implements ScheduleService {

    private final GameRepository gameRepository;
    private final GameResultRepository gameResultRepository;

    public ScheduleServiceImpl(GameRepository gameRepository, GameResultRepository gameResultRepository) {
        this.gameRepository = gameRepository;
        this.gameResultRepository = gameResultRepository;
    }

    @Override
    @Transactional
    public List<Game> createMultipleGames(List<Game> games, boolean simulateError) {
        List<Game> createdGames = new ArrayList<>();
        
        for (int i = 0; i < games.size(); i++) {
            Game game = games.get(i);
            Game savedGame = gameRepository.save(game);
            createdGames.add(savedGame);
            
            if (simulateError && i == 0) {
                throw new RuntimeException("Симульована помилка для демонстрації rollback транзакції! " +
                        "Гра з ID " + savedGame.getId() + " була створена, але буде відкатана.");
            }
        }
        
        return createdGames;
    }

    @Override
    @Transactional
    public void updateMultipleResults(List<Long> gameIds, List<Integer> homeScores, 
                                      List<Integer> awayScores, boolean simulateError) {
        if (gameIds.size() != homeScores.size() || gameIds.size() != awayScores.size()) {
            throw new IllegalArgumentException("Розмір списків має бути однаковим");
        }
        
        int halfSize = gameIds.size() / 2;
        
        for (int i = 0; i < gameIds.size(); i++) {
            Long gameId = gameIds.get(i);
            
            GameResult result = gameResultRepository.findByGameId(gameId)
                    .orElseGet(() -> {
                        Game game = gameRepository.findById(gameId)
                                .orElseThrow(() -> new RuntimeException("Гру з ID " + gameId + " не знайдено"));
                        GameResult newResult = new GameResult();
                        newResult.setGame(game);
                        return newResult;
                    });
            
            result.setHomeScore(homeScores.get(i));
            result.setAwayScore(awayScores.get(i));
            gameResultRepository.save(result);
            
            if (simulateError && i == halfSize && halfSize > 0) {
                throw new RuntimeException("Симульована помилка! Оновлено " + (i + 1) + 
                        " результатів, але всі зміни будуть відкатані.");
            }
        }
    }

    @Override
    @Transactional
    public int transferTeamGames(Long fromTeamId, Long toTeamId, boolean simulateError) {
        List<Game> games = gameRepository.findAll().stream()
                .filter(g -> g.getHomeTeam().getId().equals(fromTeamId) || 
                            g.getAwayTeam().getId().equals(fromTeamId))
                .toList();
        
        if (games.isEmpty()) {
            return 0;
        }
        
        int transferredCount = 0;
        
        Game sampleGame = gameRepository.findAll().stream()
                .filter(g -> g.getHomeTeam().getId().equals(toTeamId) || 
                            g.getAwayTeam().getId().equals(toTeamId))
                .findFirst()
                .orElse(null);
        
        if (sampleGame == null) {
            throw new RuntimeException("Команду з ID " + toTeamId + " не знайдено в жодній грі");
        }
        
        var toTeam = sampleGame.getHomeTeam().getId().equals(toTeamId) 
                ? sampleGame.getHomeTeam() 
                : sampleGame.getAwayTeam();
        
        for (Game game : games) {
            if (game.getHomeTeam().getId().equals(toTeamId) || 
                game.getAwayTeam().getId().equals(toTeamId)) {
                continue;
            }
            
            if (game.getHomeTeam().getId().equals(fromTeamId)) {
                game.setHomeTeam(toTeam);
            } else if (game.getAwayTeam().getId().equals(fromTeamId)) {
                game.setAwayTeam(toTeam);
            }
            
            gameRepository.save(game);
            transferredCount++;
            
            if (simulateError && transferredCount == 1) {
                throw new RuntimeException("Симульована помилка при переміщенні ігор! " +
                        "Переміщено " + transferredCount + " гру, але зміни будуть відкатані.");
            }
        }
        
        return transferredCount;
    }
}
