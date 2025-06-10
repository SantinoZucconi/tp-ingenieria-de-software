import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { FiArrowLeft } from 'react-icons/fi';
import styles from '../../styles/Auth/ForgotPassword.module.css';

const ForgotPassword = () => {
  const [email, setEmail] = useState('');
  const [isSubmitted, setIsSubmitted] = useState(false);
  const navigate = useNavigate();

  const handleSubmit = (e) => {
    e.preventDefault();
    // Lógica para enviar el email de recuperación
    console.log('Email enviado a:', email);
    setIsSubmitted(true);
  };

  return (
    <div className={styles.container}>
      <div className={styles.header}>
        <button 
          onClick={() => navigate('/')} 
          className={styles.backButton}
        >
          <FiArrowLeft size={24} />
        </button>
        <h1 className={styles.title}>Recuperar Contraseña</h1>
      </div>

      {!isSubmitted ? (
        <>
          <p className={styles.instructions}>
            Ingresa tu email para recibir un enlace de recuperación
          </p>

          <form onSubmit={handleSubmit} className={styles.form}>
            <div className={styles.inputGroup}>
              <label htmlFor="email" className={styles.label}>Email</label>
              <input
                type="email"
                id="email"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                placeholder="tu@email.com"
                className={styles.input}
                required
              />
            </div>

            <button type="submit" className={styles.submitButton}>
              Enviar Enlace de Recuperación
            </button>
          </form>
        </>
      ) : (
        <div className={styles.successMessage}>
          <p>¡Hemos enviado un enlace de recuperación a tu email!</p>
          <p>Por favor revisa tu bandeja de entrada.</p>
        </div>
      )}

      <button 
        onClick={() => navigate('/login')} 
        className={styles.backToLogin}
      >
        Volver al login
      </button>
    </div>
  );
};

export default ForgotPassword;