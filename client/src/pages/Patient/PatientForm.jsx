import React, { useState, useEffect } from 'react';
import { createPatient, updatePatient } from '../../api/patient';
import { getDoctors } from '../../api/doctor';
import './PatientForm.css';

const PatientForm = ({ initialData, onClose, onSuccess }) => {
  const [formData, setFormData] = useState({
    name: '',
    gender: 'Male',
    birth: '',
    phoneNumber: '',
    admissionDate: '',
    doctorID: ''
  });

  const [doctorsList, setDoctorsList] = useState([]);
  const [error, setError] = useState(null);

  useEffect(() => {
    getDoctors({ page: 0, size: 100 })
      .then(res => setDoctorsList(res.content || []))
      .catch(err => console.error("Failed to load doctors", err));

    if (initialData) {
      setFormData({
        name: initialData.name,
        gender: initialData.gender,
        birth: initialData.birth || '',
        phoneNumber: initialData.phoneNumber,
        admissionDate: initialData.admissionDate || '',
        doctorID: initialData.doctorID || ''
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

    if (!formData.name.trim()) {
      setError("Patient name is required");
      return;
    }

    try {
      const payload = {
        ...formData,
        doctorID: formData.doctorID ? parseInt(formData.doctorID) : null
      };

      if (initialData) {
        await updatePatient(initialData.patientID, payload);
      } else {
        await createPatient(payload);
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
        <h3 className="modal-title">
          {initialData ? 'Edit Patient' : 'Register Patient'}
        </h3>
        
        {error && <div className="error-msg">{error}</div>}

        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label className="form-label">Name *</label>
            <input 
              name="name" 
              className="form-input" 
              value={formData.name} 
              onChange={handleChange} 
              placeholder="Full Name"
            />
          </div>

          <div className="form-row">
             <div className="form-col">
              <label className="form-label">Gender</label>
              <select 
                name="gender" 
                className="form-select" 
                value={formData.gender} 
                onChange={handleChange}
              >
                <option value="Male">Male</option>
                <option value="Female">Female</option>
                <option value="Other">Other</option>
              </select>
            </div>
            <div className="form-col">
              <label className="form-label">Phone</label>
              <input 
                name="phoneNumber" 
                className="form-input" 
                value={formData.phoneNumber} 
                onChange={handleChange}
                placeholder="Phone Number" 
              />
            </div>
          </div>

          <div className="form-group">
            <label className="form-label">Date of Birth</label>
            <input 
              type="date" 
              name="birth" 
              className="form-input" 
              value={formData.birth} 
              onChange={handleChange} 
            />
          </div>

          <div className="form-group">
            <label className="form-label">Admission Date</label>
            <input 
              type="date" 
              name="admissionDate" 
              className="form-input" 
              value={formData.admissionDate} 
              onChange={handleChange} 
            />
          </div>

          <div className="form-group">
            <label className="form-label">Assigned Doctor</label>
            <select 
              name="doctorID" 
              className="form-select" 
              value={formData.doctorID} 
              onChange={handleChange}
            >
              <option value="">-- Select Doctor --</option>
              {doctorsList.map(doc => (
                <option key={doc.doctorID} value={doc.doctorID}>
                  {doc.name} ({doc.specialization})
                </option>
              ))}
            </select>
          </div>

          <div className="modal-actions">
            <button 
              type="button" 
              className="btn-modal btn-cancel" 
              onClick={onClose}
            >
              Cancel
            </button>
            <button 
              type="submit" 
              className="btn-modal btn-submit"
            >
              {initialData ? 'Update' : 'Register'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};

export default PatientForm;