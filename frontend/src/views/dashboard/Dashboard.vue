<template>
  <div class="dashboard-container">
    <AdminDashboard v-if="roleKey === 'admin'" />
    <ManagerDashboard v-else-if="roleKey === 'manager'" />
    <WorkerDashboard v-else />
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useUserStore } from '@/store/user'
import AdminDashboard from './AdminDashboard.vue'
import ManagerDashboard from './ManagerDashboard.vue'
import WorkerDashboard from './WorkerDashboard.vue'

const userStore = useUserStore()
const roleKey = computed(() => {
  const info = userStore.userInfo || {}
  return info.roleKey || info.roleName || ''
})
</script>

<style scoped>
.dashboard-container {
  min-height: 100%;
}
</style>
