package lab2.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

@Schema(description = "DTO для створення гри з результатом в одній транзакції")
public class GameWithResultDTO {
    
    @Schema(description = "Дата та час проведення гри", example = "2025-12-20T18:00:00")
    private LocalDateTime dateTime;
    
    @Schema(description = "ID команди господарів", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long homeTeamId;
    
    @Schema(description = "ID команди гостей", example = "2", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long awayTeamId;
    
    @Schema(description = "Рахунок команди господарів", example = "2")
    private Integer homeScore;
    
    @Schema(description = "Рахунок команди гостей", example = "1")
    private Integer awayScore;

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public void setDateTime(LocalDateTime dateTime) {
        this.dateTime = dateTime;
    }

    public Long getHomeTeamId() {
        return homeTeamId;
    }

    public void setHomeTeamId(Long homeTeamId) {
        this.homeTeamId = homeTeamId;
    }

    public Long getAwayTeamId() {
        return awayTeamId;
    }

    public void setAwayTeamId(Long awayTeamId) {
        this.awayTeamId = awayTeamId;
    }

    public Integer getHomeScore() {
        return homeScore;
    }

    public void setHomeScore(Integer homeScore) {
        this.homeScore = homeScore;
    }

    public Integer getAwayScore() {
        return awayScore;
    }

    public void setAwayScore(Integer awayScore) {
        this.awayScore = awayScore;
    }
}
