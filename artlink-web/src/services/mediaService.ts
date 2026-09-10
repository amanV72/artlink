import { delay } from './api';

export const mediaService = {
  uploadPreview: async (file: File): Promise<string> => {
    await delay(200);
    return URL.createObjectURL(file);
  },
};
