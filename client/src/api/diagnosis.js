import request from '../utils/request';


export const getDiagnoses = (params) => {
  return request({ 
    url: '/diagnoses', 
    method: 'get', 
    params 
  });
};

export const createDiagnosis = (data) => {
  return request({ 
    url: '/diagnoses', 
    method: 'post', 
    data 
  });
};

export const updateDiagnosis = (id, data) => {
  return request({ 
    url: `/diagnoses/${id}`, 
    method: 'put', 
    data 
  });
};

export const deleteDiagnosis = (id) => {
  return request({ 
    url: `/diagnoses/${id}`, 
    method: 'delete' 
  });
};