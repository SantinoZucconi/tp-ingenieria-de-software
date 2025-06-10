package ar.uba.fi.ingsoft1.todo_template.match;

import java.time.LocalDate;
import java.time.LocalTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import ar.uba.fi.ingsoft1.todo_template.user.User;

public interface ClosedMatchRepository extends JpaRepository<ClosedMatch, Long> {
    
    @Query("SELECT DISTINCT m FROM closed_matches m " + 
            "JOIN FETCH m.reservation r " +
            "WHERE (:player MEMBER OF m.team1.members OR :player MEMBER OF m.team2.members)" + 
            "AND r.date > :currentDate " +
            "OR (r.date = :currentDate AND r.startHour >= :currentTime)")
    Page<ClosedMatch> findFutureMatchesByPlayer(User player, Pageable pageable,
            @Param("currentDate") LocalDate currentDate, @Param("currentTime") LocalTime currentTime);
    
    @Query("SELECT DISTINCT m FROM closed_matches m JOIN FETCH m.reservation r WHERE :player MEMBER OF m.team1.members OR :player MEMBER OF m.team2.members ORDER BY m.reservation.date, m.reservation.startHour")
    Page<ClosedMatch> findAllMatchesByPlayer(User player, Pageable pageable);
}
