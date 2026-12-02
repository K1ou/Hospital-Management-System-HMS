import React, { useState, useEffect } from 'react';
import { createAppointment, updateAppointment } from '../../api/appointment';
import { getPatients } from '../../api/patient';
import { getDoctors } from '../../api/doctor';
import './AppointmentForm.css';

const AppointmentForm = ({ initialData, onClose, onSuccess }) => {
  const [formData, setFormData] = useState({
    patientID: '',
    doctorID: '',
    appointmentDate: '',
    bill: '',
    diagnosisID: ''
  });
  const [patients, setPatients] = useState([]);
  const [doctors, setDoctors] = useState([]);
  const [error, setError] = useState(null);

  useEffect(() => {
    Promise.all([getPatients({ size: 100 }), getDoctors({ size: 100 })])
      .then(([pData, dData]) => {
        setPatients(pData.content || []);
        setDoctors(dData.content || []);
      })
      .catch(err => console.error(err));

    if (initialData) {
      setFormData({
        patientID: initialData.patientID,
        doctorID: initialData.doctorID,
        appointmentDate: initialData.appointmentDate || '',
        bill: initialData.bill || '',
        diagnosisID: initialData.diagnosisID || ''
      });
    }
  }, [initialData]);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData(prev => ({ ...prev, [name]: value }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError(null);

    if (!formData.patientID || !formData.doctorID) {
      setError("Patient and Doctor are required");
      return;
    }

    try {
      const payload = {
        ...formData,
        patientID: Number(formData.patientID),
        doctorID: Number(formData.doctorID),
        diagnosisID: formData.diagnosisID ? Number(formData.diagnosisID) : null,
        bill: formData.bill ? Number(formData.bill) : null
      };

      if (initialData) {
        await updateAppointment(initialData.appointmentID, payload);
      } else {
        await createAppointment(payload);
      }
      onSuccess();
      onClose();
    } catch (err) {
      setError(err.message || "Operation failed");
    }
  };

  return (
    <div className="modal-overlay">
      <div className="modal-content">
        <h3 className="modal-title">{initialData ? 'Edit Appointment' : 'New Appointment'}</h3>
        {error && <div className="error-msg">{error}</div>}
        <form onSubmit={handleSubmit}>
          
          <div className="form-group">
            <label className="form-label">Patient *</label>
            <select name="patientID" className="form-select" value={formData.patientID} onChange={handleChange}>
              <option value="">-- Select Patient --</option>
              {patients.map(p => <option key={p.patientID} value={p.patientID}>{p.name}</option>)}
            </select>
          </div>

          <div className="form-group">
            <label className="form-label">Doctor *</label>
            <select name="doctorID" className="form-select" value={formData.doctorID} onChange={handleChange}>
              <option value="">-- Select Doctor --</option>
              {doctors.map(d => <option key={d.doctorID} value={d.doctorID}>{d.name} ({d.specialization})</option>)}
            </select>
          </div>

          <div className="form-group">
            <label className="form-label">Date</label>
            <input type="datetime-local" name="appointmentDate" className="form-input" value={formData.appointmentDate} onChange={handleChange} />
          </div>

          <div className="form-group">
            <label className="form-label">Bill ($)</label>
            <input type="number" name="bill" className="form-input" value={formData.bill} onChange={handleChange} placeholder="0.00" />
          </div>

          <div className="modal-actions">
            <button type="button" className="btn-modal btn-cancel" onClick={onClose}>Cancel</button>
            <button type="submit" className="btn-modal btn-submit">{initialData ? 'Update' : 'Create'}</button>
          </div>
        </form>
      </div>
    </div>
  );
};

export default AppointmentForm;