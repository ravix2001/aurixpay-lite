<script setup>
import { ref } from "vue";
import { useRouter } from "vue-router";
import { useAuthStore } from "@/stores/auth";
import { getErrorMessage } from "@/services/api";
const router = useRouter();
const auth = useAuthStore();
const email = ref("");
const password = ref("");
const loading = ref(false);
const error = ref("");
const showPassword = ref(false);
async function submit() {
  error.value = "";
  loading.value = true;
  try {
    await auth.login({ email: email.value.trim(), password: password.value });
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
        <div class="eyebrow">WELCOME BACK</div>
        <h2>Sign in to AurixPay</h2>
        <form class="form-stack" @submit.prevent="submit">
          <label>Email address<input v-model="email" type="email" autocomplete="email" placeholder="you@example.com"
              required /></label><label>Password
            <div class="password-wrap">
              <input v-model="password" :type="showPassword ? 'text' : 'password'" autocomplete="current-password"
                placeholder="Enter your password" required /><button type="button" class="password-toggle"
                @click="showPassword = !showPassword">
                {{ showPassword ? "Hide" : "Show" }}
              </button>
            </div>
          </label>
          <div v-if="error" class="alert alert-error">{{ error }}</div>
          <button class="btn btn-primary btn-full" :disabled="loading">
            {{ loading ? "Signing in…" : "Sign in" }}
          </button>
        </form>
        <p class="auth-switch">
          New to AurixPay?
          <RouterLink to="/register">Create an account</RouterLink>
        </p>
      </div>
    </div>
  </div>
</template>
