package lab2.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "DTO для пакетного оновлення результатів ігор")
public class BatchResultUpdateDTO {
    
    @Schema(description = "Список ID ігор", example = "[1, 2, 3]")
    private List<Long> gameIds;
    
    @Schema(description = "Список рахунків домашніх команд", example = "[2, 1, 0]")
    private List<Integer> homeScores;
    
    @Schema(description = "Список рахунків гостьових команд", example = "[1, 1, 3]")
    private List<Integer> awayScores;
    
    @Schema(description = "Симулювати помилку для демонстрації rollback", example = "false")
    private boolean simulateError = false;

    public List<Long> getGameIds() {
        return gameIds;
    }

    public void setGameIds(List<Long> gameIds) {
        this.gameIds = gameIds;
    }

    public List<Integer> getHomeScores() {
        return homeScores;
    }

    public void setHomeScores(List<Integer> homeScores) {
        this.homeScores = homeScores;
    }

    public List<Integer> getAwayScores() {
        return awayScores;
    }

    public void setAwayScores(List<Integer> awayScores) {
        this.awayScores = awayScores;
    }

    public boolean isSimulateError() {
        return simulateError;
    }

    public void setSimulateError(boolean simulateError) {
        this.simulateError = simulateError;
    }
}
