import request from '../utils/request';


export const getMedications = (params) => {
  return request({ 
    url: '/medications', 
    method: 'get', 
    params 
  });
};

export const createMedication = (data) => {
  return request({ 
    url: '/medications', 
    method: 'post', 
    data 
  });
};

export const updateMedication = (id, data) => {
  return request({ 
    url: `/medications/${id}`, 
    method: 'put', 
    data 
  });
};

export const deleteMedication = (id) => {
  return request({ 
    url: `/medications/${id}`, 
    method: 'delete' 
  });
};