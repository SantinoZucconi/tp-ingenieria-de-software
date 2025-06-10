import React, { useState } from 'react';
import styles from '../../styles/Auth/SignUp.module.css';

const SignUp = ({ onClose, switchToLogin }) => {
  const [formData, setFormData] = useState({
    name: '',
    lastname: '',
    email: '',
    profilePicture: null,
    age: '',
    gender: '',
    zone: '',
    password: '',
    confirmPassword: ''
  });

  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const handleChange = (e) => {
    const { name, value, files } = e.target;
    setFormData(prev => ({
      ...prev,
      [name]: files ? files[0] : value
    }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    
    if (formData.password.length < 8) {
      setError('La contraseña debe tener al menos 8 caracteres');
      setLoading(false);
      return;
    }

    if (formData.password !== formData.confirmPassword) {
      setError('Las contraseñas no coinciden');
      setLoading(false);
      return;
    }
  
    if (formData.age && (formData.age < 18 || formData.age > 99)) {
      setError('La edad debe estar entre 18 y 99 años');
      setLoading(false);
      return;
    }

    try {
      const formDataToSend = new FormData();
      formDataToSend.append('name', formData.name);
      formDataToSend.append('lastname', formData.lastname);
      formDataToSend.append('email', formData.email);
      formDataToSend.append('password', formData.password);
      
      if (formData.profilePicture) formDataToSend.append('profilePicture', formData.profilePicture);
      if (formData.age) formDataToSend.append('age', parseInt(formData.age));
      if (formData.gender) formDataToSend.append('gender', formData.gender);
      if (formData.zone) formDataToSend.append('zone', formData.zone);
      
      console.log('Datos a enviar:', Object.fromEntries(formDataToSend.entries()));
      const response = await fetch('http://localhost:8080/users', {
        method: 'POST',
        body: formDataToSend,
      });
      
      const data = await response.json();
      
      if (!response.ok) {
        throw new Error(data.message || 'Error al registrarse');
      }
      
      alert('¡Cuenta creada con éxito! Ahora puedes iniciar sesión.');
      switchToLogin();
    } catch (error) {
      setError(error.message || 'Ocurrió un error durante el registro');
      console.error('Error de registro:', error);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className={styles.modalOverlay}>
      <div className={styles.modal}>
        <button className={styles.closeButton} onClick={onClose}>×</button>
        <h2 className={styles.modalTitle}>Crear Cuenta</h2>
        
        <form onSubmit={handleSubmit} className={styles.authForm}>
          <div className={styles.formRow}>
            <div className={styles.formGroup}>
              <label htmlFor="nombre" className={styles.formLabel}>Nombre</label>
              <input
                type="text"
                id="nombre"
                name="name"
                value={formData.name}
                onChange={handleChange}
                className={styles.formInput}
                required
              />
            </div>
            <div className={styles.formGroup}>
              <label htmlFor="apellido" className={styles.formLabel}>Apellido</label>
              <input
                type="text"
                id="apellido"
                name="lastname"
                value={formData.lastname}
                onChange={handleChange}
                className={styles.formInput}
                required
              />
            </div>
          </div>

          <div className={styles.formGroup}>
            <label htmlFor="email" className={styles.formLabel}>Email</label>
            <input
              type="email"
              id="email"
              name="email"
              value={formData.email}
              onChange={handleChange}
              className={styles.formInput}
              required
            />
          </div>

          <div className={styles.formGroup}>
            <label htmlFor="foto" className={styles.formLabel}>Foto (opcional)</label>
            <div className={styles.fileInputContainer}>
              <label htmlFor="foto" className={styles.fileInputLabel}>
                Seleccionar archivo
              </label>
              <input
                type="file"
                id="foto"
                name="profilePicture"
                onChange={handleChange}
                className={styles.fileInput}
                accept="image/*"
              />
              <span className={styles.fileInputText}>
                {formData.profilePicture ? formData.profilePicture.name : 'Sin archivos seleccionados'}
              </span>
            </div>
          </div>

          <div className={styles.formRow}>
            <div className={styles.formGroup}>
              <label htmlFor="edad" className={styles.formLabel}>Edad</label>
              <input
                type="number"
                id="edad"
                name="age"
                value={formData.age}
                onChange={handleChange}
                className={styles.formInput}
                min="16"
                max="99"
              />
            </div>
            <div className={styles.formGroup}>
              <label htmlFor="genero" className={styles.formLabel}>Género</label>
              <select
                id="genero"
                name="gender"
                value={formData.gender}
                onChange={handleChange}
                className={styles.formInput}
              >
                <option value="">Seleccionar</option>
                <option value="MALE">Masculino</option>
                <option value="FEMALE">Femenino</option>
                <option value="OTHER">Otro</option>
              </select>
            </div>
          </div>

          <div className={styles.formGroup}>
            <label htmlFor="zona" className={styles.formLabel}>Zona</label>
            <input
              type="text"
              id="zona"
              name="zone"
              value={formData.zone}
              onChange={handleChange}
              className={styles.formInput}
              placeholder="Ej: Centro, Norte, etc."
            />
          </div>

          <div className={styles.formGroup}>
            <label htmlFor="password" className={styles.formLabel}>Contraseña</label>
            <input
              type="password"
              id="password"
              name="password"
              value={formData.password}
              onChange={handleChange}
              className={styles.formInput}
              required
            />
          </div>

          <div className={styles.formGroup}>
            <label htmlFor="confirmPassword" className={styles.formLabel}>Confirmar Contraseña</label>
            <input
              type="password"
              id="confirmPassword"
              name="confirmPassword"
              value={formData.confirmPassword}
              onChange={handleChange}
              className={styles.formInput}
              required
            />
          </div>

          <button 
          type="submit" 
          className={`${styles.btn} ${styles.primaryBtn}`}
          disabled={loading}
        >
          {loading ? 'Procesando...' : 'Crear Cuenta'}
        </button>

          <div className={styles.switchContainer}>
            <p className={styles.switchText}>
              ¿Ya tienes cuenta?{' '}
              <span className={styles.switchLink} onClick={switchToLogin}>
                Inicia sesión aquí
              </span>
            </p>
          </div>
        </form>
      </div>
    </div>
  );
};

export default SignUp;