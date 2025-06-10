import React, {
    createContext,
    useContext,
    useEffect,
    useLayoutEffect,
    useState,
  } from 'react';
  import api from '../../api/api';
  
  const AuthContext = createContext(undefined);
  
  export const useAuth = () => {
    const authContext = useContext(AuthContext);
    if (!authContext) {
      throw new Error('useAuth must be used within an AuthProvider');
    }
    return authContext;
  };
  
  const AuthProvider = ({ children }) => {
    const [token, setToken] = useState(() => localStorage.getItem('token'));

    useEffect(() => {
      if (token) {
        localStorage.setItem('token', token);
      } else {
        localStorage.removeItem('token');
      }
    }, [token]);
  
    useLayoutEffect(() => {
      const authInterceptor = api.interceptors.request.use((config) => {
        if (token && !config._retry) {
          config.headers.authorization = token;
        }
        return config;
      });
  
      return () => {
        api.interceptors.request.eject(authInterceptor);
      };
    }, [token]);
  
    useLayoutEffect(() => {
      const refreshInterceptor = api.interceptors.response.use(
        (response) => response,
        async (error) => {
          const originalRequest = error.config;
          if (
            error.response?.status === 401 &&
            error.response?.data?.message === 'Unauthorized' &&
            !originalRequest._retry
          ) {
            originalRequest._retry = true;
            try {
              const response = await api.get('/auth/refresh');
              const newToken = response.headers.authorization;
              setToken(newToken);
              originalRequest.headers.authorization = newToken;
              return api(originalRequest);
            } catch (err) {
              setToken(null);
            }
          }
          return Promise.reject(error);
        }
      );
  
      return () => {
        api.interceptors.response.eject(refreshInterceptor);
      };
    }, [token]);
  
    return (
      <AuthContext.Provider value={{ token, setToken }}>
        {children}
      </AuthContext.Provider>
    );
  };
  
  export default AuthProvider;
  