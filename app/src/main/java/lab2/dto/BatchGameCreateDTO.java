package lab2.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "DTO для пакетного створення ігор")
public class BatchGameCreateDTO {
    
    @Schema(description = "Список ігор для створення")
    private List<GameDTO> games;
    
    @Schema(description = "Симулювати помилку для демонстрації rollback", example = "false")
    private boolean simulateError = false;

    public List<GameDTO> getGames() {
        return games;
    }

    public void setGames(List<GameDTO> games) {
        this.games = games;
    }

    public boolean isSimulateError() {
        return simulateError;
    }

    public void setSimulateError(boolean simulateError) {
        this.simulateError = simulateError;
    }
}
