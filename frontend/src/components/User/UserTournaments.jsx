import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { FaArrowLeft, FaCalendarAlt, FaUsers, FaListAlt, FaMoneyBillWave, FaUserTie } from 'react-icons/fa';
import styles from '../../styles/User/UserTournaments.module.css';

const UserTournaments = () => {
  const navigate = useNavigate();
  const [activeTab, setActiveTab] = useState('all');

  const allTournaments = [
    {
      id: 1,
      name: "Copa Primavera 2024",
      description: "Torneo oficial de temporada primavera",
      dates: "2024-02-01 - 2024-02-15",
      teams: "12/16 equipos",
      format: "Eliminación Directa",
      prize: "$50,000",
      organizer: "Liga Norte",
      status: "open",
      isMine: false
    },
    {
      id: 2,
      name: "Torneo Amistoso",
      description: "Torneo de un día con partidos cortos",
      dates: "2024-01-20 - 2024-01-20",
      teams: "8/8 equipos",
      format: "Todos contra Todos",
      prize: "$20,000",
      organizer: "Club Deportivo",
      status: "in_progress",
      isMine: true
    }
  ];

  // Filtrar torneos según la pestaña activa
  const filteredTournaments = activeTab === 'all' 
    ? allTournaments 
    : allTournaments.filter(tournament => tournament.isMine);

  const handleViewDetails = (tournamentId) => {
    navigate(`/user/tournaments/${tournamentId}`);
  };

  return (
    <div className={styles.container}>
      <div className={styles.header}>
        <button onClick={() => navigate(-1)} className={styles.backButton}>
          <FaArrowLeft />
        </button>
        <div className={styles.titleContainer}>
          <h1 className={styles.title}>Torneos</h1>
          <p className={styles.subtitle}>Participa en competencias y organiza torneos</p>
        </div>
      </div>

      <div className={styles.tabs}>
        <button 
          className={`${styles.tab} ${activeTab === 'all' ? styles.active : ''}`}
          onClick={() => setActiveTab('all')}
        >
          Todos los Torneos
        </button>
        <button 
          className={`${styles.tab} ${activeTab === 'my' ? styles.active : ''}`}
          onClick={() => setActiveTab('my')}
        >
          Mis Torneos
        </button>
      </div>

      <div className={styles.tournamentsList}>
        {filteredTournaments.length > 0 ? (
          filteredTournaments.map(tournament => (
            <div key={tournament.id} className={styles.tournamentCard}>
              <div className={styles.tournamentHeader}>
                <h3 className={styles.tournamentName}>{tournament.name}</h3>
                <span className={styles.tournamentStatus}>
                  {tournament.status === "open" ? "Abierto para inscripción" : "En curso"}
                </span>
              </div>
              
              <p className={styles.tournamentDescription}>{tournament.description}</p>
              
              <div className={styles.tournamentDetails}>
                <div className={styles.detailItem}>
                  <FaCalendarAlt className={styles.detailIcon} />
                  <span>{tournament.dates}</span>
                </div>
                <div className={styles.detailItem}>
                  <FaUsers className={styles.detailIcon} />
                  <span>{tournament.teams}</span>
                </div>
                <div className={styles.detailItem}>
                  <FaListAlt className={styles.detailIcon} />
                  <span>Formato: {tournament.format}</span>
                </div>
                <div className={styles.detailItem}>
                  <FaMoneyBillWave className={styles.detailIcon} />
                  <span>Premio: {tournament.prize}</span>
                </div>
                <div className={styles.detailItem}>
                  <FaUserTie className={styles.detailIcon} />
                  <span>Organizador: {tournament.organizer}</span>
                </div>
              </div>
              
              <div className={styles.tournamentActions}>
                <button 
                  className={styles.detailsButton}
                  onClick={() => handleViewDetails(tournament.id)}
                >
                  Ver Detalles
                </button>
                {tournament.status === "open" && (
                  <button className={styles.registerButton}>
                    {tournament.isMine ? "Administrar" : "Inscribir Equipo"}
                  </button>
                )}
              </div>
            </div>
          ))
        ) : (
          <div className={styles.emptyState}>
            {activeTab === 'my' 
              ? "No estás participando en ningún torneo actualmente" 
              : "No hay torneos disponibles en este momento"}
          </div>
        )}
      </div>
    </div>
  );
};

export default UserTournaments;