package com.joyride.netlabjoyridebe.repository;

import com.joyride.netlabjoyridebe.model.Score;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ScoreRepository extends JpaRepository<Score, UUID> {
    
    /**
     * Find scores by player ID
     * @param playerId the player ID to search for
     * @return List of scores for the specified player
     */
    List<Score> findByPlayerId(UUID playerId);
    
    /**
     * Find scores by player ID ordered by value descending
     * @param playerId the player ID to search for
     * @return List of scores ordered by value descending
     */
    List<Score> findByPlayerIdOrderByValueDesc(UUID playerId);
    
    /**
     * Find top scores (leaderboard)
     * @param limit maximum number of scores to return
     * @return List of top scores ordered by value descending
     */
    @Query("SELECT s FROM Score s ORDER BY s.value DESC")
    List<Score> findTopScores(@Param("limit") int limit);
    
    /**
     * Find highest score for a specific player
     * @param playerId the player ID
     * @return The highest score for the player
     */
    @Query("SELECT s FROM Score s WHERE s.playerId = :playerId ORDER BY s.value DESC")
    List<Score> findHighestScoreByPlayerId(@Param("playerId") UUID playerId);
    
    /**
     * Find scores with value greater than specified threshold
     * @param minValue minimum score value
     * @return List of scores above the threshold
     */
    List<Score> findByValueGreaterThan(Integer minValue);
    
    /**
     * Find all scores ordered by creation date
     * @return List of scores ordered by created date descending
     */
    List<Score> findAllByOrderByCreatedAtDesc();
    
    /**
     * Get total coins collected by a player
     * @param playerId the player ID
     * @return Total coins collected across all scores
     */
    @Query("SELECT SUM(s.coinsCollected) FROM Score s WHERE s.playerId = :playerId")
    Integer getTotalCoinsByPlayerId(@Param("playerId") UUID playerId);
    
    /**
     * Get total distance travelled by a player
     * @param playerId the player ID
     * @return Total distance travelled across all scores
     */
    @Query("SELECT SUM(s.distanceTravelled) FROM Score s WHERE s.playerId = :playerId")
    Integer getTotalDistanceByPlayerId(@Param("playerId") UUID playerId);
}
