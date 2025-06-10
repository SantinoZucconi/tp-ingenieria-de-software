import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import styles from '../../styles/Auth/Login.module.css';
import { useAuth } from '../Auth/AuthProvider.jsx';

const Login = ({ onClose, switchToSignUp }) => {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const navigate = useNavigate();
  const { setToken } = useAuth();

  const handleForgotPassword = () => {
    navigate('/forgotPassword');
  }

  const handleSubmit = async (e) => {
    e.preventDefault();
    
    if (!email || !password) {
      setError('Por favor, complete todos los campos');
      return;
    }
    
    setError('');
    setLoading(true);
    
    try {
      const response = await fetch('http://localhost:8080/sessions', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({ 
          username: email, 
          password 
        }),
      });
      
      if (!response.ok) {
        const contentType = response.headers.get("content-type");
        if (contentType && contentType.indexOf("application/json") !== -1) {
          const errorData = await response.json();
          throw new Error(typeof errorData === 'string' ? errorData : (errorData.message || 'Error al iniciar sesión'));
        } else {
          const errorText = await response.text();
          throw new Error(errorText || `Error ${response.status}: ${response.statusText}`);
        }
      }
      
      const data = await response.json();
      setToken(data.accessToken);

      if (data.role == 'USER') {
        window.location.href = '/user/home';
      }
      else if (data.role == 'ADMIN') {
        window.location.href = '/admin/home';
      }
      
    } catch (error) {
      console.error('Error de login:', error);
      setError(error.message || 'Error al iniciar sesión. Verifique sus credenciales.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className={styles.modalOverlay}>
      <div className={styles.modal}>
        <button className={styles.closeButton} onClick={onClose}>×</button>
        <div className={styles.logo}>F5</div>
        <h2 className={styles.modalTitle}>Iniciar Sesión</h2>
        <p className={styles.modalSubtitle}>Ingresa a tu cuenta para acceder a la plataforma</p>
        
        <form onSubmit={handleSubmit} className={styles.authForm}>
          <div className={styles.formGroup}>
            <label htmlFor="email" className={styles.formLabel}>Email</label>
            <input
              type="email"
              id="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              className={styles.formInput}
              placeholder="tu@email.com"
              required
              disabled={loading}
            />
          </div>
          
          <div className={styles.formGroup}>
            <label htmlFor="password" className={styles.formLabel}>Contraseña</label>
            <input
              type="password"
              id="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              className={styles.formInput}
              required
              disabled={loading}
            />
          </div>
          
          <button 
            type="submit" 
            className={`${styles.btn} ${styles.primaryBtn}`}
            disabled={loading}
          >
            {loading ? 'Cargando...' : 'Iniciar Sesión'}
          </button>
          
          <div className={styles.linksContainer}>
            <a href="#" className={styles.link} onClick={handleForgotPassword}>¿Olvidaste tu contraseña?</a>
            <p className={styles.switchText}>
              ¿No tienes cuenta?{' '}
              <span className={styles.switchLink} onClick={switchToSignUp}>
                Regístrate aquí
              </span>
            </p>
          </div>
        </form>
      </div>
    </div>
  );
};

export default Login;