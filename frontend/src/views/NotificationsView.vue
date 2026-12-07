<script setup>
import { ref, onMounted, computed } from "vue";
import api, { getErrorMessage } from "@/services/api";
import AppShell from "@/components/AppShell.vue";
const items = ref([]);
const loading = ref(true);
const error = ref("");
const unreadCount = computed(() => items.value.filter((n) => !n.readAt).length);
const date = (d) => (d ? new Date(d).toLocaleString() : "—");
async function load() {
  try {
    const { data } = await api.get("/notifications");
    items.value = data;
  } catch (e) {
    error.value = getErrorMessage(e);
  } finally {
    loading.value = false;
  }
}
async function markRead(item) {
  if (item.readAt) return;
  try {
    await api.patch(`/notifications/${item.id}/read`);
    item.readAt = new Date().toISOString();
  } catch (e) {
    error.value = getErrorMessage(e);
  }
}
async function markAll() {
  for (const item of items.value.filter((n) => !n.readAt)) await markRead(item);
}
onMounted(load);
</script>
<template>
  <AppShell
    ><section class="page-heading page-heading-actions">
      <div>
        <h1>Notifications</h1>
      </div>
      <button v-if="unreadCount" class="btn btn-secondary" @click="markAll">
        Mark all as read
      </button>
    </section>
    <div v-if="error" class="alert alert-error">{{ error }}</div>
    <section class="content-card">
      <div class="section-heading">
        <div>
          <h2>
            All notifications <span class="count-pill">{{ items.length }}</span>
          </h2>
        </div>
        <span class="result-count">{{ unreadCount }} unread</span>
      </div>
      <div v-if="loading" class="loading-panel">
        <span class="spinner"></span> Loading notifications…
      </div>
      <div v-else-if="items.length" class="notification-list">
        <button
          v-for="item in items"
          :key="item.id"
          class="notification-row"
          :class="{ unread: !item.readAt }"
          @click="markRead(item)"
        >
          <div class="notification-copy">
            <strong>{{ item.title }}</strong>
            <p>{{ item.message }}</p>
          </div>
          <small class="notification-date">{{ date(item.createdAt) }}</small>
          <span v-if="!item.readAt" class="unread-indicator">NEW</span
          ><AppIcon v-else name="check" size="16" />
        </button>
      </div>
      <div v-else class="empty-state">
        <strong>You're all caught up</strong>
      </div>
    </section></AppShell
  >
</template>
