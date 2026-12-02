import React, { useEffect, useState } from 'react';
import { getDoctors, deleteDoctor } from '../../api/doctor';
import DoctorForm from './DoctorForm';
import './DoctorList.css';

const DoctorList = () => {
  const [doctors, setDoctors] = useState([]);
  const [pagination, setPagination] = useState({
    page: 0, size: 10, totalPages: 0, totalElements: 0
  });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [currentDoctor, setCurrentDoctor] = useState(null);

  const fetchData = async (pageIndex = 0) => {
    setLoading(true);
    setError(null);
    try {
      const data = await getDoctors({ page: pageIndex, size: pagination.size });
      setDoctors(data.content);
      setPagination(prev => ({
        ...prev,
        page: data.number,
        totalPages: data.totalPages,
        totalElements: data.totalElements
      }));
    } catch (err) {
      setError(err.message || 'Error fetching doctors');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { fetchData(pagination.page); }, [pagination.page]);

  const handleDelete = async (id) => {
    if (!window.confirm('Delete this doctor?')) return;
    try {
      await deleteDoctor(id);
      fetchData(pagination.page);
    } catch (err) {
      alert(err.message);
    }
  };

  const handleCreate = () => {
    setCurrentDoctor(null);
    setIsModalOpen(true);
  };

  const handleEdit = (doctor) => {
    setCurrentDoctor(doctor);
    setIsModalOpen(true);
  };

  const handleModalSuccess = () => {
    fetchData(pagination.page);
  };

  return (
    <div className="doctor-container">
      <div className="doctor-header">
        <h2 className="doctor-title">Doctor Management</h2>
        <button className="btn-create" onClick={handleCreate}>
          + Add New Doctor
        </button>
      </div>
      
      {error && (
        <div className="error-alert">
          <strong>Error:</strong> {error}
        </div>
      )}
      
      <div className="table-card">
        {loading ? (
          <div className="loading-state">
            Loading data...
          </div>
        ) : (
          <>
            <table className="doctor-table">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Name</th>
                  <th>Specialization</th>
                  <th>Dept ID</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {doctors.length > 0 ? (
                  doctors.map((doc) => (
                    <tr key={doc.doctorID}>
                      <td>{doc.doctorID}</td>
                      <td className="doctor-name">{doc.name}</td>
                      <td>{doc.specialization}</td>
                      <td>{doc.departmentID}</td>
                      <td>
                        <button 
                          className="btn-action" 
                          onClick={() => handleEdit(doc)}
                        >
                          Edit
                        </button>
                        <button 
                          className="btn-action btn-delete" 
                          onClick={() => handleDelete(doc.doctorID)}
                        >
                          Delete
                        </button>
                      </td>
                    </tr>
                  ))
                ) : (
                  <tr>
                    <td colSpan="5" className="empty-state">
                      {!error && "No doctors found."}
                    </td>
                  </tr>
                )}
              </tbody>
            </table>

            <div className="pagination">
              <button 
                className="btn-action"
                disabled={pagination.page === 0} 
                onClick={() => setPagination({...pagination, page: pagination.page - 1})}
              >
                Previous
              </button>
              
              <span className="page-info">
                Page {pagination.page + 1} of {pagination.totalPages || 1}
              </span>
              
              <button 
                className="btn-action"
                disabled={pagination.page >= pagination.totalPages - 1} 
                onClick={() => setPagination({...pagination, page: pagination.page + 1})}
              >
                Next
              </button>
            </div>
          </>
        )}
      </div>

      {isModalOpen && (
        <DoctorForm 
          initialData={currentDoctor}
          onClose={() => setIsModalOpen(false)}
          onSuccess={handleModalSuccess}
        />
      )}
    </div>
  );
};

export default DoctorList;