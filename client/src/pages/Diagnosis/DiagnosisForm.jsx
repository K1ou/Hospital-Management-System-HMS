import React, { useState, useEffect } from 'react';
import { createDiagnosis, updateDiagnosis } from '../../api/diagnosis';
import './DiagnosisForm.css';

const DiagnosisForm = ({ initialData, onClose, onSuccess }) => {
  const [formData, setFormData] = useState({ diagnosisText: '', medication: '', quantity: '', prescription: '' });
  const [error, setError] = useState(null);

  useEffect(() => {
    if (initialData) {
      setFormData({
        diagnosisText: initialData.diagnosisText || '',
        medication: initialData.medication || '',
        quantity: initialData.quantity || '',
        prescription: initialData.prescription || ''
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
    if (!formData.diagnosisText && !formData.medication) {
      setError("Diagnosis Text or Medication is required");
      return;
    }
    try {
      const payload = { ...formData, quantity: formData.quantity ? Number(formData.quantity) : null };
      if (initialData) await updateDiagnosis(initialData.diagnosisID, payload);
      else await createDiagnosis(payload);
      onSuccess(); onClose();
    } catch (err) { setError(err.message || "Operation failed"); }
  };

  return (
    <div className="modal-overlay">
      <div className="modal-content">
        <h3 className="modal-title">{initialData ? 'Edit Diagnosis' : 'Add Diagnosis'}</h3>
        {error && <div className="error-msg">{error}</div>}
        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label className="form-label">Diagnosis Text</label>
            <input name="diagnosisText" className="form-input" value={formData.diagnosisText} onChange={handleChange} placeholder="e.g. Mild Pneumonia" />
          </div>
          <div className="form-group">
            <label className="form-label">Medication</label>
            <input name="medication" className="form-input" value={formData.medication} onChange={handleChange} placeholder="e.g. Amoxicillin" />
          </div>
          <div className="form-group">
            <label className="form-label">Quantity</label>
            <input type="number" name="quantity" className="form-input" value={formData.quantity} onChange={handleChange} />
          </div>
          <div className="form-group">
            <label className="form-label">Prescription / Notes</label>
            <textarea name="prescription" className="form-input" rows="3" value={formData.prescription} onChange={handleChange} />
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
export default DiagnosisForm;