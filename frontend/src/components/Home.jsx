import React, { useState } from "react";
import styles from '../styles/Home.module.css';
import Login from './Auth/Login';
import SignUp from './Auth/SignUp';

export default function Home() {
  const [showLogin, setShowLogin] = useState(false);
  const [showRegister, setShowRegister] = useState(false);

  const showLoginModal = () => {
    setShowLogin(true);
    setShowRegister(false);
  }
  
  return (
    <div className={styles.container}>
      <header className={styles.header}>
        <div className={styles.logoContainer}>
          <div className={styles.logo}>Rolo F5</div>
        </div>
        <div className={styles.authButtons}>
          <button 
            className={styles.loginBtn}
            onClick={() => {
              setShowLogin(true);
              setShowRegister(false);
            }}
          >
            Iniciar Sesión
          </button>
          <button 
            className={styles.registerBtn}
            onClick={() => {
              setShowRegister(true);
              setShowLogin(false);
            }}
          >
            Registrarse
          </button>

        </div>
      </header>

      {showLogin && (
        <Login 
          onClose={() => setShowLogin(false)}
          switchToSignUp={() => {
            setShowRegister(true);
            setShowLogin(false);
          }}
        />
      )}

      {showRegister && (
        <SignUp 
          onClose={() => setShowRegister(false)}
          switchToLogin={() => {
            setShowLogin(true);
            setShowRegister(false);
          }}
        />
      )}

      <main className={styles.hero}>
        <h1 className={styles.heroTitle}>
          Reserva tu cancha de Fútbol
        </h1>
        <p className={styles.heroSubtitle}>
          Encuentra canchas, organiza partidos, crea equipos y participa en torneos.
          Todo en una sola plataforma.
        </p>
        <div className={styles.heroButtons}>
          <button className={`${styles.btn} ${styles.secondaryBtn}`} onClick={showLoginModal}>
            Comenzar Ahora
          </button>
        </div>
      </main>

      <section className={styles.features}>
        <h2 className={styles.sectionTitle}>
          ¿Qué puedes hacer?
        </h2>
        <div className={styles.featuresGrid}>
          <div className={styles.featureCard}>
            <div className={styles.featureIcon}>📍</div>
            <h3 className={styles.featureTitle}>Reservar Canchas</h3>
            <p className={styles.featureText}>
              Encuentra y reserva canchas en tu zona con disponibilidad en tiempo real
            </p>
          </div>
          <div className={styles.featureCard}>
            <div className={styles.featureIcon}>👥</div>
            <h3 className={styles.featureTitle}>Organizar Partidos</h3>
            <p className={styles.featureText}>
              Crea partidos abiertos o cerrados e invita a otros jugadores
            </p>
          </div>
          <div className={styles.featureCard}>
            <div className={styles.featureIcon}>🏆</div>
            <h3 className={styles.featureTitle}>Crear Equipos</h3>
            <p className={styles.featureText}>
              Forma tu equipo y participa en torneos y competencias
            </p>
          </div>
          <div className={styles.featureCard}>
            <div className={styles.featureIcon}>📅</div>
            <h3 className={styles.featureTitle}>Torneos</h3>
            <p className={styles.featureText}>
              Organiza y participa en torneos con diferentes formatos
            </p>
          </div>
        </div>
      </section>
    </div>
  );
}