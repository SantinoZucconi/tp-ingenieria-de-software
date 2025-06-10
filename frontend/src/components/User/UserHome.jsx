import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import styles from '../../styles/User/UserHome.module.css';

const UserHome = ({ userName = "Usuario" }) => {
  const [showLogoutPopup, setShowLogoutPopup] = useState(false);
  const navigate = useNavigate();

  const handleLogout = () => {
    setShowLogoutPopup(true);

    setTimeout(() => {
      setShowLogoutPopup(false);
      // Falta tirar el token y refreshToken del localStorage
      console.log("Sesión cerrada");
      navigate('/');
    }, 2000);
  };

  const menuItems = [
    { emoji: "⚽", title: "Crear Partido", path: "/user/match" },
    { emoji: "🏟️", title: "Ver Canchas", path: "/user/fields" },
    { emoji: "👥", title: "Crear Equipo", path: "/user/teams" },
    { emoji: "🏆", title: "Torneos", path: "/user/tournaments" }
  ];

  const handleCardClick = (path) => {
    navigate(path);
  };

  return (
    <div className={styles.appContainer}>
      {showLogoutPopup && (
        <div className={styles.logoutPopup}>
          <div className={styles.popupContent}>
            <div className={styles.spinner}></div>
            <span>Cerrando sesión...</span>
          </div>
        </div>
      )}

      <header className={styles.header}>
        <div className={styles.logo}>Rolo F5</div>
        <div className={styles.headerRight}>
          <div className={styles.userGreeting}>Hola {userName}</div>
          <button className={styles.logoutButton} onClick={handleLogout}>
            Cerrar sesión
          </button>
        </div>
      </header>

      <main className={styles.mainContent}>
        <div className={styles.welcomeSection}>
          <h1 className={styles.welcomeTitle}>¡Bienvenido, {userName}!</h1>
          <p className={styles.welcomeSubtitle}>Aquí tienes un resumen de tu actividad reciente</p>
        </div>

        <div className={styles.cardsContainer}>
          {menuItems.map((item, index) => (
            <div 
              key={index} 
              className={`${styles.card} ${styles.actions}`} 
              onClick={() => handleCardClick(item.path)}
              role="button"
              tabIndex="0"
            >
              <div className={styles.cardEmoji}>{item.emoji}</div>
              <h3 className={styles.cardTitle}>{item.title}</h3>
            </div>
          ))}
        </div>

        <div className={styles.cardsContainer}>
          <div className={styles.card}>
            <h1 className={styles.cardMainTitle}>Próximos Partidos</h1>
            <p className={styles.cardDescription}>Tus partidos programados</p>
          </div>
          <div className={styles.card}>
            <h1 className={styles.cardMainTitle}>Mis Equipos</h1>
            <p className={styles.cardDescription}>Equipos en los que participas</p>
          </div>
        </div>

      </main>
    </div>
  );
};

export default UserHome;