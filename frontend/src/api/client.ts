import axios from 'axios';
import { message } from 'antd';

const client = axios.create({
  baseURL: '/api',
  timeout: 15000,
  headers: {
    'Content-Type': 'application/json',
  },
});

client.interceptors.response.use(
  (response) => response,
  (error) => {
    const msg =
      error.response?.data?.message || error.message || '요청 중 오류가 발생했습니다.';
    message.error(msg);
    return Promise.reject(error);
  }
);

export default client;
