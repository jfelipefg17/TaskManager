<script setup lang="ts">
import { useRouter, RouterLink } from 'vue-router'
import TaskForm from '@/components/TaskForm.vue'
import { tasksStore } from '@/lib/tasksStore'


const router = useRouter()


async function handleSubmit(payload: any) {
try {
  console.log('Submitting task:', payload)
  const created = await tasksStore.create(payload)
  console.log('Task created:', created)
  await router.push(`/tasks/${created.id}`)
} catch (error) {
  console.error('Error creating task:', error)
  alert('Failed to create task: ' + (error as Error).message)
}
}
</script>


<template>
<section class="page">
<header class="header">
<RouterLink to="/tasks/remaining">← Back to Remaining</RouterLink>
<h1>New Task</h1>
</header>
<TaskForm @submit="handleSubmit" @cancel="$router.back()" />
</section>
</template>


<style scoped>
.page { max-width:720px; margin:2rem auto; padding:0 1rem; display:grid; gap:1rem; }
.header { display:grid; gap:.5rem; }
</style>