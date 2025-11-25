package com.joyride.netlabjoyridebe.repository;

import com.joyride.netlabjoyridebe.model.Player;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PlayerRepository extends JpaRepository<Player, UUID> {
    
    /**
     * Find player by username
     * @param username the username to search for
     * @return Optional containing the player if found
     */
    Optional<Player> findByUsername(String username);
    
    /**
     * Check if a player exists with the given username
     * @param username the username to check
     * @return true if player exists, false otherwise
     */
    boolean existsByUsername(String username);
    
    /**
     * Find top players by high score
     * @param limit maximum number of players to return
     * @return List of players ordered by high score descending
     */
    @Query("SELECT p FROM Player p ORDER BY p.highScore DESC")
    List<Player> findTopPlayersByHighScore(@Param("limit") int limit);
    
    /**
     * Find players with high score greater than specified value
     * @param minScore minimum high score
     * @return List of players with high score above the threshold
     */
    List<Player> findByHighScoreGreaterThan(Integer minScore);
    
    /**
     * Find players ordered by total coins collected
     * @return List of players ordered by total coins descending
     */
    List<Player> findAllByOrderByTotalCoinsDesc();
    
    /**
     * Find players ordered by total distance travelled
     * @return List of players ordered by total distance descending
     */
    List<Player> findAllByOrderByTotalDistanceTravelledDesc();
}
