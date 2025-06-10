import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import styles from '../../styles/User/UserTeams.module.css';
import { FaArrowLeft } from 'react-icons/fa';

const UserTeams = () => {
  const [activeStep, setActiveStep] = useState(0);
  const [showCreatedPopup, setShowCreatedPopup] = useState(false);
  const [teamData, setTeamData] = useState({
    name: '',
    description: '',
    logo: null,
    primaryColor: '#22c55e',
    secondaryColor: '#ffffff',
    level: ''
  });

  const getContrastColor = (hexColor) => {
    const r = parseInt(hexColor.substr(1, 2), 16);
    const g = parseInt(hexColor.substr(3, 2), 16);
    const b = parseInt(hexColor.substr(5, 2), 16);
    const brightness = (r * 299 + g * 587 + b * 114) / 1000;
    return brightness > 128 ? '#000000' : '#ffffff';
  };

  const levels = ['Principiante', 'Intermedio', 'Avanzado', 'Competitivo'];
  const navigate = useNavigate();

  const handleNext = () => setActiveStep(prev => prev + 1);
  const handleBack = () => setActiveStep(prev => prev - 1);
  
  const handleInputChange = (e) => {
    const { name, value } = e.target;
    setTeamData(prev => ({ ...prev, [name]: value }));
  };

  const handleFileChange = (e) => {
    setTeamData(prev => ({ ...prev, logo: e.target.files[0] }));
  };

  const steps = [
    {
      title: "Información Básica",
      content: (
        <div className={styles.stepContent}>
          <h3>Datos principales del equipo</h3>
          
          <div className={styles.inputGroup}>
            <label>Nombre del Equipo *</label>
            <input
              type="text"
              name="name"
              value={teamData.name}
              onChange={handleInputChange}
              placeholder="Ej: Los Tigres"
              className={styles.textInput}
              required
            />
          </div>
          
          <div className={styles.inputGroup}>
            <label>Descripción</label>
            <textarea
              name="description"
              value={teamData.description}
              onChange={handleInputChange}
              placeholder="Describe tu equipo, estilo de juego, objetivos..."
              className={styles.textareaInput}
            />
          </div>
        </div>
      )
    },
    {
      title: "Apariencia",
      content: (
        <div className={styles.stepContent}>
          <h3>Personaliza la apariencia de tu equipo</h3>
          
          <div className={styles.inputGroup}>
            <label>Logo del Equipo (opcional)</label>
            <div className={styles.fileInputContainer}>
              <input
                type="file"
                id="logo"
                name="logo"
                onChange={handleFileChange}
                className={styles.fileInput}
                accept="image/*"
              />
              <label htmlFor="logo" className={styles.fileInputLabel}>
                {teamData.logo ? teamData.logo.name : 'Choose File'}
              </label>
              <span className={styles.fileInputText}>
                {teamData.logo ? '' : 'No file chosen'}
              </span>
            </div>
            <p className={styles.helperText}>Sube una imagen para el logo de tu equipo</p>
          </div>
          
          <div className={styles.colorGroup}>
            <div className={styles.colorInput}>
              <label>Color Principal</label>
              <input
                type="color"
                name="primaryColor"
                value={teamData.primaryColor}
                onChange={handleInputChange}
                className={styles.colorPicker}
              />
              <span>{teamData.primaryColor}</span>
            </div>
            
            <div className={styles.colorInput}>
              <label>Color Secundario</label>
              <input
                type="color"
                name="secondaryColor"
                value={teamData.secondaryColor}
                onChange={handleInputChange}
                className={styles.colorPicker}
              />
              <span>{teamData.secondaryColor}</span>
            </div>
          </div>
        </div>
      )
    },
    {
      title: "Configuración",
      content: (
        <div className={styles.stepContent}>
          <h3>Configuración adicional del equipo</h3>
          
          <div className={styles.inputGroup}>
            <label>Nivel del Equipo</label>
            <select
              name="level"
              value={teamData.level}
              onChange={handleInputChange}
              className={styles.selectInput}
            >
              <option value="">Seleccionar nivel</option>
              {levels.map(level => (
                <option key={level} value={level}>{level}</option>
              ))}
            </select>
          </div>
        </div>
      )
    },
    {
      title: "Resumen",
      content: (
        <div className={styles.stepContent}>
          <h3>Revisa los datos de tu equipo</h3>
          
          <div className={styles.previewContainer}>
            <div 
              className={styles.previewHeader}
              style={{
                background: teamData.primaryColor,
                color: getContrastColor(teamData.primaryColor)
              }}
            >
              {teamData.logo && (
                <div className={styles.previewLogo}>
                  <img 
                    src={URL.createObjectURL(teamData.logo)} 
                    alt="Logo del equipo" 
                  />
                </div>
              )}
              <h4 className={styles.previewName}>{teamData.name || 'Nombre del Equipo'}</h4>
            </div>
            
            <div className={styles.previewBody}>
              <p>{teamData.description || 'Descripción del equipo'}</p>
              
              <div className={styles.previewDetails}>
                <div className={styles.previewDetail}>
                  <span>Nivel:</span>
                  <strong>{teamData.level || 'No especificado'}</strong>
                </div>
                <div className={styles.previewDetail}>
                  <span>Colores:</span>
                  <div className={styles.colorPreview}>
                    <span 
                      className={styles.colorBox} 
                      style={{ backgroundColor: teamData.primaryColor }}
                    />
                    <span 
                      className={styles.colorBox} 
                      style={{ backgroundColor: teamData.secondaryColor }}
                    />
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      )
    }
  ];

  const handleBackToHome = () => {
    navigate('/user/home');
  }

  const handleSubmit = () => {
    console.log("Equipo creado:", teamData);
    setShowCreatedPopup(true);

    setTimeout(() => {
      setShowCreatedPopup(false);
      navigate('/user/home');
    }, 2000);
  };

  return (
    <div className={styles.container}>
        {showCreatedPopup && (
        <div className={styles.createdPopup}>
          <div className={styles.popupContent}>
            <div className={styles.checkmark}>✓</div>
            <span>¡Equipo creado exitosamente!</span>
          </div>
        </div>
      )}

        <div className={styles.header}>
            <button 
                onClick={handleBackToHome} 
                className={styles.backButton}
                >
                <FaArrowLeft />
            </button>
            <div className={styles.titleContainer}>
                <h1 className={styles.mainTitle}>Crear Equipo</h1>
                <p className={styles.subtitle}>Forma tu equipo y comienza a competir</p>
            </div>
        </div>
      
      <div className={styles.stepper}>
        {steps.map((step, index) => (
          <div 
            key={index} 
            className={`${styles.step} ${index === activeStep ? styles.active : ''} ${index < activeStep ? styles.completed : ''}`}
          >
            <div className={styles.stepNumber}>{index + 1}</div>
            <div className={styles.stepTitle}>{step.title}</div>
          </div>
        ))}
      </div>
      
      <div className={styles.stepWrapper}>
        {steps[activeStep].content}
      </div>
      
      <div className={styles.actions}>
        {activeStep > 0 && (
            <button 
                onClick={handleBack} 
                className={styles.secondaryButton}
            >
                Volver
            </button>
        )}
        
        {activeStep < steps.length - 1 ? (
          <button 
            onClick={handleNext} 
            className={styles.primaryButton}
            disabled={activeStep === 0 && !teamData.name}
          >
            Siguiente
          </button>
        ) : (
          <button onClick={handleSubmit} className={styles.submitButton}>
            Crear Equipo
          </button>
        )}
      </div>
    </div>
  );
};

export default UserTeams;