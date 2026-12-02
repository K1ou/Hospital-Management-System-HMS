import React, { useState, useEffect } from 'react';
import { createDepartment, updateDepartment } from '../../api/department';
import './DepartmentForm.css';

const DepartmentForm = ({ initialData, onClose, onSuccess }) => {
  const [formData, setFormData] = useState({
    name: '',
    location: ''
  });
  const [error, setError] = useState(null);

  useEffect(() => {
    if (initialData) {
      setFormData({
        name: initialData.name,
        location: initialData.location || ''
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
      setError("Department name is required");
      return;
    }

    try {
      if (initialData) {
        await updateDepartment(initialData.departmentID, formData);
      } else {
        await createDepartment(formData);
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
          {initialData ? 'Edit Department' : 'Add Department'}
        </h3>
        
        {error && <div className="error-msg">{error}</div>}

        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label className="form-label">Department Name *</label>
            <input 
              name="name" 
              className="form-input"
              value={formData.name} 
              onChange={handleChange} 
              placeholder="e.g. Cardiology"
            />
          </div>

          <div className="form-group">
            <label className="form-label">Location</label>
            <input 
              name="location" 
              className="form-input"
              value={formData.location} 
              onChange={handleChange} 
              placeholder="e.g. Building A, Floor 2"
            />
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

export default DepartmentForm;