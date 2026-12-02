import axios from 'axios';

const request = axios.create({
  // Keep this as '/api'. The proxy handles the rest.
  baseURL: '/api', 
  timeout: 5000,
});

// Response Interceptor. Same as before to handle the unified wrapper
request.interceptors.response.use(
  (response) => {
    const res = response.data;
    if (res.code === 200) { 
      return res.data;
    } else {
      return Promise.reject(new Error(res.message || 'Error'));
    }
  },
  (error) => {
    return Promise.reject(error);
  }
);

export default request;