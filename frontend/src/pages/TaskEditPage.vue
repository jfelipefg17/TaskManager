<script setup lang="ts">
import { onMounted, computed } from 'vue'
import { useRoute, useRouter, RouterLink } from 'vue-router'
import TaskForm from '@/components/TaskForm.vue'
import { tasksStore } from '@/lib/tasksStore'


const route = useRoute(); const router = useRouter()
const id = computed(() => String(route.params.id))


onMounted(async () => { if (!tasksStore.state.items.length) await tasksStore.fetchAll() })


const model = computed(() => tasksStore.state.items.find(t => t.id === id.value))


async function handleSubmit(payload: any) {
await tasksStore.patch(id.value, payload)
router.push(`/tasks/${id.value}`)
}
</script>


<template>
<section class="page">
<header class="header">
<RouterLink :to="`/tasks/${id}`">← Back to Details</RouterLink>
<h1>Edit Task</h1>
</header>
<TaskForm v-if="model" :model-value="model" @submit="handleSubmit" @cancel="$router.back()" />
<div v-else class="state">Loading…</div>
</section>
</template>


<style scoped>
.page { max-width:720px; margin:2rem auto; padding:0 1rem; display:grid; gap:1rem; }
.header { display:grid; gap:.5rem; }
.state { padding:1rem; border:1px solid #e5e7eb; border-radius:.5rem; }
</style>