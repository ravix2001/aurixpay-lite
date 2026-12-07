<script setup>
import { ref, onMounted, computed } from "vue";
import { useRoute, useRouter } from "vue-router";
import api, { getErrorMessage } from "@/services/api";
import AppShell from "@/components/AppShell.vue";
import AppIcon from "@/components/AppIcon.vue";
const route = useRoute();
const router = useRouter();
const beneficiaries = ref([]);
const account = ref(null);
const loading = ref(true);
const sending = ref(false);
const error = ref("");
const success = ref(null);
const form = ref({
  beneficiaryId: route.query.beneficiaryId || "",
  amount: "",
  description: "",
});
const selected = computed(() =>
  beneficiaries.value.find((b) => b.id === form.value.beneficiaryId),
);
const money = (n) =>
  new Intl.NumberFormat("en-NP", { style: "currency", currency: "NPR" }).format(
    Number(n || 0),
  );
onMounted(async () => {
  try {
    const [b, a] = await Promise.all([
      api.get("/beneficiaries"),
      api.get("/accounts/me"),
    ]);
    beneficiaries.value = b.data;
    account.value = a.data;
  } catch (e) {
    error.value = getErrorMessage(e);
  } finally {
    loading.value = false;
  }
});
async function submit() {
  error.value = "";
  success.value = null;
  if (!form.value.beneficiaryId) {
    error.value = "Please select a beneficiary.";
    return;
  }
  const amount = Number(form.value.amount);
  if (
    !Number.isFinite(amount) ||
    amount <= 0 ||
    Math.round(amount * 100) !== amount * 100
  ) {
    error.value =
      "Enter a positive amount with no more than two decimal places.";
    return;
  }
  if (amount > Number(account.value?.balance || 0)) {
    error.value = "The transfer amount exceeds your available balance.";
    return;
  }
  if (!confirm(`Send ${money(amount)} to ${selected.value?.beneficiaryName}?`))
    return;
  sending.value = true;
  try {
    const { data } = await api.post("/transfers", {
      beneficiaryId: form.value.beneficiaryId,
      amount,
      description: form.value.description || null,
    });
    success.value = data;
    const { data: refreshed } = await api.get("/accounts/me");
    account.value = refreshed;
  } catch (e) {
    error.value = getErrorMessage(e);
  } finally {
    sending.value = false;
  }
}
</script>
<template>
  <AppShell>
    <section class="page-heading">
      <div>
        <h1>Make a transfer</h1>
      </div>
    </section>
    <div class="transfer-layout">
      <section class="content-card transfer-card">
        <div v-if="success" class="transfer-success">
          <div class="success-mark">✓</div>
          <div class="eyebrow">TRANSFER COMPLETE</div>
          <p>
            {{ money(success.amount) }} sent to {{ success.beneficiaryName }}.
          </p>
          <div class="reference-box">
            <span>TRANSACTION REFERENCE</span><strong class="mono">{{ success.reference }}</strong>
          </div>
          <div class="success-actions">
            <button class="btn btn-primary" @click="router.push('/transactions')">
              View transactions <AppIcon name="arrow" />
            </button><button class="btn btn-secondary" @click="
              success = null;
            form.amount = '';
            form.description = '';
            ">
              Make another transfer
            </button>
          </div>
        </div>
        <template v-else>
          <div v-if="loading" class="loading-panel">
            <span class="spinner"></span> Preparing transfer…
          </div>
          <form v-else class="form-stack transfer-form" @submit.prevent="submit">
            <label>Choose beneficiary<select v-model="form.beneficiaryId" required>
                <option value="" disabled>Select a saved beneficiary</option>
                <option v-for="b in beneficiaries" :key="b.id" :value="b.id">
                  {{ b.nickname || b.beneficiaryName }} — {{ b.bankName }}
                </option>
              </select></label>
            <div class="amount-field">
              <label for="transfer-amount">Amount to send</label>
              <div class="amount-input">
                <span>NPR</span><input id="transfer-amount" v-model="form.amount" type="number" min="0.01" step="0.01"
                  placeholder="0.00" required />
              </div>
              <small>Available balance: {{ money(account?.balance) }}</small>
            </div>
            <label>Description <span class="optional">OPTIONAL</span><input v-model="form.description" maxlength="255"
                placeholder="khaja, sappati" /></label>
            <div v-if="error" class="alert alert-error">{{ error }}</div>
            <button class="btn btn-primary btn-full" :disabled="sending || !beneficiaries.length">
              <AppIcon name="arrow" />
              {{ sending ? "Processing transfer…" : "Review & send transfer" }}
            </button>
          </form>
          <div v-if="!loading && !beneficiaries.length" class="inline-empty">
            You need to
            <RouterLink to="/beneficiaries">add a beneficiary</RouterLink>
            before making a transfer.
          </div>
        </template>
      </section>

    </div>
  </AppShell>
</template>
