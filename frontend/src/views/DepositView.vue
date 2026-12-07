<script setup>
import {onMounted, ref} from "vue";
import {useRouter} from "vue-router";
import api, {getErrorMessage} from "@/services/api";
import AppShell from "@/components/AppShell.vue";
import AppIcon from "@/components/AppIcon.vue";

const router = useRouter();
const account = ref(null);
const amount = ref("");
const description = ref("");
const loading = ref(true);
const depositing = ref(false);
const error = ref("");
const success = ref(null);

const money = (value) =>
    new Intl.NumberFormat("en-NP", {
      style: "currency",
      currency: "NPR",
    }).format(Number(value || 0));

onMounted(async () => {
  try {
    const {data} = await api.get("/accounts/me");
    account.value = data;
  } catch (e) {
    error.value = getErrorMessage(e);
  } finally {
    loading.value = false;
  }
});

async function submit() {
  error.value = "";
  success.value = null;
  const value = Number(amount.value);

  if (!Number.isFinite(value) || value <= 0 || Math.round(value * 100) !== value * 100) {
    error.value = "Enter a positive amount with no more than two decimal places.";
    return;
  }

  depositing.value = true;
  try {
    const {data} = await api.post("/accounts/me/deposit", {
      amount: value,
      description: description.value || null,
    });
    success.value = data;
    amount.value = "";
    description.value = "";
    account.value.balance = data.availableBalance;
  } catch (e) {
    error.value = getErrorMessage(e);
  } finally {
    depositing.value = false;
  }
}
</script>

<template>
  <AppShell>
    <section class="page-heading">
      <div>
        <h1>Deposit money</h1>
      </div>
    </section>

    <div class="transfer-layout">
      <section class="content-card transfer-card">
        <div v-if="loading" class="loading-panel">
          <span class="spinner"></span> Loading your account…
        </div>
        <div v-else-if="success" class="transfer-success">
          <div class="success-mark">✓</div>
          <div class="eyebrow">DEPOSIT SUCCESSFUL</div>
          <h2>Your account has been funded.</h2>
          <p>{{ money(success.amount) }} was added to your account.</p>
          <div class="reference-box">
            <span>AVAILABLE BALANCE</span>
            <strong>{{ money(success.availableBalance) }}</strong>
          </div>
          <div class="success-actions">
            <button class="btn btn-primary" @click="router.push('/dashboard')">
              View dashboard <AppIcon name="arrow"/>
            </button>
            <button class="btn btn-secondary" @click="success = null">
              Make another deposit
            </button>
          </div>
        </div>
        <form v-else class="form-stack transfer-form" @submit.prevent="submit">
          <div class="amount-field">
            <label for="deposit-amount">Amount to deposit</label>
            <div class="amount-input">
              <span>NPR</span>
              <input
                  id="deposit-amount"
                  v-model="amount"
                  type="number"
                  min="0.01"
                  step="0.01"
                  placeholder="0.00"
                  required
              />
            </div>
            <small>Current balance: {{ money(account?.balance) }}</small>
          </div>
          <label>
            Description <span class="optional">OPTIONAL</span>
            <input
                v-model="description"
                maxlength="255"
                placeholder="What is this deposit for?"
            />
          </label>
          <div v-if="error" class="alert alert-error">{{ error }}</div>
          <button class="btn btn-primary btn-full" :disabled="depositing">
            <AppIcon name="arrow"/>
            {{ depositing ? "Processing deposit…" : "Deposit money" }}
          </button>
        </form>
      </section>
    </div>
  </AppShell>
</template>
