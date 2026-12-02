import React, { useEffect, useState } from 'react';
import { getDiagnoses, deleteDiagnosis } from '../../api/diagnosis';
import DiagnosisForm from './DiagnosisForm';
import './DiagnosisList.css';

const DiagnosisList = () => {
  const [data, setData] = useState([]);
  const [pagination, setPagination] = useState({ page: 0, size: 10, totalPages: 0 });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [currentItem, setCurrentItem] = useState(null);

  const fetchData = async (pageIndex = 0) => {
    setLoading(true);
    setError(null);
    try {
      const res = await getDiagnoses({ page: pageIndex, size: pagination.size });
      setData(res.content);
      setPagination(prev => ({ ...prev, page: res.number, totalPages: res.totalPages }));
    } catch (err) { setError(err.message || 'Error fetching diagnoses'); } finally { setLoading(false); }
  };

  useEffect(() => { fetchData(pagination.page); }, [pagination.page]);

  const handleDelete = async (id) => {
    if (!window.confirm('Delete this diagnosis?')) return;
    try { await deleteDiagnosis(id); fetchData(pagination.page); } catch (err) { alert(err.message); }
  };

  return (
    <div className="diagnosis-container">
      <div className="diagnosis-header">
        <h2 className="diagnosis-title">Diagnosis Management</h2>
        <button className="btn-create" onClick={() => { setCurrentItem(null); setIsModalOpen(true); }}>+ Add Diagnosis</button>
      </div>
      {error && <div className="error-alert"><strong>Error:</strong> {error}</div>}
      <div className="table-card">
        {loading ? <div className="loading-state">Loading...</div> : (
          <>
            <table className="diagnosis-table">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Diagnosis</th>
                  <th>Medication</th>
                  <th>Qty</th>
                  <th>Prescription</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {data.length > 0 ? data.map(item => (
                  <tr key={item.diagnosisID}>
                    <td>{item.diagnosisID}</td>
                    <td>{item.diagnosisText}</td>
                    <td>{item.medication}</td>
                    <td>{item.quantity}</td>
                    <td>{item.prescription}</td>
                    <td>
                      <button className="btn-action" onClick={() => { setCurrentItem(item); setIsModalOpen(true); }}>Edit</button>
                      <button className="btn-action btn-delete" onClick={() => handleDelete(item.diagnosisID)}>Delete</button>
                    </td>
                  </tr>
                )) : <tr><td colSpan="6" className="empty-state">{!error && 'No diagnoses found.'}</td></tr>}
              </tbody>
            </table>
            <div className="pagination">
              <button className="btn-action" disabled={pagination.page === 0} onClick={() => setPagination({...pagination, page: pagination.page - 1})}>Previous</button>
              <span className="page-info">Page {pagination.page + 1} of {pagination.totalPages || 1}</span>
              <button className="btn-action" disabled={pagination.page >= pagination.totalPages - 1} onClick={() => setPagination({...pagination, page: pagination.page + 1})}>Next</button>
            </div>
          </>
        )}
      </div>
      {isModalOpen && <DiagnosisForm initialData={currentItem} onClose={() => setIsModalOpen(false)} onSuccess={() => fetchData(pagination.page)} />}
    </div>
  );
};
export default DiagnosisList;