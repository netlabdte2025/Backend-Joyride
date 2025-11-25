package com.joyride.netlabjoyridebe.service;

import com.joyride.netlabjoyridebe.model.Score;
import com.joyride.netlabjoyridebe.repository.ScoreRepository;
import com.joyride.netlabjoyridebe.repository.PlayerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class ScoreService {
    
    @Autowired
    private ScoreRepository scoreRepository;
    
    @Autowired
    private PlayerRepository playerRepository;
    
    @Autowired
    private PlayerService playerService;
    
    /**
     * Create a new score and update player statistics
     * @param score the score to create
     * @return the created score
     * @throws RuntimeException if player not found
     */
    @Transactional
    public Score createScore(Score score) {
        // Verify player exists
        if (!playerRepository.existsById(score.getPlayerId())) {
            throw new RuntimeException("Player not found with ID: " + score.getPlayerId());
        }
        
        // Save the score
        Score savedScore = scoreRepository.save(score);
        
        // Update player statistics
        playerService.updatePlayerStats(
            score.getPlayerId(),
            score.getValue(),
            score.getCoinsCollected(),
            score.getDistanceTravelled()
        );
        
        return savedScore;
    }
    
    /**
     * Get score by ID
     * @param scoreId the score ID
     * @return Optional containing the score if found
     */
    public Optional<Score> getScoreById(UUID scoreId) {
        return scoreRepository.findById(scoreId);
    }
    
    /**
     * Get all scores
     * @return List of all scores
     */
    public List<Score> getAllScores() {
        return scoreRepository.findAll();
    }
    
    /**
     * Get scores by player ID
     * @param playerId the player ID
     * @return List of scores for the specified player
     */
    public List<Score> getScoresByPlayerId(UUID playerId) {
        return scoreRepository.findByPlayerId(playerId);
    }
    
    /**
     * Get scores by player ID ordered by value
     * @param playerId the player ID
     * @return List of scores ordered by value descending
     */
    public List<Score> getScoresByPlayerIdOrderByValue(UUID playerId) {
        return scoreRepository.findByPlayerIdOrderByValueDesc(playerId);
    }
    
    /**
     * Get leaderboard (top scores)
     * @param limit maximum number of scores to return
     * @return List of top scores
     */
    public List<Score> getLeaderboard(int limit) {
        return scoreRepository.findTopScores(limit);
    }
    
    /**
     * Get highest score for a player
     * @param playerId the player ID
     * @return Optional containing the highest score if found
     */
    public Optional<Score> getHighestScoreByPlayerId(UUID playerId) {
        List<Score> scores = scoreRepository.findHighestScoreByPlayerId(playerId);
        return scores.isEmpty() ? Optional.empty() : Optional.of(scores.get(0));
    }
    
    /**
     * Get scores above a certain value
     * @param minValue minimum score value
     * @return List of scores above the threshold
     */
    public List<Score> getScoresAboveValue(Integer minValue) {
        return scoreRepository.findByValueGreaterThan(minValue);
    }
    
    /**
     * Get recent scores ordered by creation date
     * @return List of scores ordered by creation date descending
     */
    public List<Score> getRecentScores() {
        return scoreRepository.findAllByOrderByCreatedAtDesc();
    }
    
    /**
     * Get total coins collected by a player
     * @param playerId the player ID
     * @return Total coins collected
     */
    public Integer getTotalCoinsByPlayerId(UUID playerId) {
        Integer total = scoreRepository.getTotalCoinsByPlayerId(playerId);
        return total != null ? total : 0;
    }
    
    /**
     * Get total distance travelled by a player
     * @param playerId the player ID
     * @return Total distance travelled
     */
    public Integer getTotalDistanceByPlayerId(UUID playerId) {
        Integer total = scoreRepository.getTotalDistanceByPlayerId(playerId);
        return total != null ? total : 0;
    }
    
    /**
     * Update a score
     * @param scoreId the score ID
     * @param updatedScore the updated score data
     * @return the updated score
     * @throws RuntimeException if score not found
     */
    public Score updateScore(UUID scoreId, Score updatedScore) {
        Score existingScore = scoreRepository.findById(scoreId)
                .orElseThrow(() -> new RuntimeException("Score not found with ID: " + scoreId));
        
        // Update only non-null fields
        if (updatedScore.getValue() != null) {
            existingScore.setValue(updatedScore.getValue());
        }
        
        if (updatedScore.getCoinsCollected() != null) {
            existingScore.setCoinsCollected(updatedScore.getCoinsCollected());
        }
        
        if (updatedScore.getDistanceTravelled() != null) {
            existingScore.setDistanceTravelled(updatedScore.getDistanceTravelled());
        }
        
        return scoreRepository.save(existingScore);
    }
    
    /**
     * Delete score by ID
     * @param scoreId the score ID
     * @throws RuntimeException if score not found
     */
    public void deleteScore(UUID scoreId) {
        if (!scoreRepository.existsById(scoreId)) {
            throw new RuntimeException("Score not found with ID: " + scoreId);
        }
        scoreRepository.deleteById(scoreId);
    }
    
    /**
     * Delete all scores for a player
     * @param playerId the player ID
     */
    public void deleteScoresByPlayerId(UUID playerId) {
        List<Score> playerScores = scoreRepository.findByPlayerId(playerId);
        scoreRepository.deleteAll(playerScores);
    }
}
