import React, { useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import styles from '../../styles/FieldBookings.module.css';

export default function FieldBookings() {
  const { fieldId } = useParams();
  const [bookings, setBookings] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    // Aquí iría tu llamada API para obtener las reservas
    const fetchBookings = async () => {
      try {
        // Ejemplo con fetch:
        const response = await fetch(`/api/bookings?fieldId=${fieldId}`);
        const data = await response.json();
        setBookings(data);
      } catch (error) {
        console.error('Error fetching bookings:', error);
      } finally {
        setLoading(false);
      }
    };

    fetchBookings();
  }, [fieldId]);

  if (loading) return <div>Cargando reservas...</div>;

  return (
    <div className={styles.container}>
      <h2>Reservas para la Cancha {fieldId}</h2>
      
      {bookings.length === 0 ? (
        <p>No hay reservas para esta cancha</p>
      ) : (
        <ul className={styles.bookingList}>
          {bookings.map(booking => (
            <li key={booking.id} className={styles.bookingItem}>
              <div>
                <strong>Usuario:</strong> {booking.userName}
              </div>
              <div>
                <strong>Fecha:</strong> {new Date(booking.date).toLocaleDateString()}
              </div>
              <div>
                <strong>Horario:</strong> {booking.startTime} - {booking.endTime}
              </div>
            </li>
          ))}
        </ul>
      )}
    </div>
  );
}