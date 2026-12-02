import React, { useEffect, useState } from 'react';
import { getPatients, deletePatient } from '../../api/patient';
import PatientForm from './PatientForm';
import './PatientList.css';

const PatientList = () => {
  const [patients, setPatients] = useState([]);
  const [pagination, setPagination] = useState({ page: 0, size: 10, totalPages: 0 });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  const [isModalOpen, setIsModalOpen] = useState(false);
  const [currentPatient, setCurrentPatient] = useState(null);

  const fetchData = async (pageIndex = 0) => {
    setLoading(true);
    setError(null);
    try {
      const data = await getPatients({ page: pageIndex, size: pagination.size });
      setPatients(data.content);
      setPagination(prev => ({
        ...prev,
        page: data.number,
        totalPages: data.totalPages
      }));
    } catch (err) {
      setError(err.message || 'Error fetching patients');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { fetchData(pagination.page); }, [pagination.page]);

  const handleDelete = async (id) => {
    if (!window.confirm('Are you sure you want to discharge/delete this patient?')) return;
    try {
      await deletePatient(id);
      fetchData(pagination.page);
    } catch (err) {
      alert(err.message);
    }
  };

  const handleCreate = () => {
    setCurrentPatient(null);
    setIsModalOpen(true);
  };

  const handleEdit = (patient) => {
    setCurrentPatient(patient);
    setIsModalOpen(true);
  };

  return (
    <div className="patient-container">
      <div className="patient-header">
        <h2 className="patient-title">Patient Management</h2>
        <button className="btn-create" onClick={handleCreate}>+ Register Patient</button>
      </div>

      {error && (
        <div className="error-alert">
          <strong>Error:</strong> {error}
        </div>
      )}

      <div className="table-card">
        {loading ? (
          <div className="loading-state">Loading data...</div>
        ) : (
          <>
            <table className="patient-table">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Name</th>
                  <th>Gender</th>
                  <th>Phone</th>
                  <th>Admission Date</th>
                  <th>Doctor ID</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {patients.length > 0 ? patients.map(p => (
                  <tr key={p.patientID}>
                    <td>{p.patientID}</td>
                    <td style={{fontWeight:'bold'}}>{p.name}</td>
                    <td>{p.gender}</td>
                    <td>{p.phoneNumber}</td>
                    <td>{p.admissionDate}</td>
                    <td>{p.doctorID || '-'}</td>
                    <td>
                      <button className="btn-action" onClick={() => handleEdit(p)}>Edit</button>
                      <button className="btn-action btn-delete" onClick={() => handleDelete(p.patientID)}>Delete</button>
                    </td>
                  </tr>
                )) : (
                  <tr>
                    <td colSpan="7" className="empty-state">
                      {!error && "No patients found."}
                    </td>
                  </tr>
                )}
              </tbody>
            </table>
            
            <div className="pagination">
              <button className="btn-action" disabled={pagination.page === 0} onClick={() => setPagination({...pagination, page: pagination.page - 1})}>Previous</button>
              <span>Page {pagination.page + 1} of {pagination.totalPages || 1}</span>
              <button className="btn-action" disabled={pagination.page >= pagination.totalPages - 1} onClick={() => setPagination({...pagination, page: pagination.page + 1})}>Next</button>
            </div>
          </>
        )}
      </div>

      {isModalOpen && (
        <PatientForm 
          initialData={currentPatient} 
          onClose={() => setIsModalOpen(false)} 
          onSuccess={() => fetchData(pagination.page)}
        />
      )}
    </div>
  );
};

export default PatientList;