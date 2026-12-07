<script setup>
defineProps({ title: String, description: String });
</script>
<template>
  <div class="empty-state">
    <strong>{{ title }}</strong>
    <p>{{ description }}</p>
    <slot />
  </div>
</template>
