import client from './client';
import type { Brand, Channel, User } from '../types';

export const fetchBrands = async (): Promise<Brand[]> => {
  const { data } = await client.get<Brand[]>('/brands');
  return data;
};

export const fetchChannels = async (): Promise<Channel[]> => {
  const { data } = await client.get<Channel[]>('/channels');
  return data;
};

export const fetchUsers = async (): Promise<User[]> => {
  const { data } = await client.get<User[]>('/users');
  return data;
};
