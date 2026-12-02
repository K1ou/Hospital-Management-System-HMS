import request from '../utils/request';


export const getAppointments = (params) => {
  return request({ 
    url: '/appointments', 
    method: 'get', 
    params 
  });
};

export const createAppointment = (data) => {
  return request({ 
    url: '/appointments', 
    method: 'post', 
    data 
  });
};

export const updateAppointment = (id, data) => {
  return request({ 
    url: `/appointments/${id}`, 
    method: 'put', 
    data 
  });
};

export const deleteAppointment = (id) => {
  return request({ 
    url: `/appointments/${id}`, 
    method: 'delete' 
  });
};