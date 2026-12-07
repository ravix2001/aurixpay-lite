<script setup>
import { ref, onMounted } from "vue";
import api, { getErrorMessage } from "@/services/api";
import AppShell from "@/components/AppShell.vue";
import AppIcon from "@/components/AppIcon.vue";
const items = ref([]);
const loading = ref(true);
const error = ref("");
const success = ref("");
const showForm = ref(false);
const saving = ref(false);
const form = ref({
  beneficiaryName: "",
  accountNumber: "",
  bankName: "",
  nickname: "",
});
async function load() {
  loading.value = true;
  try {
    const { data } = await api.get("/beneficiaries");
    items.value = data;
  } catch (e) {
    error.value = getErrorMessage(e);
  } finally {
    loading.value = false;
  }
}
async function create() {
  saving.value = true;
  error.value = "";
  success.value = "";
  try {
    await api.post("/beneficiaries", form.value);
    form.value = {
      beneficiaryName: "",
      accountNumber: "",
      bankName: "",
      nickname: "",
    };
    showForm.value = false;
    success.value = "Beneficiary added successfully.";
    await load();
  } catch (e) {
    error.value = getErrorMessage(e);
  } finally {
    saving.value = false;
  }
}
async function remove(item) {
  if (!confirm(`Remove ${item.beneficiaryName} from your beneficiaries?`))
    return;
  try {
    await api.delete(`/beneficiaries/${item.id}`);
    items.value = items.value.filter((x) => x.id !== item.id);
    success.value = "Beneficiary removed.";
  } catch (e) {
    error.value = getErrorMessage(e);
  }
}
onMounted(load);
</script>
<template>
  <AppShell
    ><section class="page-heading page-heading-actions">
      <div>
        <h1>Beneficiaries</h1>
      </div>
      <button class="btn btn-primary" @click="showForm = !showForm">
        <AppIcon name="plus" /> Add beneficiary
      </button>
    </section>
    <div v-if="success" class="alert alert-success">{{ success }}</div>
    <div v-if="error" class="alert alert-error">{{ error }}</div>
    <section v-if="showForm" class="content-card form-card">
      <div class="section-heading">
        <div>
          <h2>Add a beneficiary</h2>
        </div>
        <button class="icon-button" @click="showForm = false">
          <AppIcon name="close" />
        </button>
      </div>
      <form class="form-grid" @submit.prevent="create">
        <label
          >Beneficiary name<input
            v-model="form.beneficiaryName"
            required
            placeholder="Full name" /></label
        ><label
          >Account number<input
            v-model="form.accountNumber"
            required
            placeholder="Account number" /></label
        ><label
          >Bank name<input
            v-model="form.bankName"
            required
            placeholder="Bank name" /></label
        ><label
          >Nickname <span class="optional">OPTIONAL</span
          ><input v-model="form.nickname" placeholder="e.g. Rent, Family"
        /></label>
        <div class="form-actions">
          <button
            type="button"
            class="btn btn-secondary"
            @click="showForm = false"
          >
            Cancel</button
          ><button class="btn btn-primary" :disabled="saving">
            {{ saving ? "Saving…" : "Save beneficiary" }}
          </button>
        </div>
      </form>
    </section>
    <section class="content-card">
      <div class="section-heading">
        <div>
          <h2>
            Your beneficiaries
            <span class="count-pill">{{ items.length }}</span>
          </h2>
        </div>
      </div>
      <div v-if="loading" class="loading-panel">
        <span class="spinner"></span> Loading beneficiaries…
      </div>
      <div v-else-if="items.length" class="beneficiary-list">
        <div v-for="item in items" :key="item.id" class="beneficiary-row">
          <div class="beneficiary-info">
            <strong>{{ item.nickname || item.beneficiaryName }}</strong
            ><span>{{ item.beneficiaryName }} - {{ item.bankName }}</span
            ><small class="mono">{{ item.accountNumber }}</small>
          </div>
          <div class="beneficiary-actions">
            <RouterLink
              :to="{ path: '/transfer', query: { beneficiaryId: item.id } }"
              class="btn btn-secondary btn-small"
              >Send money <AppIcon name="arrow" size="14" /></RouterLink
            ><button
              class="icon-button danger-icon"
              title="Remove beneficiary"
              @click="remove(item)"
            >
              ×
            </button>
          </div>
        </div>
      </div>
      <div v-else class="empty-state">
        <div class="empty-icon">+</div>
        <strong>No beneficiaries yet</strong>
        <button class="btn btn-primary btn-small" @click="showForm = true">
          Add your first beneficiary
        </button>
      </div>
    </section></AppShell
  >
</template>
