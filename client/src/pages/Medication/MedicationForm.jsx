import React, { useState, useEffect } from 'react';
import { createMedication, updateMedication } from '../../api/medication';
import './MedicationForm.css';

const MedicationForm = ({ initialData, onClose, onSuccess }) => {
  const [formData, setFormData] = useState({ name: '', expirationDate: '', vendor: '', price: '' });
  const [error, setError] = useState(null);

  useEffect(() => {
    if (initialData) {
      setFormData({
        name: initialData.name,
        expirationDate: initialData.expirationDate || '',
        vendor: initialData.vendor || '',
        price: initialData.price || ''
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
    if (!formData.name) { setError("Medication name is required"); return; }
    try {
      const payload = { ...formData, price: formData.price ? Number(formData.price) : null };
      if (initialData) await updateMedication(initialData.medicationID, payload);
      else await createMedication(payload);
      onSuccess(); onClose();
    } catch (err) { setError(err.message || "Operation failed"); }
  };

  return (
    <div className="modal-overlay">
      <div className="modal-content">
        <h3 className="modal-title">{initialData ? 'Edit Medication' : 'Add Medication'}</h3>
        {error && <div className="error-msg">{error}</div>}
        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label className="form-label">Name *</label>
            <input name="name" className="form-input" value={formData.name} onChange={handleChange} />
          </div>
          <div className="form-group">
            <label className="form-label">Expiration Date</label>
            <input type="date" name="expirationDate" className="form-input" value={formData.expirationDate} onChange={handleChange} />
          </div>
          <div className="form-group">
            <label className="form-label">Vendor</label>
            <input name="vendor" className="form-input" value={formData.vendor} onChange={handleChange} />
          </div>
          <div className="form-group">
            <label className="form-label">Price</label>
            <input type="number" name="price" className="form-input" value={formData.price} onChange={handleChange} placeholder="0.00" />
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
export default MedicationForm;