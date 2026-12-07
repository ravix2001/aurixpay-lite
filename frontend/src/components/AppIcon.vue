<script setup>
import { computed } from "vue";
import {
  LayoutDashboard,
  WalletCards,
  Send,
  Users,
  Bell,
  UserRound,
  LogOut,
  Search,
  ArrowRight,
  Plus,
  Check,
  Menu,
  X,
  CalendarDays,
  ShieldCheck,
} from "lucide-vue-next";

const props = defineProps({
  name: { type: String, required: true },
  size: { type: Number, default: 18 },
});
const icons = {
  grid: LayoutDashboard,
  wallet: WalletCards,
  send: Send,
  users: Users,
  bell: Bell,
  user: UserRound,
  logout: LogOut,
  search: Search,
  arrow: ArrowRight,
  plus: Plus,
  check: Check,
  menu: Menu,
  close: X,
  calendar: CalendarDays,
  shield: ShieldCheck,
};
const iconComponent = computed(() => icons[props.name] || Check);
</script>

<template>
  <component :is="iconComponent" :size="size" :stroke-width="1.7" aria-hidden="true" />
</template>
