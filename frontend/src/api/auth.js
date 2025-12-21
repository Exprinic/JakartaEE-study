import apiClient from "./apiClient.js";

export const AuthAPI = {
    login: (credential) => {
        return apiClient.post('/auth/login', credential)
    },
    register: (credential) => {
        return apiClient.post('/auth/register', credential)
    },
    logout: (credential) => {
        return apiClient.post('/auth/logout', credential)
    },
}