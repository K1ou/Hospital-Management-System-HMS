import React, { useEffect, useState } from 'react';
import { getDepartments, deleteDepartment } from '../../api/department';
import DepartmentForm from './DepartmentForm';
import './DepartmentList.css';

const DepartmentList = () => {
  const [departments, setDepartments] = useState([]);
  const [pagination, setPagination] = useState({ page: 0, size: 10, totalPages: 0 });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  const [isModalOpen, setIsModalOpen] = useState(false);
  const [currentDept, setCurrentDept] = useState(null);

  const fetchData = async (pageIndex = 0) => {
    setLoading(true);
    setError(null);
    try {
      const data = await getDepartments({ page: pageIndex, size: pagination.size });
      setDepartments(data.content);
      setPagination(prev => ({
        ...prev,
        page: data.number,
        totalPages: data.totalPages
      }));
    } catch (err) {
      setError(err.message || 'Error fetching departments');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { fetchData(pagination.page); }, [pagination.page]);

  const handleDelete = async (id) => {
    if (!window.confirm('Delete this department?')) return;
    try {
      await deleteDepartment(id);
      fetchData(pagination.page);
    } catch (err) {
      alert(err.message);
    }
  };

  const handleCreate = () => {
    setCurrentDept(null);
    setIsModalOpen(true);
  };

  const handleEdit = (dept) => {
    setCurrentDept(dept);
    setIsModalOpen(true);
  };

  return (
    <div className="department-container">
      <div className="dept-header">
        <h2 className="dept-title">Department Management</h2>
        <button className="btn-create" onClick={handleCreate}>+ Add Department</button>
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
            <table className="dept-table">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Name</th>
                  <th>Location</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {departments.length > 0 ? departments.map(dept => (
                  <tr key={dept.departmentID}>
                    <td>{dept.departmentID}</td>
                    <td style={{fontWeight: 'bold'}}>{dept.name}</td>
                    <td>{dept.location || '-'}</td>
                    <td>
                      <button className="btn-action" onClick={() => handleEdit(dept)}>Edit</button>
                      <button className="btn-action btn-delete" onClick={() => handleDelete(dept.departmentID)}>Delete</button>
                    </td>
                  </tr>
                )) : (
                  <tr>
                    <td colSpan="4" className="empty-state">
                      {!error && "No departments found."}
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
        <DepartmentForm 
          initialData={currentDept} 
          onClose={() => setIsModalOpen(false)} 
          onSuccess={() => fetchData(pagination.page)}
        />
      )}
    </div>
  );
};

export default DepartmentList;