import React, { useState, useEffect } from 'react';
import { createDoctor, updateDoctor } from '../../api/doctor';
import { getDepartments } from '../../api/department';
import './DoctorForm.css';

const DoctorForm = ({ initialData, onClose, onSuccess }) => {
  const [formData, setFormData] = useState({
    name: '',
    gender: 'Male',
    phoneNumber: '',
    specialization: '',
    departmentID: ''
  });

  const [departments, setDepartments] = useState([]);
  const [error, setError] = useState(null);

  useEffect(() => {
    getDepartments({ page: 0, size: 100 })
      .then((data) => {
        setDepartments(data.content || []);
      })
      .catch((err) => {
        console.error("Failed to load departments", err);
        setError("Warning: Could not load department list.");
      });

    if (initialData) {
      setFormData({
        name: initialData.name,
        gender: initialData.gender,
        phoneNumber: initialData.phoneNumber,
        specialization: initialData.specialization,
        departmentID: initialData.departmentID
      });
    }
  }, [initialData]);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData((prev) => ({ ...prev, [name]: value }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError(null);

    if (!formData.name.trim()) {
      setError("Doctor name cannot be empty");
      return;
    }
    if (!formData.departmentID) {
      setError("Please select a department");
      return;
    }

    try {
      const payload = {
        ...formData,
        departmentID: parseInt(formData.departmentID)
      };

      if (initialData) {
        await updateDoctor(initialData.doctorID, payload);
      } else {
        await createDoctor(payload);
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
          {initialData ? 'Edit Doctor' : 'Add New Doctor'}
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
              placeholder="Dr. John Doe"
            />
          </div>

          <div className="form-group">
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

          <div className="form-group">
            <label className="form-label">Phone</label>
            <input 
              name="phoneNumber" 
              className="form-input" 
              value={formData.phoneNumber} 
              onChange={handleChange} 
              placeholder="123-456-7890"
            />
          </div>

          <div className="form-group">
            <label className="form-label">Specialization</label>
            <input 
              name="specialization" 
              className="form-input" 
              value={formData.specialization} 
              onChange={handleChange} 
              placeholder="e.g. Cardiology"
            />
          </div>

          <div className="form-group">
            <label className="form-label">Department *</label>
            <select 
              name="departmentID" 
              className="form-select" 
              value={formData.departmentID} 
              onChange={handleChange}
            >
              <option value="">-- Select Department --</option>
              {departments.map((dept) => (
                <option key={dept.departmentID} value={dept.departmentID}>
                  {dept.name} {dept.location ? `(${dept.location})` : ''}
                </option>
              ))}
            </select>
            {departments.length === 0 && (
              <small className="input-hint" style={{color: 'orange'}}>
                No departments found. Please create a Department first.
              </small>
            )}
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
              {initialData ? 'Update' : 'Create'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};

export default DoctorForm;