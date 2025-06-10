import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import styles from '../../styles/FieldCard.module.css';
import {FieldForm} from '../Admin/FieldForm';       
import FieldBookings from './FieldBookings'; 

export function FieldCard({ field, onUpdate, onDelete }) {
  const [currentImageIndex, setCurrentImageIndex] = useState(0);
  const [showDeleteConfirm, setShowDeleteConfirm] = useState(false);
  const [showBookings, setShowBookings] = useState(false);
  const [showEditForm, setShowEditForm] = useState(false);
  const navigate = useNavigate();

  const nextImage = (e) => {
    e.stopPropagation();
    setCurrentImageIndex((prev) => 
      prev === field.images.length - 1 ? 0 : prev + 1
    );
  };

  const prevImage = (e) => {
    e.stopPropagation();
    setCurrentImageIndex((prev) => 
      prev === 0 ? field.images.length - 1 : prev - 1
    );
  };

  const handleDelete = () => {
    onDelete(field.id);
    setShowDeleteConfirm(false);
  };

  const handleViewBookings = (e) => {
    e.stopPropagation();
    setShowBookings(true);
  };

  return (
    <div className={styles.cardContainer}>
      <div 
        className={styles.card}
        style={{ 
          backgroundImage: `url(${field.images[currentImageIndex]})`,
          backgroundSize: 'cover',
          backgroundPosition: 'center'
        }}
        onClick={() => {
  localStorage.setItem('selectedField', JSON.stringify(field));
  navigate(`/fields/${field.id}`);
}}

      >
        <div className={styles.overlay}></div>

        {field.images.length > 1 && (
          <div className={styles.imageNav}>
            <button className={styles.navButton} onClick={prevImage}>
              &lt;
            </button>
            <button className={styles.navButton} onClick={nextImage}>
              &gt;
            </button>
          </div>
        )}

        <div className={styles.content}>
          <div className={styles.header}>
            <h3 className={styles.fieldName}>{field.name}</h3>
            <span className={styles.price}>${field.price}/hora</span>
          </div>

          <div className={styles.details}>
            <p className={styles.address}>{field.address}</p>
            <span className={styles.zone}>{field.zone}</span>
            
            <ul className={styles.features}>
              {field.features.map((feature, index) => (
                <li key={index} className={styles.featureItem}>
                  {feature}
                </li>
              ))}
            </ul>
          </div>

          <div className={styles.actions}>
            <button 
              className={`${styles.actionButton} ${styles.bookingsButton}`}
              onClick={handleViewBookings}
            >
              <i className="fas fa-calendar-alt"></i> Reservas
            </button>
            
            <button 
              className={`${styles.actionButton} ${styles.editButton}`}
              onClick={(e) => {
                e.stopPropagation();
                setShowEditForm(true);
              }}
            >
              <i className="fas fa-edit"></i> Editar
            </button>
            
            <button 
              className={`${styles.actionButton} ${styles.deleteButton}`}
              onClick={(e) => {
                e.stopPropagation();
                setShowDeleteConfirm(true);
              }}
            >
              <i className="fas fa-trash-alt"></i> Eliminar
            </button>
          </div>
        </div>
      </div>

      {showEditForm && (
        <FieldForm
          initialData={field}
          onSubmit={(updatedField) => {
            onUpdate(updatedField);
            setShowEditForm(false);
          }}
          onClose={() => setShowEditForm(false)}
        />
      )}

      {showDeleteConfirm && (
        <div className={styles.modalBackdrop}>
          <div className={styles.confirmationModal}>
            <h3>Confirmar Eliminación</h3>
            <p>¿Estás seguro de eliminar la cancha "{field.name}"?</p>
            <div className={styles.modalActions}>
              <button 
                className={styles.cancelButton}
                onClick={() => setShowDeleteConfirm(false)}
              >
                Cancelar
              </button>
              <button 
                className={styles.confirmButton}
                onClick={handleDelete}
              >
                Eliminar
              </button>
            </div>
          </div>
        </div>
      )}

      {showBookings && (
        <FieldBookings
          fieldId={field.id}
          fieldName={field.name}
          onClose={() => setShowBookings(false)}
        />
      )}
    </div>
  );
}
