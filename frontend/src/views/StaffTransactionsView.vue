<script setup>
import { ref, onMounted, watch } from "vue";
import api, { getErrorMessage } from "@/services/api";
import AppShell from "@/components/AppShell.vue";
import StatusBadge from "@/components/StatusBadge.vue";
const filters = ref({
  status: "",
  minAmount: "",
  maxAmount: "",
  startDate: "",
  endDate: "",
});
const result = ref({ content: [], totalPages: 0, totalElements: 0 });
const page = ref(0);
const loading = ref(false);
const error = ref("");
const success = ref("");
const money = (n) =>
  new Intl.NumberFormat("en-NP", { style: "currency", currency: "NPR" }).format(
    Number(n || 0),
  );
const date = (d) => (d ? new Date(d).toLocaleString() : "—");
async function load() {
  loading.value = true;
  error.value = "";
  try {
    const params = { page: page.value, size: 10 };
    Object.entries(filters.value).forEach(([k, v]) => {
      if (v !== "") params[k] = v;
    });
    const { data } = await api.get("/staff/transactions", { params });
    result.value = data;
  } catch (e) {
    error.value = getErrorMessage(e);
  } finally {
    loading.value = false;
  }
}
async function update(tx, action) {
  error.value = "";
  success.value = "";
  try {
    await api.put(`/staff/transactions/${tx.id}/${action}`);
    const labels = { flag: "flagged", approve: "approved", reject: "rejected" };
    success.value = `Transaction ${labels[action]} successfully.`;
    await load();
  } catch (e) {
    error.value = getErrorMessage(e);
  }
}
function applyFilters() {
  page.value = 0;
  load();
}
watch(page, load);
onMounted(load);
</script>
<template>
  <AppShell
    ><section class="page-heading">
      <div>
        <h1>Staff operations</h1>
      </div>
    </section>
    <div v-if="success" class="alert alert-success">{{ success }}</div>
    <div v-if="error" class="alert alert-error">{{ error }}</div>
    <section class="content-card">
      <div class="section-heading">
        <div>
          <h2>All transactions</h2>
        </div>
        <span class="result-count">{{ result.totalElements }} records</span>
      </div>
      <form class="filter-grid" @submit.prevent="applyFilters">
        <label
          >Status<select v-model="filters.status">
            <option value="">All statuses</option>
            <option>PENDING</option>
            <option>COMPLETED</option>
            <option>FLAGGED</option>
            <option>APPROVED</option>
            <option>REJECTED</option>
          </select></label
        ><label
          >Min amount<input
            v-model="filters.minAmount"
            type="number"
            min="0"
            step="0.01"
            placeholder="0.00" /></label
        ><label
          >Max amount<input
            v-model="filters.maxAmount"
            type="number"
            min="0"
            step="0.01"
            placeholder="Any" /></label
        ><label>From<input v-model="filters.startDate" type="date" /></label
        ><label>To<input v-model="filters.endDate" type="date" /></label
        ><button class="btn btn-primary" type="submit">Apply filters</button>
      </form>
      <div v-if="loading" class="loading-panel">
        <span class="spinner"></span> Loading transactions…
      </div>
      <div v-else-if="result.content.length" class="table-wrap">
        <table>
          <thead>
            <tr>
              <th>PARTIES</th>
              <th>REFERENCE</th>
              <th>DATE</th>
              <th>STATUS</th>
              <th class="align-right">AMOUNT</th>
              <th>ACTIONS</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="tx in result.content" :key="tx.id">
              <td>
                <div class="staff-parties">
                  <strong>{{ tx.senderName || "Customer" }}</strong
                  ><small>to {{ tx.beneficiaryName || "—" }}</small>
                </div>
              </td>
              <td>{{ tx.reference }}</td>
              <td>{{ date(tx.createdAt) }}</td>
              <td><StatusBadge :status="tx.status" /></td>
              <td class="align-right">{{ money(tx.amount) }}</td>
              <td>
                <div class="table-actions">
                  <button
                    class="action-button flag-action"
                    @click="update(tx, 'flag')"
                  >
                    Flag</button
                  ><button
                    class="action-button approve-action"
                    @click="update(tx, 'approve')"
                  >
                    Approve</button
                  ><button
                    class="action-button reject-action"
                    @click="update(tx, 'reject')"
                  >
                    Reject</button
                  ><span
                    v-if="false"
                    class="muted-text"
                    >—</span
                  >
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
      <div v-else class="empty-state">
        <strong>No matching transactions</strong>
        <p>Adjust the filters to see more records.</p>
      </div>
      <div class="pagination">
        <span
          >Page {{ result.totalPages ? page + 1 : 0 }} of
          {{ result.totalPages }}</span
        >
        <div>
          <button
            class="btn btn-secondary btn-small"
            :disabled="page === 0 || loading"
            @click="page--"
          >
            Previous</button
          ><button
            class="btn btn-secondary btn-small"
            :disabled="page + 1 >= result.totalPages || loading"
            @click="page++"
          >
            Next
          </button>
        </div>
      </div>
    </section></AppShell
  >
</template>
