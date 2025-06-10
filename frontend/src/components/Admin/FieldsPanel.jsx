import React, { useState } from 'react';
import { useNavigate } from "react-router-dom";
import {FieldCard }from '../Admin/FieldCard';
import {FieldForm} from '../Admin/FieldForm';
import styles from '../../styles/FieldsPanel.module.css';

export function FieldsPanel() {
  const [showNewFieldForm, setShowNewField] = useState(false);
  const navigate = useNavigate();
  
  // Datos iniciales con imágenes de ejemplo
const initialFields = [
  {
    id: 1,
    name: "Cancha Los Pinos",
    address: "Av. Los Pinos 123",
    zone: "Zona Norte",
    grassType: "Césped Sintético",
    features: ["Iluminación"],
    price: 2500,
    openingTime: "08:00",
    closingTime: "22:00",
    images: [
      "https://images.unsplash.com/photo-1574629810360-7efbbe195018?ixlib=rb-1.2.1&auto=format&fit=crop&w=800&q=80",
      "https://images.unsplash.com/photo-1543357486-c2505d5d16af?ixlib=rb-1.2.1&auto=format&fit=crop&w=800&q=80"
    ]
  },
  {
    id: 2,
    name: "Complejo Deportivo Norte",
    address: "Calle Norte 456",
    zone: "Zona Norte",
    grassType: "Césped Natural",
    features: ["Iluminación", "Techada"],
    price: 3000,
    openingTime: "09:00",
    closingTime: "21:00",
    images: [
      "https://images.unsplash.com/photo-1489944440615-453fc2b6a9a9?ixlib=rb-1.2.1&auto=format&fit=crop&w=800&q=80"
    ]
  },
  {
    id: 3,
    name: "Fútbol Five Sur",
    address: "Av. Sur 789",
    zone: "Zona Sur",
    grassType: "Césped Artificial",
    features: [],
    price: 2200,
    openingTime: "07:00",
    closingTime: "23:00",
    images: []
  }
];

  const [fields, setFields] = useState(initialFields);

  const handleUpdateField = (updatedField) => {
    setFields(prevFields =>
      prevFields.map(field =>
        field.id === updatedField.id ? { ...field, ...updatedField } : field
      )
    );
  };

  const handleDeleteField = (fieldId) => {
    setFields(prevFields => prevFields.filter(field => field.id !== fieldId));
  };

  const handleAddField = (newField) => {
    navigate("/admin/fieldform");
  };

  return (
    <div className={styles.panelContainer}>
      <div className={styles.panelHeader}>
        <h2>Gestión de Canchas</h2>
        <div className={styles.actions}>
          <button
            className={styles.addButton}
            onClick={handleAddField}
          >
            + Añadir Cancha
          </button>
        </div>
      </div>

      {fields.length === 0 ? (
        <div className={styles.emptyState}>
          <p>No hay canchas registradas.</p>
          <button
            className={styles.restoreButton}
            onClick={() => setFields(initialFields)}
          >
            Restaurar Canchas de Ejemplo
          </button>
        </div>
      ) : (
        <div className={styles.fieldsGrid}>
          {fields.map(field => (
            <FieldCard 
              key={field.id}
              field={field}
              onUpdate={handleUpdateField}
              onDelete={handleDeleteField}
            />
          ))}
        </div>
      )}

      {showNewFieldForm && (
        <FieldForm
          initialData={{
            name: '',
            address: '',
            zone: '',
            features: [],
            price: '',
            images: []
          }}
          onClose={() => setShowNewField(false)}
          onSubmit={(newField) => {
            handleAddField(newField);
             navigate("/admin/fieldform");
          }}
        />
      )}
    </div>
  );
}