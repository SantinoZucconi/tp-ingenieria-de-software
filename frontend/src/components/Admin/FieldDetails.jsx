import React, { useState, useEffect } from 'react';
import { useParams } from 'react-router-dom';
import styles from '../../styles/FieldDetail.module.css';
import FieldBookings from './FieldBookings';

export const FieldDetail = () => {
  const { id } = useParams();
  const [field, setField] = useState(null);
  const [loading, setLoading] = useState(true);

useEffect(() => {
  const savedField = localStorage.getItem('selectedField');
  if (savedField) {
    setField(JSON.parse(savedField));
    setLoading(false);  
  } else {
    fetch(`/api/fields/${id}`)
      .then(res => res.json())
      .then(data => {
        setField(data);
        setLoading(false);  
      })
      .catch(() => setLoading(false)); 
  }
}, [id]);

  if (loading) return <div>Cargando...</div>;
  if (!field) return <div>Cancha no encontrada</div>;

  return (
    <div className={styles.detailContainer}>
      <div className={styles.fieldInfo}>
        <h1>{field.name}</h1>
        <p>{field.address}</p>
        
        <div className={styles.imageGallery}>
          {field.images.map((img, index) => (
            <img key={index} src={img} alt={`Cancha ${field.name}`} />
          ))}
        </div>
        
        <div className={styles.details}>
          <p>Tipo de césped: {field.grassType}</p>
          <p>Precio por hora: ${field.pricePerHour}</p>
          <p>Horario: {field.openingTime} - {field.closingTime}</p>
          <p>Iluminación: {field.hasLighting ? 'Sí' : 'No'}</p>
        </div>
      </div>
      
      <div className={styles.bookingsSection}>
        <h2>Reservas</h2>
        <FieldBookings fieldId={field.id} />
      </div>
    </div>
  );
};