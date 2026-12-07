<script setup>
import { computed, ref, onMounted } from "vue";
import { useRoute, useRouter } from "vue-router";
import { useAuthStore } from "@/stores/auth";
import api from "@/services/api";
import AppIcon from "./AppIcon.vue";
const route = useRoute();
const router = useRouter();
const auth = useAuthStore();
const mobileOpen = ref(false);
const unread = ref(0);
const nav = computed(() => [
  { label: "Overview", path: "/dashboard", icon: "grid" },
  { label: "Transactions", path: "/transactions", icon: "wallet" },
  { label: "Transfer money", path: "/transfer", icon: "send" },
  { label: "Deposit money", path: "/deposit", icon: "plus" },
  { label: "Beneficiaries", path: "/beneficiaries", icon: "users" },
  {
    label: "Notifications",
    path: "/notifications",
    icon: "bell",
    count: unread.value,
  },
  ...(auth.isStaff
    ? [
      {
        label: "Staff operations",
        path: "/staff/transactions",
        icon: "shield",
      },
    ]
    : []),
]);
const pageTitle = computed(
  () =>
    ({
      "/dashboard": "Overview",
      "/transactions": "Transactions",
      "/transfer": "Transfer money",
      "/deposit": "Deposit money",
      "/beneficiaries": "Beneficiaries",
      "/notifications": "Notifications",
      "/profile": "Profile settings",
      "/staff/transactions": "Staff operations",
    })[route.path] || "AurixPay",
);
onMounted(async () => {
  try {
    const { data } = await api.get("/notifications");
    unread.value = data.filter((n) => !n.readAt).length;
  } catch {
    /* shown on notification page */
  }
});
async function signOut() {
  await auth.logout();
  router.push("/login");
}
</script>
<template>
  <div class="app-shell">
    <div v-if="mobileOpen" class="mobile-scrim" @click="mobileOpen = false"></div>
    <aside class="sidebar" :class="{ 'sidebar-open': mobileOpen }">
      <div class="brand">
        <span>AurixPay</span>
      </div>
      <div class="workspace-label">WORKSPACE</div>
      <nav class="side-nav">
        <RouterLink v-for="item in nav" :key="item.path" :to="item.path" class="nav-link"
          :class="{ active: route.path === item.path }" @click="mobileOpen = false">
          <AppIcon :name="item.icon" /><span>{{ item.label }}</span><span v-if="item.count" class="nav-count">{{
            item.count }}</span>
        </RouterLink>
      </nav>
    </aside>
    <main class="main-area">
      <header class="topbar">
        <button class="icon-button mobile-menu" @click="mobileOpen = !mobileOpen">
          <AppIcon name="menu" />
        </button>
        <div class="breadcrumbs">
          AurixPay <span>/</span> <strong>{{ pageTitle }}</strong>
        </div>
        <div class="topbar-actions">
          <RouterLink to="/notifications" class="icon-button notification-button" aria-label="Notifications">
            <AppIcon name="bell" /><i v-if="unread" class="notification-dot"></i>
          </RouterLink>
          <RouterLink to="/profile" class="top-avatar">{{
            (auth.user?.fullName || auth.user?.email || "A")
              .slice(0, 1)
              .toUpperCase()
          }}</RouterLink><button class="btn btn-secondary btn-small header-sign-out" @click="signOut">
            <AppIcon name="logout" /> Sign out
          </button>
        </div>
      </header>
      <div class="page-content">
        <slot />
      </div>
      <footer class="footer">
        <span>© {{ new Date().getFullYear() }} AurixPay</span>
      </footer>
    </main>
  </div>
</template>
