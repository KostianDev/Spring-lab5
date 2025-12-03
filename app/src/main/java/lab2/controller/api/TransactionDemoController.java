package lab2.controller.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lab2.dto.*;
import lab2.exception.BadRequestException;
import lab2.exception.ResourceNotFoundException;
import lab2.model.Game;
import lab2.model.Team;
import lab2.service.GameService;
import lab2.service.ScheduleService;
import lab2.service.TeamService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/transactions")
@Tag(name = "Transactions Demo", description = "API для демонстрації роботи транзакцій")
public class TransactionDemoController {

    private final GameService gameService;
    private final TeamService teamService;
    private final ScheduleService scheduleService;

    public TransactionDemoController(GameService gameService, TeamService teamService, 
                                     ScheduleService scheduleService) {
        this.gameService = gameService;
        this.teamService = teamService;
        this.scheduleService = scheduleService;
    }

    @Operation(
            summary = "Створити гру з результатом (транзакційно)",
            description = """
                    Створює нову гру та її результат в межах однієї транзакції.
                    
                    **Демонстрація транзакції:**
                    - Якщо рахунок від'ємний, транзакція буде скасована (rollback)
                    - Гра НЕ буде створена, якщо результат невалідний
                    
                    **Тестування:**
                    1. Створіть гру з валідним рахунком (0 або більше) - успіх
                    2. Створіть гру з від'ємним рахунком - помилка, гра не створюється
                    """
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Гру та результат успішно створено",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = GameDTO.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Некоректні дані або помилка транзакції (rollback)",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Команду не знайдено",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class))
            )
    })
    @PostMapping("/game-with-result")
    public ResponseEntity<?> createGameWithResult(
            @Parameter(description = "Дані гри з результатом", required = true)
            @RequestBody GameWithResultDTO dto) {

        // Валідація
        if (dto.getHomeTeamId() == null || dto.getAwayTeamId() == null) {
            throw new BadRequestException("ID команд є обов'язковими");
        }
        if (dto.getDateTime() == null) {
            throw new BadRequestException("Дата та час гри є обов'язковими");
        }

        Team homeTeam = teamService.getTeamById(dto.getHomeTeamId())
                .orElseThrow(() -> new ResourceNotFoundException("Команда господарів", "ID", dto.getHomeTeamId()));
        Team awayTeam = teamService.getTeamById(dto.getAwayTeamId())
                .orElseThrow(() -> new ResourceNotFoundException("Команда гостей", "ID", dto.getAwayTeamId()));

        if (homeTeam.getId().equals(awayTeam.getId())) {
            throw new BadRequestException("Команда господарів та команда гостей повинні бути різними");
        }

        Game game = new Game();
        game.setDateTime(dto.getDateTime());
        game.setHomeTeam(homeTeam);
        game.setAwayTeam(awayTeam);

        Integer homeScore = dto.getHomeScore() != null ? dto.getHomeScore() : 0;
        Integer awayScore = dto.getAwayScore() != null ? dto.getAwayScore() : 0;

        try {
            Game savedGame = gameService.createGameWithResult(game, homeScore, awayScore);
            return ResponseEntity.status(HttpStatus.CREATED).body(convertToDTO(savedGame));
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Транзакція скасована: " + e.getMessage());
        }
    }

    @Operation(
            summary = "Пакетне створення ігор (транзакційно)",
            description = """
                    Створює декілька ігор в межах однієї транзакції.
                    
                    **Демонстрація транзакції:**
                    - Якщо `simulateError = true`, після створення першої гри буде симульовано помилку
                    - Всі зміни будуть скасовані (rollback), включаючи першу гру
                    
                    **Тестування:**
                    1. Створіть кілька ігор з `simulateError = false` - успіх
                    2. Створіть кілька ігор з `simulateError = true` - помилка, жодна гра не створюється
                    """
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Всі ігри успішно створено",
                    content = @Content(mediaType = "application/json")
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Некоректні дані",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Симульована помилка - транзакція скасована",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class))
            )
    })
    @PostMapping("/batch-games")
    public ResponseEntity<?> createBatchGames(
            @Parameter(description = "Дані для пакетного створення ігор", required = true)
            @RequestBody BatchGameCreateDTO dto) {

        if (dto.getGames() == null || dto.getGames().isEmpty()) {
            throw new BadRequestException("Список ігор не може бути порожнім");
        }

        List<Game> games = new ArrayList<>();
        for (GameDTO gameDTO : dto.getGames()) {
            if (gameDTO.getHomeTeamId() == null || gameDTO.getAwayTeamId() == null) {
                throw new BadRequestException("ID команд є обов'язковими для кожної гри");
            }

            Team homeTeam = teamService.getTeamById(gameDTO.getHomeTeamId())
                    .orElseThrow(() -> new ResourceNotFoundException("Команда господарів", "ID", gameDTO.getHomeTeamId()));
            Team awayTeam = teamService.getTeamById(gameDTO.getAwayTeamId())
                    .orElseThrow(() -> new ResourceNotFoundException("Команда гостей", "ID", gameDTO.getAwayTeamId()));

            Game game = new Game();
            game.setDateTime(gameDTO.getDateTime());
            game.setHomeTeam(homeTeam);
            game.setAwayTeam(awayTeam);
            games.add(game);
        }

        try {
            List<Game> createdGames = scheduleService.createMultipleGames(games, dto.isSimulateError());
            List<GameDTO> result = createdGames.stream()
                    .map(this::convertToDTO)
                    .toList();

            Map<String, Object> response = new HashMap<>();
            response.put("message", "Успішно створено " + result.size() + " ігор");
            response.put("games", result);
            response.put("transactionStatus", "COMMITTED");

            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (RuntimeException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            errorResponse.put("transactionStatus", "ROLLED_BACK");
            errorResponse.put("message", "Транзакція скасована. Жодна гра не була створена.");

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @Operation(
            summary = "Пакетне оновлення результатів (транзакційно)",
            description = """
                    Оновлює результати для декількох ігор в межах однієї транзакції.
                    
                    **Демонстрація транзакції:**
                    - Якщо `simulateError = true`, після оновлення половини результатів буде симульовано помилку
                    - Всі зміни будуть скасовані (rollback)
                    
                    **Тестування:**
                    1. Оновіть результати з `simulateError = false` - успіх
                    2. Оновіть результати з `simulateError = true` - помилка, всі зміни скасовано
                    """
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Всі результати успішно оновлено",
                    content = @Content(mediaType = "application/json")
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Некоректні дані",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Симульована помилка - транзакція скасована",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class))
            )
    })
    @PutMapping("/batch-results")
    public ResponseEntity<?> updateBatchResults(
            @Parameter(description = "Дані для пакетного оновлення результатів", required = true)
            @RequestBody BatchResultUpdateDTO dto) {

        if (dto.getGameIds() == null || dto.getGameIds().isEmpty()) {
            throw new BadRequestException("Список ID ігор не може бути порожнім");
        }
        if (dto.getHomeScores() == null || dto.getAwayScores() == null) {
            throw new BadRequestException("Списки рахунків не можуть бути null");
        }
        if (dto.getGameIds().size() != dto.getHomeScores().size() || 
            dto.getGameIds().size() != dto.getAwayScores().size()) {
            throw new BadRequestException("Розмір всіх списків має бути однаковим");
        }

        try {
            scheduleService.updateMultipleResults(
                    dto.getGameIds(), 
                    dto.getHomeScores(), 
                    dto.getAwayScores(), 
                    dto.isSimulateError()
            );

            Map<String, Object> response = new HashMap<>();
            response.put("message", "Успішно оновлено " + dto.getGameIds().size() + " результатів");
            response.put("transactionStatus", "COMMITTED");

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            errorResponse.put("transactionStatus", "ROLLED_BACK");
            errorResponse.put("message", "Транзакція скасована. Жоден результат не був оновлений.");

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @Operation(
            summary = "Видалити гру з результатом (транзакційно)",
            description = """
                    Видаляє гру разом з її результатом в межах однієї транзакції.
                    
                    **Демонстрація транзакції:**
                    - Обидві операції (видалення результату та гри) виконуються атомарно
                    - Якщо одна з операцій не вдасться, інша буде скасована
                    """
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Гру та результат успішно видалено"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Гру не знайдено",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class))
            )
    })
    @DeleteMapping("/game-with-result/{gameId}")
    public ResponseEntity<?> deleteGameWithResult(
            @Parameter(description = "ID гри для видалення", required = true)
            @PathVariable Long gameId) {

        gameService.getGameById(gameId)
                .orElseThrow(() -> new ResourceNotFoundException("Гра", "ID", gameId));

        gameService.deleteGameWithResult(gameId);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Гру з ID " + gameId + " та її результат успішно видалено");
        response.put("transactionStatus", "COMMITTED");

        return ResponseEntity.ok(response);
    }

    private GameDTO convertToDTO(Game game) {
        GameDTO dto = new GameDTO();
        dto.setId(game.getId());
        dto.setDateTime(game.getDateTime());
        if (game.getHomeTeam() != null) {
            dto.setHomeTeamId(game.getHomeTeam().getId());
            dto.setHomeTeamName(game.getHomeTeam().getName());
        }
        if (game.getAwayTeam() != null) {
            dto.setAwayTeamId(game.getAwayTeam().getId());
            dto.setAwayTeamName(game.getAwayTeam().getName());
        }
        return dto;
    }
}
