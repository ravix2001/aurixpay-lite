<script setup>
import { ref } from "vue";
import { useRouter } from "vue-router";
import { useAuthStore } from "@/stores/auth";
import { getErrorMessage } from "@/services/api";
const router = useRouter();
const auth = useAuthStore();
const form = ref({ fullName: "", email: "", phoneNumber: "", password: "" });
const loading = ref(false);
const error = ref("");
async function submit() {
  error.value = "";
  loading.value = true;
  try {
    await auth.register(form.value);
    router.push("/dashboard");
  } catch (e) {
    error.value = getErrorMessage(e);
  } finally {
    loading.value = false;
  }
}
</script>
<template>
  <div class="auth-page">
    <div class="auth-form-side">
      <div class="auth-form-wrap">
        <div class="mobile-auth-brand">
          <span>AurixPay</span>
        </div>
        <h2>Create your account</h2>
        <form class="form-stack" @submit.prevent="submit">
          <label
            >Full name<input
              v-model="form.fullName"
              autocomplete="name"
              placeholder="Your full name"
              required
              maxlength="120" /></label
          ><label
            >Email address<input
              v-model="form.email"
              type="email"
              autocomplete="email"
              placeholder="you@example.com"
              required /></label
          ><label
            >Phone number<input
              v-model="form.phoneNumber"
              type="tel"
              autocomplete="tel"
              placeholder="98XXXXXXXX"
              required /></label
          ><label
            >Password<input
              v-model="form.password"
              type="password"
              autocomplete="new-password"
              placeholder="At least 8 characters"
              minlength="8"
              required
          /></label>
          <div v-if="error" class="alert alert-error">{{ error }}</div>
          <button class="btn btn-primary btn-full" :disabled="loading">
            {{ loading ? "Creating account…" : "Create account" }}
          </button>
        </form>
        <p class="auth-switch">
          Already have an account? <RouterLink to="/login">Sign in</RouterLink>
        </p>
      </div>
    </div>
  </div>
</template>
