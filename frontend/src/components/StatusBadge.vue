<script setup>
import { computed } from "vue";

const props = defineProps({ status: { type: String, default: "" } });
const label = computed(() => {
  const value = props.status || "Unknown";
  return value.charAt(0).toUpperCase() + value.slice(1).toLowerCase();
});
</script>
<template>
  <span class="status-badge" :class="`status-${(status || 'unknown').toLowerCase()}`">{{ label }}</span>
</template>
