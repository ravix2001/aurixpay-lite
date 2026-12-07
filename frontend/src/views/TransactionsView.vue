<script setup>
import { ref, onMounted, watch } from "vue";
import api, { getErrorMessage } from "@/services/api";
import AppShell from "@/components/AppShell.vue";
import StatusBadge from "@/components/StatusBadge.vue";
const result = ref({ content: [], totalPages: 0, totalElements: 0, number: 0 });
const search = ref("");
const page = ref(0);
const loading = ref(false);
const error = ref("");
const money = (n) =>
  new Intl.NumberFormat("en-NP", { style: "currency", currency: "NPR" }).format(
    Number(n || 0),
  );
const date = (d) => (d ? new Date(d).toLocaleString() : "—");
async function load() {
  loading.value = true;
  error.value = "";
  try {
    const { data } = await api.get("/transactions", {
      params: { search: search.value || undefined, page: page.value, size: 10 },
    });
    result.value = data;
  } catch (e) {
    error.value = getErrorMessage(e);
  } finally {
    loading.value = false;
  }
}
let timer;
watch(search, () => {
  clearTimeout(timer);
  timer = setTimeout(() => {
    page.value = 0;
    load();
  }, 350);
});
watch(page, load);
onMounted(load);
</script>
<template>
  <AppShell>
    <section class="page-heading">
      <div>
        <h1>Transactions</h1>
      </div>
    </section>
    <section class="content-card">
      <div class="toolbar">
        <div class="search-box">
          <AppIcon name="search" /><input v-model="search" placeholder="Search by recipient or reference…" />
        </div>
        <span class="result-count">{{ result.totalElements }} records</span>
      </div>
      <div v-if="error" class="alert alert-error">{{ error }}</div>
      <div v-if="loading" class="loading-panel">
        <span class="spinner"></span> Loading transactions…
      </div>
      <div v-else-if="result.content.length" class="table-wrap">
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
            <tr v-for="tx in result.content" :key="tx.id">
              <td>
                <div class="person-cell">

                  <div>
                    <strong>{{ tx.beneficiaryName || "—" }}</strong><small>{{ tx.beneficiaryAccountNumber || "—"
                    }}</small>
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
      <div v-else class="empty-state">
        <strong>No transactions found</strong>
      </div>
      <div class="pagination">
        <span>Page {{ result.totalPages ? page + 1 : 0 }} of
          {{ result.totalPages }}</span>
        <div>
          <button class="btn btn-secondary btn-small" :disabled="page === 0 || loading" @click="page--">
            Previous</button><button class="btn btn-secondary btn-small"
            :disabled="page + 1 >= result.totalPages || loading" @click="page++">
            Next
          </button>
        </div>
      </div>
    </section>
  </AppShell>
</template>
