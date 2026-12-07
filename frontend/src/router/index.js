import { createRouter, createWebHistory } from "vue-router";
import { useAuthStore } from "@/stores/auth";
import AuthView from "@/views/AuthView.vue";
import RegisterView from "@/views/RegisterView.vue";
import DashboardView from "@/views/DashboardView.vue";
import TransactionsView from "@/views/TransactionsView.vue";
import BeneficiariesView from "@/views/BeneficiariesView.vue";
import TransferView from "@/views/TransferView.vue";
import DepositView from "@/views/DepositView.vue";
import NotificationsView from "@/views/NotificationsView.vue";
import ProfileView from "@/views/ProfileView.vue";
import StaffTransactionsView from "@/views/StaffTransactionsView.vue";

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: "/", redirect: "/dashboard" },
    { path: "/login", component: AuthView, meta: { guestOnly: true } },
    { path: "/register", component: RegisterView, meta: { guestOnly: true } },
    {
      path: "/dashboard",
      component: DashboardView,
      meta: { requiresAuth: true },
    },
    {
      path: "/transactions",
      component: TransactionsView,
      meta: { requiresAuth: true },
    },
    {
      path: "/beneficiaries",
      component: BeneficiariesView,
      meta: { requiresAuth: true },
    },
    {
      path: "/transfer",
      component: TransferView,
      meta: { requiresAuth: true },
    },
    {
      path: "/deposit",
      component: DepositView,
      meta: { requiresAuth: true },
    },
    {
      path: "/notifications",
      component: NotificationsView,
      meta: { requiresAuth: true },
    },
    { path: "/profile", component: ProfileView, meta: { requiresAuth: true } },
    {
      path: "/staff/transactions",
      component: StaffTransactionsView,
      meta: { requiresAuth: true, staffOnly: true },
    },
    { path: "/:pathMatch(.*)*", redirect: "/dashboard" },
  ],
});

router.beforeEach((to) => {
  const auth = useAuthStore();
  if (to.meta.requiresAuth && !auth.isAuthenticated) return "/login";
  if (to.meta.guestOnly && auth.isAuthenticated) return "/dashboard";
  if (to.meta.staffOnly && !auth.isStaff) return "/dashboard";
});

export default router;
