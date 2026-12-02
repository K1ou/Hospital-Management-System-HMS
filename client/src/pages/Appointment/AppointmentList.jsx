import React, { useEffect, useState } from 'react';
import { getAppointments, deleteAppointment } from '../../api/appointment';
import AppointmentForm from './AppointmentForm';
import './AppointmentList.css';

const AppointmentList = () => {
  const [data, setData] = useState([]);
  const [pagination, setPagination] = useState({ page: 0, size: 10, totalPages: 0 });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [currentitem, setCurrentItem] = useState(null);

  const fetchData = async (pageIndex = 0) => {
    setLoading(true);
    setError(null);
    try {
      const res = await getAppointments({ page: pageIndex, size: pagination.size });
      setData(res.content);
      setPagination(prev => ({ ...prev, page: res.number, totalPages: res.totalPages }));
    } catch (err) {
      setError(err.message || 'Error fetching appointments');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { fetchData(pagination.page); }, [pagination.page]);

  const handleDelete = async (id) => {
    if (!window.confirm('Delete this appointment?')) return;
    try {
      await deleteAppointment(id);
      fetchData(pagination.page);
    } catch (err) {
      alert(err.message);
    }
  };

  return (
    <div className="appointment-container">
      <div className="appointment-header">
        <h2 className="appointment-title">Appointment Management</h2>
        <button className="btn-create" onClick={() => { setCurrentItem(null); setIsModalOpen(true); }}>+ New Appointment</button>
      </div>

      {error && <div className="error-alert"><strong>Error:</strong> {error}</div>}

      <div className="table-card">
        {loading ? <div className="loading-state">Loading...</div> : (
          <>
            <table className="appointment-table">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Patient ID</th>
                  <th>Doctor ID</th>
                  <th>Date</th>
                  <th>Bill</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {data.length > 0 ? data.map(item => (
                  <tr key={item.appointmentID}>
                    <td>{item.appointmentID}</td>
                    <td>{item.patientID}</td>
                    <td>{item.doctorID}</td>
                    <td>{item.appointmentDate ? new Date(item.appointmentDate).toLocaleString() : '-'}</td>
                    <td>{item.bill ? `$${item.bill}` : '-'}</td>
                    <td>
                      <button className="btn-action" onClick={() => { setCurrentItem(item); setIsModalOpen(true); }}>Edit</button>
                      <button className="btn-action btn-delete" onClick={() => handleDelete(item.appointmentID)}>Delete</button>
                    </td>
                  </tr>
                )) : <tr><td colSpan="6" className="empty-state">{!error && 'No appointments found.'}</td></tr>}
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
      {isModalOpen && <AppointmentForm initialData={currentitem} onClose={() => setIsModalOpen(false)} onSuccess={() => fetchData(pagination.page)} />}
    </div>
  );
};
export default AppointmentList;