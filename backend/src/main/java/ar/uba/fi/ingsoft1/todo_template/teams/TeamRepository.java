package ar.uba.fi.ingsoft1.todo_template.teams;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TeamRepository extends JpaRepository<Team, String> {
    @Query("SELECT t FROM team t JOIN FETCH t.members m WHERE m.id = :userId")
    Page<Team> findTeamsByMember(@Param("userId")Long userId, Pageable pageable);
}