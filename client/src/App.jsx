import React from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';

import MainLayout from './components/MainLayout';
import Login from './pages/Login/Login';
import Dashboard from './pages/Dashboard';
import DoctorList from './pages/Doctor/DoctorList';
import PatientList from './pages/Patient/PatientList';
import DepartmentList from './pages/Department/DepartmentList';
import AppointmentList from './pages/Appointment/AppointmentList';
import DiagnosisList from './pages/Diagnosis/DiagnosisList';
import MedicationList from './pages/Medication/MedicationList';

const ProtectedRoute = ({ children }) => {
  const user = localStorage.getItem('currentUser');
  if (!user) {
    return <Navigate to="/login" replace />;
  }
  return children;
};

function App() {
  return (
    <Router>
      <Routes>
        <Route path="/login" element={<Login />} />

        <Route path="/" element={
          <ProtectedRoute>
            <MainLayout />
          </ProtectedRoute>
        }>

          <Route index element={<Dashboard />} />
          <Route path="patients" element={<PatientList />} />
          <Route path="doctors" element={<DoctorList />} />
          <Route path="departments" element={<DepartmentList />} />
          <Route path="appointments" element={<AppointmentList />} />
          <Route path="diagnoses" element={<DiagnosisList />} />
          <Route path="medications" element={<MedicationList />} />

        </Route>

        <Route path="*" element={<Navigate to="/login" replace />} />
          
      </Routes>
    </Router>
  );
}

export default App;