import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import styles from '../../styles/User/UserFields.module.css';
import { FaArrowLeft } from 'react-icons/fa';
import { useAuth } from '../Auth/AuthProvider.jsx';

const UserFields = () => {
  const navigate = useNavigate();
  const [fields, setFields] = useState([]);
  const [error, setError] = useState(null);

  const { token } = useAuth();

  useEffect(() => {
    if (!token) return;

    const fetchFields = async () => {
      try {
        const fieldsData = await getAllFields();
        setFields(fieldsData);
      } catch (err) {
        setError("Error al cargar las canchas");
        console.error(err);
      }
    };
    
    fetchFields();
  }, [token]);

  const getAllFields = async (e) => {
    try {
      const response = await fetch('http://localhost:8080/field', {
        method: 'GET',
        headers: {
          'Authorization': `Bearer ${token}`,
          'Accept': 'application/json'
        }
      });

      if (!response.ok) {
        throw new Error(`Error ${response.status}: ${response.statusText}`);
      }

      const fields = await response.json();
      console.log('Fetched fields:', fields.content);
      return fields.content;
    }
    catch (error) {
      console.error('Error fetching fields:', error);
      return [];
    }
  }
  
  const handleReserve = (fieldId) => {
    navigate(`/user/match/`); //Falta que se fije la cancha que se selecciono (esa logica va en UserMatch.jsx)
  };

  const handleViewDetails = (fieldId) => {
    navigate(`/user/fields/${fieldId}`);
  };

  return (
    <div className={styles.container}>
        <div className={styles.header}>
            <button 
                onClick={() => navigate(-1)}
                className={styles.backButton}
                >
                <FaArrowLeft />
            </button>
            <div className={styles.titleContainer}>
                <h1 className={styles.title}>Canchas Disponibles</h1>
                <p className={styles.subtitle}>Encuentra la cancha perfecta para tu partido</p>
            </div>
        </div>

      <div className={styles.searchContainer}>
        <div className={styles.searchBar}>
          <input 
            type="text" 
            placeholder="Buscar canchas..." 
            className={styles.searchInput}
          />
        </div>
        <div className={styles.filters}>
          <button className={styles.filterButton}>Todas las zonas</button>
          <button className={styles.filterButton}>Todos los tipos</button>
          <button className={styles.moreFilters}>Más Filtros</button>
        </div>
      </div>

      <div className={styles.fieldsList}>
        <h2 className={styles.sectionTitle}>Canchas abiertas</h2>
        
        <div className={styles.fieldsGrid}>
          {fields.map(field => (
            <div key={field.id} className={styles.fieldCard}>
              <div className={styles.fieldHeader}>
                <h3 className={styles.fieldName}>{field.name}</h3>
                {field.rating && (
                  <div className={styles.rating}>
                    <span className={styles.ratingValue}>{field.rating}</span>
                    <span className={styles.ratingReviews}>({field.reviews} reseñas)</span>
                  </div>
                )}
              </div>
              
              <p className={styles.fieldAddress}>{field.address}</p>
              
              <div className={styles.detailsTable}>
                <div className={styles.detailRow}>
                  <span className={styles.detailBadge}>{field.zone}</span>
                  <span className={styles.detailBadge}>{field.surface}</span>
                  {field.lighting && <span className={styles.detailBadge}>Iluminación</span>}
                </div>
                <div className={styles.priceRow}>
                  <span className={styles.price}>${field.price}/hora</span>
                </div>
              </div>
              
              <div className={styles.fieldFooter}>
                <span className={styles.matchesAvailable}>
                  {field.availableMatches} partidos disponibles
                </span>
                <div className={styles.actions}>
                  <button 
                    className={styles.detailsButton}
                    onClick={() => handleViewDetails(field.id)}
                  >
                    Ver Detalles
                  </button>
                  <button 
                    className={styles.reserveButton}
                    onClick={() => handleReserve(field.id)}
                  >
                    Reservar
                  </button>
                </div>
              </div>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
};

export default UserFields;