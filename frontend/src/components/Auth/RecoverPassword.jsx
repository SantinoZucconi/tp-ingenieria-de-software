import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { FiArrowLeft } from 'react-icons/fi';
import styles from '../../styles/Auth/RecoverPassword.module.css';

const RecoveryPassword = () => {
  const [password, setPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');
  const [error, setError] = useState('');
  const [isSuccess, setIsSuccess] = useState(false);
  const navigate = useNavigate();

  const handleSubmit = (e) => {
    e.preventDefault();
    
    if (password !== confirmPassword) {
      setError('Las contraseñas no coinciden');
      return;
    }
    
    if (password.length < 8) {
      setError('La contraseña debe tener al menos 8 caracteres');
      return;
    }
    
    // Aquí iría la lógica para enviar la nueva contraseña al servidor
    console.log('Nueva contraseña:', password);
    setIsSuccess(true);
    setError('');
  };

  if (isSuccess) {
    return (
      <div className={styles.container}>
        <div className={styles.header}>
          <button 
            onClick={() => navigate('/')} 
            className={styles.backButton}
          >
            <FiArrowLeft size={24} />
          </button>
          <h1 className={styles.title}>Contraseña Actualizada</h1>
        </div>

        <div className={styles.successContainer}>
          <p className={styles.successMessage}>
            Tu contraseña ha sido actualizada exitosamente.
          </p>
          <button 
            onClick={() => navigate('/')} 
            className={styles.loginButton}
          >
            Volver al Login
          </button>
        </div>
      </div>
    );
  }

  return (
    <div className={styles.container}>
      <div className={styles.header}>
        <button 
          onClick={() => navigate('/')} 
          className={styles.backButton}
        >
          <FiArrowLeft size={24} />
        </button>
        <h1 className={styles.title}>Restablecer Contraseña</h1>
      </div>

      <p className={styles.instructions}>
        Crea una nueva contraseña para tu cuenta
      </p>

      <form onSubmit={handleSubmit} className={styles.form}>
        <div className={styles.inputGroup}>
          <label htmlFor="password" className={styles.label}>Nueva Contraseña</label>
          <input
            type="password"
            id="password"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            className={styles.input}
            required
            minLength="8"
          />
        </div>

        <div className={styles.inputGroup}>
          <label htmlFor="confirmPassword" className={styles.label}>Confirmar Contraseña</label>
          <input
            type="password"
            id="confirmPassword"
            value={confirmPassword}
            onChange={(e) => setConfirmPassword(e.target.value)}
            className={styles.input}
            required
            minLength="8"
          />
        </div>

        {error && <p className={styles.error}>{error}</p>}

        <button type="submit" className={styles.submitButton}>
          Restablecer Contraseña
        </button>
      </form>
    </div>
  );
};

export default RecoveryPassword;