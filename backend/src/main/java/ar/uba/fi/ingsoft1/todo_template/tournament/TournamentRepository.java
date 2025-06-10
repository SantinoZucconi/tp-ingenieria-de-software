package ar.uba.fi.ingsoft1.todo_template.tournament;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TournamentRepository extends JpaRepository<Tournament,String> {
    public List<Tournament> findByStatus(TournamentStatus status);
}
