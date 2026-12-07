<script setup>
import { ref, onMounted } from "vue";
import { useAuthStore } from "@/stores/auth";
import api, { getErrorMessage } from "@/services/api";
import AppShell from "@/components/AppShell.vue";
const auth = useAuthStore();
const profile = ref({ fullName: "", email: "", phoneNumber: "", role: "" });
const password = ref("");
const confirmPassword = ref("");
const loading = ref(true);
const saving = ref(false);
const error = ref("");
const success = ref("");
const passwordError = ref("");
onMounted(async () => {
  try {
    const { data } = await api.get("/users/me");
    profile.value = data;
  } catch (e) {
    error.value = getErrorMessage(e);
  } finally {
    loading.value = false;
  }
});
async function saveProfile() {
  error.value = "";
  success.value = "";
  saving.value = true;
  try {
    const { data } = await api.put("/users/update", {
      fullName: profile.value.fullName,
      email: profile.value.email,
      phoneNumber: profile.value.phoneNumber,
    });
    profile.value = data;
    auth.user = { ...auth.user, ...data };
    localStorage.setItem("aurixpay_user", JSON.stringify(auth.user));
    success.value = "Your profile has been updated.";
  } catch (e) {
    error.value = getErrorMessage(e);
  } finally {
    saving.value = false;
  }
}
async function updatePassword() {
  passwordError.value = "";
  error.value = "";
  success.value = "";
  if (password.value.length < 8) {
    passwordError.value = "Password must be at least 8 characters.";
    return;
  }
  if (password.value !== confirmPassword.value) {
    passwordError.value = "The passwords do not match.";
    return;
  }
  saving.value = true;
  try {
    const { data } = await api.put("/users/update-password", {
      password: password.value,
    });
    success.value = data.message || "Password updated successfully.";
    password.value = "";
    confirmPassword.value = "";
  } catch (e) {
    passwordError.value = getErrorMessage(e);
  } finally {
    saving.value = false;
  }
}
</script>
<template>
  <AppShell>
    <section class="page-heading">
      <div>
        <h1>Profile settings</h1>
      </div>
    </section>
    <div v-if="error" class="alert alert-error">{{ error }}</div>
    <div v-if="success" class="alert alert-success">{{ success }}</div>
    <div v-if="loading" class="loading-panel">
      <span class="spinner"></span> Loading profile…
    </div>
    <div v-else class="profile-layout">
      <section class="content-card">
        <div class="section-heading">
          <div>
            <h2>Your profile</h2>
          </div>
        </div>
        <div class="profile-identity">
          <div class="profile-avatar">
            {{ (profile.fullName || "A").slice(0, 1).toUpperCase() }}
          </div>
          <div>
            <strong>{{ profile.fullName }}</strong><span>{{ profile.role }}</span>
          </div>
        </div>
        <form class="form-stack" @submit.prevent="saveProfile">
          <label>Full name<input v-model="profile.fullName" required maxlength="120" /></label><label>Email
            address<input v-model="profile.email" type="email" required /></label><label>Phone number<input
              v-model="profile.phoneNumber" type="tel" required /></label><button class="btn btn-primary"
            :disabled="saving">
            {{ saving ? "Saving…" : "Save changes" }}
          </button>
        </form>
      </section>
      <section class="content-card">
        <div class="section-heading">
          <div>
            <h2>Change password</h2>
          </div>
          <span class="security-icon">
            <AppIcon name="shield" />
          </span>
        </div>
        <form class="form-stack" @submit.prevent="updatePassword">
          <label>New password<input v-model="password" type="password" minlength="8" autocomplete="new-password"
              required placeholder="At least 8 characters" /></label><label>Confirm new password<input
              v-model="confirmPassword" type="password" minlength="8" autocomplete="new-password" required
              placeholder="Enter it again" /></label>
          <div v-if="passwordError" class="alert alert-error">
            {{ passwordError }}
          </div>
          <button class="btn btn-secondary" :disabled="saving">
            {{ saving ? "Updating…" : "Update password" }}
          </button>
        </form>
      </section>
    </div>
  </AppShell>
</template>
