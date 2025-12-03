package lab2.service.impl;

import lab2.model.Game;
import lab2.model.GameResult;
import lab2.repository.GameRepository;
import lab2.repository.GameResultRepository;
import lab2.service.GameService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class GameServiceImpl implements GameService {

    private final GameRepository gameRepository;
    private final GameResultRepository gameResultRepository;

    public GameServiceImpl(GameRepository gameRepository, GameResultRepository gameResultRepository) {
        this.gameRepository = gameRepository;
        this.gameResultRepository = gameResultRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Game> getAllGames() {
        return gameRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Game> getGameById(Long id) {
        return gameRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Game> searchGamesByTeamName(String teamName) {
        return gameRepository.findByTeamName(teamName);
    }

    @Override
    @Transactional
    public Game saveGame(Game game) {
        return gameRepository.save(game);
    }

    @Override
    @Transactional
    public void deleteGame(Long id) {
        gameRepository.deleteById(id);
    }

    @Override
    @Transactional
    public Game createGameWithResult(Game game, Integer homeScore, Integer awayScore) {
        Game savedGame = gameRepository.save(game);
        
        if (homeScore < 0 || awayScore < 0) {
            throw new IllegalArgumentException("Рахунок не може бути від'ємним");
        }
        
        GameResult result = new GameResult();
        result.setGame(savedGame);
        result.setHomeScore(homeScore);
        result.setAwayScore(awayScore);
        gameResultRepository.save(result);
        
        return savedGame;
    }

    @Override
    @Transactional
    public void deleteGameWithResult(Long gameId) {
        gameResultRepository.findByGameId(gameId).ifPresent(result -> 
            gameResultRepository.deleteById(result.getId())
        );
        gameRepository.deleteById(gameId);
    }
}
