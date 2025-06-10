import api from "./api";

export const getEntities = async (type, params) => {
  try {
    const response = await api.get(`/${type}`, {params});
    return response.data;
  } catch (error) {
    throw new Error(`Error en la petición de alumnos: ${error.response?.data?.message || error.message}`);
  }
};

export const getEntityById = async (type, id) => {
  try {
    const response = await api.get(`/${type}/${id}`);
    return response.data;
  } catch (error) {
    throw new Error(`Error en la petición de alumnos: ${error.response?.data?.message || error.message}`);
  }
};

export const saveNewEntity = async (data, entity) => {
  try {
    const response = await api.post(`/${entity}/create`, data);
    return response.data;
  } catch (error) {
    throw new Error(`Error al guardar ${entity}: ${error.response?.data?.message || error.message}`);
  }
};

export const updateEntity = async (type, id, data) => {
    try {
      const response = await api.put(`/${type}/${id}`, data);
      return response.data;
    } catch (error) {
      throw new Error(`Error al actualizar ${type}: ${error.response?.data?.message || error.message}`);
    }
};

export const partialUpdateEntity = async (type, id, data) => {
    try {
      const response = await api.patch(`/${type}/${id}`, data);
      return response.data;
    } catch (error) {
      throw new Error(`Error al actualizar ${type}: ${error.response?.data?.message || error.message}`);
    }
};

export const deleteEntity = async (type, id) => {
  try {
    const response = await api.delete(`/${type}/${id}`);
    return response.data;
  } catch (error) {
    throw new Error(`Error al eliminar ${type}: ${error.response?.data?.message || error.message}`);
  }
};