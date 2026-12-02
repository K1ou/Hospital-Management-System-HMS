import React from 'react';
import { Outlet, Link, useLocation, useNavigate } from 'react-router-dom';
import './MainLayout.css';

const MainLayout = () => {
  const location = useLocation();
  const navigate = useNavigate();

  const isActive = (path, exact = false) => {
    if (exact) {
      return location.pathname === path;
    }
    return location.pathname.startsWith(path);
  };

  const handleLogout = () => {
    localStorage.removeItem('currentUser');
    navigate('/login');
  };

  return (
    <div className="layout-container">
      <aside className="layout-sidebar">
        <div className="sidebar-header">
          <h2>Hospital Management System</h2>
        </div>
        
        <nav className="sidebar-nav">
          <Link 
            to="/" 
            className={`nav-link ${isActive('/', true) ? 'active' : ''}`}
          >
            Dashboard
          </Link>
          
          <Link 
            to="/patients" 
            className={`nav-link ${isActive('/patients') ? 'active' : ''}`}
          >
            Patients
          </Link>
          
          <Link 
            to="/doctors" 
            className={`nav-link ${isActive('/doctors') ? 'active' : ''}`}
          >
            Doctors
          </Link>
          
          <Link 
            to="/departments" 
            className={`nav-link ${isActive('/departments') ? 'active' : ''}`}
          >
            Departments
          </Link>
          
          <Link 
            to="/appointments" 
            className={`nav-link ${isActive('/appointments') ? 'active' : ''}`}
          >
            Appointments
          </Link>

          <Link 
            to="/diagnoses" 
            className={`nav-link ${isActive('/diagnoses') ? 'active' : ''}`}
          >
            Diagnoses
          </Link>

          <Link 
            to="/medications" 
            className={`nav-link ${isActive('/medications') ? 'active' : ''}`}
          >
            Medications
          </Link>

        </nav>

        <div style={{ marginTop: 'auto', borderTop: '1px solid #34495e' }}>
            <button 
              onClick={handleLogout} 
              className="nav-link" 
              style={{ width: '100%', textAlign: 'left', background: 'none', border: 'none', cursor: 'pointer', color: 'red' }}
            >
              Logout
            </button>
         </div>

      </aside>

      <main className="layout-content">
        <Outlet />
      </main>
    </div>
  );
};

export default MainLayout;