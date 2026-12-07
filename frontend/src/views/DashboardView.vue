<script setup>
import { ref, onMounted, computed } from "vue";
import { useAuthStore } from "@/stores/auth";
import api, { getErrorMessage } from "@/services/api";
import AppShell from "@/components/AppShell.vue";
import AppIcon from "@/components/AppIcon.vue";
import StatusBadge from "@/components/StatusBadge.vue";
import EmptyState from "@/components/EmptyState.vue";

const auth = useAuthStore();
const account = ref(null);
const transactions = ref([]);
const loading = ref(true);
const error = ref("");
const firstName = computed(
  () => (auth.user?.fullName || "there").trim().split(/\s+/)[0],
);
const money = (value) =>
  new Intl.NumberFormat("en-NP", {
    style: "currency",
    currency: account.value?.currency || "NPR",
    maximumFractionDigits: 2,
  }).format(Number(value || 0));
const date = (value) =>
  value
    ? new Date(value).toLocaleDateString("en-NP", {
      day: "2-digit",
      month: "short",
      year: "numeric",
    })
    : "—";
onMounted(async () => {
  try {
    const results = await Promise.all([
      api.get("/accounts/me"),
      api.get("/transactions", { params: { page: 0, size: 5 } }),
    ]);
    account.value = results[0].data;
    transactions.value = results[1].data.content || [];
  } catch (e) {
    error.value = getErrorMessage(e);
  } finally {
    loading.value = false;
  }
});
</script>
<template>
  <AppShell>
    <section class="welcome-row">
      <div>
        <h1>Good day, {{ firstName }}</h1>

      </div>
      <RouterLink to="/transfer" class="btn btn-primary">New transfer
      </RouterLink>
    </section>
    <div v-if="error" class="alert alert-error">{{ error }}</div>
    <div v-if="loading" class="loading-panel">
      <span class="spinner"></span> Loading your account…
    </div>
    <template v-else>
      <section class="overview-grid">
        <div class="balance-card">
          <div class="balance-top">
            <span>AVAILABLE BALANCE</span><span class="balance-chip">{{ account?.status || "ACCOUNT" }}</span>
          </div>
          <div class="balance-amount">{{ money(account?.balance) }}</div>
          <div class="balance-bottom">
            <div>
              <span class="muted-on-dark">ACCOUNT NUMBER</span><strong>{{ account?.accountNumber || "Not available"
              }}</strong>
            </div>
            <div class="balance-currency">{{ account?.currency || "NPR" }}</div>
          </div>
        </div>
        <div class="quick-card">
          <h3>Transfer Money</h3>
          <RouterLink to="/transfer" class="text-link">Make a transfer <AppIcon name="arrow" size="14" /></RouterLink>
        </div>
        <div class="quick-card">
          <h3>Your beneficiaries</h3>
          <RouterLink to="/beneficiaries" class="text-link">View beneficiaries <AppIcon name="arrow" size="14" /></RouterLink>
        </div>
      </section>
      <section class="content-card transactions-card">
        <div class="section-heading">
          <div>

            <h2>Recent transactions</h2>
          </div>
          <RouterLink to="/transactions" class="text-link">View all <AppIcon name="arrow" size="14" /></RouterLink>
        </div>
        <div v-if="transactions.length" class="table-wrap">
          <table>
            <thead>
              <tr>
                <th>RECIPIENT</th>
                <th>REFERENCE</th>
                <th>DATE</th>
                <th>STATUS</th>
                <th class="align-right">AMOUNT</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="tx in transactions" :key="tx.id">
                <td>
                  <div class="person-cell">
                    <div>
                      <strong>{{ tx.beneficiaryName || "Beneficiary" }}</strong><small>{{ tx.beneficiaryAccountNumber ||
                        "—" }}</small>
                    </div>
                  </div>
                </td>
                <td>{{ tx.reference }}</td>
                <td>{{ date(tx.createdAt) }}</td>
                <td>
                  <StatusBadge :status="tx.status" />
                </td>
                <td class="align-right amount-negative">
                  −{{ money(tx.amount) }}
                </td>
              </tr>
            </tbody>
          </table>
        </div>
        <EmptyState v-else title="No transactions yet">
          <RouterLink to="/transfer" class="btn btn-secondary btn-small">Make a transfer
          </RouterLink>
        </EmptyState>
      </section>
    </template>
  </AppShell>
</template>
