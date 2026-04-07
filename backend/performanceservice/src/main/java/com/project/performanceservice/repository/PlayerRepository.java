package com.project.performanceservice.repository;

import com.project.performanceservice.model.Player;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PlayerRepository extends JpaRepository<Player, String> {
    List<Player>     findByPlayerIgnoreCase(String player);
    Optional<Player> findFirstByPlayerIgnoreCase(String player);
    List<Player>     findByPlayerContainingIgnoreCase(String query);
    List<Player>     findByTeamIgnoreCase(String team);
    List<Player>     findByTournamentIgnoreCase(String tournament);
    List<Player>     findByPlayerUuid(String playerUuid);
}