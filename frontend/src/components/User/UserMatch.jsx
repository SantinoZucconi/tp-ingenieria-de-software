import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { FaArrowLeft } from 'react-icons/fa';
import styles from '../../styles/User/UserMatch.module.css';

const UserMatch = () => {
  const [activeStep, setActiveStep] = useState(0);
  const [showCreatedPopup, setShowCreatedPopup] = useState(false);
  const [matchData, setMatchData] = useState({
    matchType: '',
    field: '',
    date: '',
    time: '',
    duration: 60,
    description: '',
    team1: '',
    team2: ''
  });
  const navigate = useNavigate();

  const handleInputChange = (e) => {
    const { name, value } = e.target;
    setMatchData(prev => ({ ...prev, [name]: value }));
  };

  const availableFields = ['Cancha Los Pinos', 'Complejo Deportivo Norte', 'Estadio Municipal'];
  const availableTimes = ['18:00', '19:30', '21:00', '22:30'];
  const durations = [60, 90, 120];
  const userTeams = ['Los Tigres', 'Águilas FC', 'Dragones FC', 'Leones del Sur']; // Equipos del usuario

  const getSteps = () => {
    const baseSteps = [
      {
        title: "Tipo de Partido",
        content: (
          <div className={styles.stepContent}>
            <h3>Selecciona el tipo de partido</h3>
            <div className={styles.radioGroup}>
              <label className={styles.radioOption}>
                <input
                  type="radio"
                  name="matchType"
                  value="open"
                  checked={matchData.matchType === 'open'}
                  onChange={handleInputChange}
                />
                <div className={styles.radioCustom}></div>
                <span>Partido Abierto (jugadores individuales)</span>
              </label>
              
              <label className={styles.radioOption}>
                <input
                  type="radio"
                  name="matchType"
                  value="closed"
                  checked={matchData.matchType === 'closed'}
                  onChange={handleInputChange}
                />
                <div className={styles.radioCustom}></div>
                <span>Partido Cerrado (equipos)</span>
              </label>
            </div>
          </div>
        )
      },
      {
        title: "Seleccionar Cancha",
        content: (
          <div className={styles.stepContent}>
            <h3>Elige una cancha disponible</h3>
            <select 
              name="field" 
              value={matchData.field} 
              onChange={handleInputChange}
              className={styles.selectInput}
            >
              <option value="">Seleccionar cancha</option>
              {availableFields.map(field => (
                <option key={field} value={field}>{field}</option>
              ))}
            </select>
            
            {matchData.field && (
              <div className={styles.fieldPreview}>
                <p>Cancha seleccionada: <strong>{matchData.field}</strong></p>
              </div>
            )}
          </div>
        )
      },
      {
        title: "Fecha y Hora",
        content: (
          <div className={styles.stepContent}>
            <h3>Selecciona fecha y horario</h3>
            
            <div className={styles.dateTimeContainer}>
              <div className={styles.inputGroup}>
                <label>Fecha</label>
                <input
                  type="date"
                  name="date"
                  value={matchData.date}
                  onChange={handleInputChange}
                  className={styles.dateInput}
                />
              </div>
              
              <div className={styles.inputGroup}>
                <label>Horario disponible</label>
                <select
                  name="time"
                  value={matchData.time}
                  onChange={handleInputChange}
                  className={styles.selectInput}
                >
                  <option value="">Seleccionar hora</option>
                  {availableTimes.map(time => (
                    <option key={time} value={time}>{time}</option>
                  ))}
                </select>
              </div>
            </div>
            
            {matchData.date && matchData.time && (
              <div className={styles.timePreview}>
                <p>Programado para: <strong>{matchData.date} a las {matchData.time}</strong></p>
              </div>
            )}
          </div>
        )
      }
    ];

    if (matchData.matchType === 'closed') {
      baseSteps.splice(2, 0, {
        title: "Seleccionar Equipos",
        content: (
          <div className={styles.stepContent}>
            <h3>Selecciona los equipos participantes</h3>
            
            <div className={styles.teamSelection}>
              <div className={styles.teamInput}>
                <label>Equipo Local</label>
                <select
                  name="team1"
                  value={matchData.team1}
                  onChange={handleInputChange}
                  className={styles.selectInput}
                >
                  <option value="">Seleccionar equipo</option>
                  {userTeams.map(team => (
                    <option key={`team1-${team}`} value={team}>{team}</option>
                  ))}
                </select>
              </div>
              
              <div className={styles.vsSeparator}>VS</div>
              
              <div className={styles.teamInput}>
                <label>Equipo Visitante</label>
                <select
                  name="team2"
                  value={matchData.team2}
                  onChange={handleInputChange}
                  className={styles.selectInput}
                >
                  <option value="">Seleccionar equipo</option>
                  {userTeams
                    .filter(team => team !== matchData.team1)
                    .map(team => (
                      <option key={`team2-${team}`} value={team}>{team}</option>
                    ))}
                </select>
              </div>
            </div>
            
            {(matchData.team1 && matchData.team2) && (
              <div className={styles.teamsPreview}>
                <p>Partido: <strong>{matchData.team1} vs {matchData.team2}</strong></p>
              </div>
            )}
          </div>
        )
      });
    }

    baseSteps.push(
      {
        title: "Duración y Detalles",
        content: (
          <div className={styles.stepContent}>
            <h3>Configura los detalles finales</h3>
            
            <div className={styles.inputGroup}>
              <label>Duración (minutos)</label>
              <select
                name="duration"
                value={matchData.duration}
                onChange={handleInputChange}
                className={styles.selectInput}
              >
                {durations.map(dur => (
                  <option key={dur} value={dur}>{dur} minutos</option>
                ))}
              </select>
            </div>
            
            <div className={styles.inputGroup}>
              <label>Descripción (opcional)</label>
              <textarea
                name="description"
                value={matchData.description}
                onChange={handleInputChange}
                className={styles.textareaInput}
                placeholder="Información adicional sobre el partido..."
              />
            </div>
          </div>
        )
      },
      {
        title: "Resumen",
        content: (
          <div className={styles.stepContent}>
            <h3>Revisa los datos del partido</h3>
            
            <div className={styles.summaryContainer}>
              <div className={styles.summaryItem}>
                <span>Tipo:</span>
                <strong>{matchData.matchType === 'open' ? 'Partido Abierto' : 'Partido Cerrado'}</strong>
              </div>
              {matchData.matchType === 'closed' && (
                <>
                  <div className={styles.summaryItem}>
                    <span>Equipos:</span>
                    <strong>{matchData.team1} vs {matchData.team2}</strong>
                  </div>
                </>
              )}
              <div className={styles.summaryItem}>
                <span>Cancha:</span>
                <strong>{matchData.field}</strong>
              </div>
              <div className={styles.summaryItem}>
                <span>Fecha y Hora:</span>
                <strong>{matchData.date} a las {matchData.time}</strong>
              </div>
              <div className={styles.summaryItem}>
                <span>Duración:</span>
                <strong>{matchData.duration} minutos</strong>
              </div>
              {matchData.description && (
                <div className={styles.summaryItem}>
                  <span>Descripción:</span>
                  <strong>{matchData.description}</strong>
                </div>
              )}
            </div>
          </div>
        )
      }
    );

    return baseSteps;
  };

  const steps = getSteps();

  const handleNext = () => {
    if (matchData.matchType === 'closed' && activeStep === 2 && (!matchData.team1 || !matchData.team2)) {
      return;
    }
    setActiveStep(prev => prev + 1);
  };

  const handleBack = () => setActiveStep(prev => prev - 1);
  
  const handleBackToHome = () => {
    navigate('/user/home');
  };

  const handleSubmit = () => {
    console.log("Partido creado:", matchData);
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
                    <span>¡Partido creado exitosamente!</span>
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
          <h1 className={styles.mainTitle}>Crear Partido</h1>
          <p className={styles.subtitle}>Organiza un nuevo partido de fútbol 5</p>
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
            disabled={
              (activeStep === 0 && !matchData.matchType) ||
              (activeStep === 1 && !matchData.field) ||
              (activeStep === 2 && matchData.matchType === 'closed' && (!matchData.team1 || !matchData.team2)) ||
              (activeStep === (matchData.matchType === 'closed' ? 3 : 2) && (!matchData.date || !matchData.time))
            }
          >
            Siguiente
          </button>
        ) : (
          <button onClick={handleSubmit} className={styles.submitButton}>
            Crear Partido
          </button>
        )}
      </div>
    </div>
  );
};

export default UserMatch;