import request from '../utils/request';

export const getDepartments = (params) => {
  return request({
    url: '/departments',
    method: 'get',
    params,
  });
};

export const getDepartmentById = (id) => {
  return request({
    url: `/departments/${id}`,
    method: 'get',
  });
};

export const createDepartment = (data) => {
  return request({
    url: '/departments',
    method: 'post',
    data,
  });
};

export const updateDepartment = (id, data) => {
  return request({
    url: `/departments/${id}`,
    method: 'put',
    data,
  });
};

export const deleteDepartment = (id) => {
  return request({
    url: `/departments/${id}`,
    method: 'delete',
  });
};