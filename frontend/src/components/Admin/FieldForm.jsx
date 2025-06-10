import React, { useState, useEffect } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import styles from '../../styles/FieldForm.module.css';

const GrassType = Object.freeze({
  SYNTHETIC: 'Césped Sintético',
  NATURAL: 'Césped Natural',
  HYBRID: 'Híbrido',
  ARTIFICIAL: 'Artificial'
});

export const FieldForm = ({
  onSubmit = (data) => console.log('onSubmit no definido, datos:', data),
  initialData = null,
  isEditing = false
}) => {
  const navigate = useNavigate();
  const { id } = useParams();
  const [currentStep, setCurrentStep] = useState(1);
  const [formData, setFormData] = useState({
    fieldName: '',
    fieldAddress: '',
    zone: '',
    grassType: GrassType.SYNTHETIC,
    hasLighting: false,
    openingTime: '08:00',
    closingTime: '22:00',
    pricePerHour: 0,
    images: []
  });

  useEffect(() => {
    if (initialData) {
      setFormData({
        fieldName: initialData.name || '',
        fieldAddress: initialData.address || '',
        zone: initialData.zone || '',
        grassType: initialData.grassType || GrassType.SYNTHETIC,
        hasLighting: initialData.features?.includes('Iluminación') || initialData.hasLighting || false,
        openingTime: initialData.openingTime || '08:00',
        closingTime: initialData.closingTime || '22:00',
        pricePerHour: initialData.price || 0,
        images: initialData.images || []
      });
    }
  }, [initialData]);

  const handleInputChange = (e) => {
    const { name, value, type, checked } = e.target;
    setFormData(prev => ({
      ...prev,
      [name]: type === 'checkbox' ? checked :
        type === 'number' ? Number(value) :
          value
    }));
  };

  const handleGrassTypeChange = (e) => {
    setFormData(prev => ({
      ...prev,
      grassType: e.target.value
    }));
  };

  const handleAddImage = () => {
    const url = prompt("Ingrese la URL de la imagen:");
    if (url && !formData.images.includes(url)) {
      setFormData(prev => ({
        ...prev,
        images: [...prev.images, url]
      }));
    }
  };

  const handleRemoveImage = (url) => {
    setFormData(prev => ({
      ...prev,
      images: prev.images.filter(i => i !== url)
    }));
  };

  const handleNext = (e) => {
    e.preventDefault();
    if (currentStep < 4) setCurrentStep(currentStep + 1);
  };

  const handlePrevious = () => {
    if (currentStep > 1) setCurrentStep(currentStep - 1);
  };

  const handleSubmit = (e) => {
    e.preventDefault();
    const fieldData = {
      ...formData,
      id: isEditing ? id : Date.now()
    };
    onSubmit(fieldData);
    navigate("/admin/panel");
  };

  return (
    <div className={styles.pageContainer}>
      <div className={styles.formContainer}>
        <div className={styles.stepHeader}>
          {[1, 2, 3, 4].map(step => (
            <div
              key={step}
              className={`${styles.step} ${currentStep >= step ? styles.active : ''}`}
            >
              {step}
            </div>
          ))}
        </div>

        <h2 className={styles.formMainTitle}>
          {isEditing ? 'Editar Cancha' : 'Crear Cancha'}
        </h2>
        <p className={styles.formSubtitle}>
          {isEditing ? 'Modificá los datos de la cancha' : 'Organizá una nueva cancha de fútbol 5'}
        </p>

        <form onSubmit={currentStep === 4 ? handleSubmit : handleNext}>
          {currentStep === 1 && (
            <>
              <div className={styles.inputGroup}>
                <label htmlFor="fieldName">Nombre de la cancha*</label>
                <input
                  type="text"
                  id="fieldName"
                  name="fieldName"
                  value={formData.fieldName}
                  onChange={handleInputChange}
                  placeholder="Ej: Cancha Central"
                  className={styles.inputField}
                  required
                />
              </div>

              <div className={styles.inputGroup}>
                <label htmlFor="fieldAddress">Dirección*</label>
                <input
                  type="text"
                  id="fieldAddress"
                  name="fieldAddress"
                  value={formData.fieldAddress}
                  onChange={handleInputChange}
                  placeholder="Ej: Av. Siempreviva 123"
                  className={styles.inputField}
                  required
                />
              </div>

              <div className={styles.inputGroup}>
                <label htmlFor="zone">Zona</label>
                <input
                  type="text"
                  id="zone"
                  name="zone"
                  value={formData.zone}
                  onChange={handleInputChange}
                  placeholder="Ej: Zona Norte"
                  className={styles.inputField}
                />
              </div>
            </>
          )}

          {currentStep === 2 && (
            <>
              <div className={styles.inputGroup}>
                <label htmlFor="grassType">Tipo de césped*</label>
                <select
                  id="grassType"
                  name="grassType"
                  value={formData.grassType}
                  onChange={handleGrassTypeChange}
                  className={styles.inputField}
                  required
                >
                  {Object.values(GrassType).map(label => (
                    <option key={label} value={label}>{label}</option>
                  ))}
                </select>
              </div>

              <div className={styles.inputGroupCheckbox}>
                <label>
                  <input
                    type="checkbox"
                    name="hasLighting"
                    checked={formData.hasLighting}
                    onChange={handleInputChange}
                  />
                  Tiene iluminación
                </label>
              </div>
            </>
          )}

          {currentStep === 3 && (
            <>
              <div className={styles.inputGroup}>
                <label htmlFor="openingTime">Hora de apertura*</label>
                <input
                  type="time"
                  id="openingTime"
                  name="openingTime"
                  value={formData.openingTime}
                  onChange={handleInputChange}
                  className={styles.inputField}
                  required
                />
              </div>

              <div className={styles.inputGroup}>
                <label htmlFor="closingTime">Hora de cierre*</label>
                <input
                  type="time"
                  id="closingTime"
                  name="closingTime"
                  value={formData.closingTime}
                  onChange={handleInputChange}
                  className={styles.inputField}
                  required
                />
              </div>

              <div className={styles.inputGroup}>
                <label htmlFor="pricePerHour">Precio por hora (ARS)*</label>
                <input
                  type="number"
                  id="pricePerHour"
                  name="pricePerHour"
                  value={formData.pricePerHour}
                  onChange={handleInputChange}
                  placeholder="Ej: 2500"
                  className={styles.inputField}
                  min={0}
                  required
                />
              </div>
            </>
          )}

          {currentStep === 4 && (
            <>
              <div className={styles.inputGroup}>
                <label>Imágenes (URLs)</label>
                <ul className={styles.imageList}>
                  {formData.images.map(url => (
                    <li key={url} className={styles.imageItem}>
                      <img src={url} alt="Imagen cancha" className={styles.imageThumb} />
                      <button type="button" onClick={() => handleRemoveImage(url)} className={styles.removeButton}>Eliminar</button>
                    </li>
                  ))}
                </ul>
                <button type="button" onClick={handleAddImage} className={styles.addButton}>
                  Agregar imagen
                </button>
              </div>

              <div className={styles.buttonGroup}>
                <button type="button" onClick={handlePrevious} className={styles.btnSecondary}>Volver</button>
                <button type="submit" className={styles.btnPrimary}>Guardar cancha</button>
              </div>
            </>
          )}

          {currentStep < 4 && (
            <div className={styles.buttonGroup}>
              {currentStep > 1 && <button type="button" onClick={handlePrevious} className={styles.btnSecondary}>Volver</button>}
              <button type="submit" className={styles.btnPrimary}>Siguiente</button>
            </div>
          )}
        </form>
      </div>
    </div>
  );
};
