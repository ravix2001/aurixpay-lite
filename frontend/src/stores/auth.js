import { defineStore } from "pinia";
import { ref, computed } from "vue";
import api from "@/services/api";

export const useAuthStore = defineStore("auth", () => {
  const token = ref(localStorage.getItem("aurixpay_access_token") || "");
  const user = ref(JSON.parse(localStorage.getItem("aurixpay_user") || "null"));
  const isAuthenticated = computed(() => Boolean(token.value));
  const isStaff = computed(() => user.value?.role === "STAFF");

  function persist(data) {
    token.value = data.accessToken;
    user.value = {
      userId: data.userId,
      fullName: data.fullName,
      email: data.email,
      role: data.role,
    };
    localStorage.setItem("aurixpay_access_token", token.value);
    localStorage.setItem("aurixpay_user", JSON.stringify(user.value));
  }

  function restore() {
    token.value = localStorage.getItem("aurixpay_access_token") || "";
    try {
      user.value = JSON.parse(localStorage.getItem("aurixpay_user") || "null");
    } catch {
      user.value = null;
    }
  }

  async function login(credentials) {
    const { data } = await api.post("/auth/login", credentials);
    persist(data);
    return data;
  }

  async function register(payload) {
    const { data } = await api.post("/auth/register", payload);
    persist(data);
    return data;
  }

  async function logout() {
    try {
      if (token.value) await api.post("/auth/logout");
    } finally {
      token.value = "";
      user.value = null;
      localStorage.removeItem("aurixpay_access_token");
      localStorage.removeItem("aurixpay_user");
    }
  }

  async function refreshUser() {
    const { data } = await api.get("/users/me");
    user.value = { ...user.value, ...data };
    localStorage.setItem("aurixpay_user", JSON.stringify(user.value));
    return data;
  }

  return {
    token,
    user,
    isAuthenticated,
    isStaff,
    persist,
    restore,
    login,
    register,
    logout,
    refreshUser,
  };
});
