<template>
  <div class="page-container">
    <div class="page-header">
      <h1 class="page-title">保洁任务</h1>
      <UButton v-if="canAssign" @click="openAssignModal">
        派发任务
      </UButton>
    </div>

    <div class="flex space-x-2 mb-4">
      <UButton
        v-for="filter in statusFilters"
        :key="filter.value"
        :variant="currentFilter === filter.value ? 'solid' : 'outline'"
        size="sm"
        @click="currentFilter = filter.value"
      >
        {{ filter.label }}
      </UButton>
    </div>

    <UCard class="table-fixed-actions">
      <UTable :rows="filteredTasks" :columns="columns">
        <template #room-data="{ row }">
          <span>{{ row.room?.roomNo || '-' }}</span>
        </template>
        <template #cleaner-data="{ row }">
          <span>{{ row.cleaner?.name || '未分配' }}</span>
        </template>
        <template #priority-data="{ row }">
          <UBadge :color="getPriorityColor(row.priority)" variant="solid">
            {{ getPriorityLabel(row.priority) }}
          </UBadge>
        </template>
        <template #status-data="{ row }">
          <UBadge :class="getStatusClass(row.status)">
            {{ getStatusLabel(row.status) }}
          </UBadge>
        </template>
        <template #actions-data="{ row }">
          <div class="flex space-x-2">
            <UButton
              v-if="canAssign && row.status === 'PENDING' && !row.cleanerId"
              size="sm"
              variant="ghost"
              @click="openAssignModal(row)"
            >
              派发
            </UButton>
            <UButton
              v-if="canAssign && row.status === 'PENDING' && row.cleanerId"
              size="sm"
              variant="ghost"
              color="blue"
              @click="openAssignModal(row)"
            >
              改派
            </UButton>
            <UButton
              v-if="canUpdateStatus && row.status === 'PENDING' && row.cleanerId"
              size="sm"
              variant="ghost"
              color="yellow"
              @click="handleStart(row)"
            >
              开始
            </UButton>
            <UButton
              v-if="canUpdateStatus && row.status === 'IN_PROGRESS'"
              size="sm"
              variant="ghost"
              color="green"
              @click="handleComplete(row)"
            >
              完成
            </UButton>
          </div>
        </template>
      </UTable>
      <div v-if="filteredTasks.length === 0" class="text-center py-8 text-gray-500">
        暂无任务数据
      </div>
    </UCard>

    <UModal v-model="assignModalOpen" :title="editingTask ? '派发任务' : '新增任务'">
      <form @submit.prevent="handleSubmit">
        <div class="space-y-4">
          <div v-if="!editingTask">
            <label class="block text-sm font-medium text-gray-700 mb-1">房间</label>
            <USelect v-model="formState.roomId" :options="roomOptions" placeholder="请选择房间" />
          </div>
          
          <div v-else class="p-3 bg-gray-50 rounded-lg">
            <p><strong>房间:</strong> {{ editingTask.room?.roomNo }}</p>
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">任务类型</label>
            <USelect v-model="formState.taskType" :options="taskTypeOptions" placeholder="请选择任务类型" />
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">保洁员</label>
            <USelect v-model="formState.cleanerId" :options="cleanerOptions" placeholder="请选择保洁员" />
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">优先级</label>
            <USelect v-model="formState.priority" :options="priorityOptions" />
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">备注</label>
            <UTextarea v-model="formState.remark" placeholder="请输入备注信息" rows="2" />
          </div>
        </div>

        <div class="flex justify-end space-x-3 mt-6">
          <UButton variant="ghost" @click="assignModalOpen = false">
            取消
          </UButton>
          <UButton type="submit" :loading="submitting">
            {{ editingTask ? '派发' : '创建' }}
          </UButton>
        </div>
      </form>
    </UModal>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import type { CleaningTask, CleaningTaskStatus, CleaningTaskType, Room, User, PageResult } from '~/types'

const api = useApi()
const authStore = useAuthStore()

const tasks = ref<CleaningTask[]>([])
const rooms = ref<Room[]>([])
const cleaners = ref<User[]>([])
const currentFilter = ref<string>('')
const assignModalOpen = ref(false)
const editingTask = ref<CleaningTask | null>(null)
const submitting = ref(false)

const formState = reactive({
  roomId: 0,
  taskType: 'DAILY' as CleaningTaskType,
  cleanerId: 0,
  priority: 'NORMAL' as 'LOW' | 'NORMAL' | 'HIGH',
  remark: ''
})

const canAssign = computed(() => authStore.hasPermission(['ADMIN', 'MANAGER', 'RECEPTION']))
const canUpdateStatus = computed(() => authStore.hasPermission(['ADMIN', 'MANAGER', 'RECEPTION', 'CLEANER']))

const taskTypeOptions = [
  { label: '退房清洁', value: 'CHECKOUT' },
  { label: '日常清洁', value: 'DAILY' },
  { label: '特殊清洁', value: 'SPECIAL' }
]

const statusFilters = [
  { label: '全部', value: '' },
  { label: '待处理', value: 'PENDING' },
  { label: '进行中', value: 'IN_PROGRESS' },
  { label: '已完成', value: 'COMPLETED' },
  { label: '已取消', value: 'CANCELLED' }
]

const priorityOptions = [
  { label: '低', value: 'LOW' },
  { label: '中', value: 'NORMAL' },
  { label: '高', value: 'HIGH' }
]

const columns = [
  { key: 'taskNo', label: '任务编号' },
  { key: 'room', label: '房间' },
  { key: 'taskType', label: '类型' },
  { key: 'cleaner', label: '保洁员' },
  { key: 'priority', label: '优先级' },
  { key: 'status', label: '状态' },
  { key: 'assignedAt', label: '派发时间' },
  { key: 'remark', label: '备注' },
  { key: 'actions', label: '操作' }
]

const roomOptions = computed(() => 
  rooms.value
    .filter(r => r.status === 'CLEANING' || r.status === 'OCCUPIED')
    .map(r => ({ label: r.roomNo, value: r.id }))
)

const cleanerOptions = computed(() => 
  cleaners.value.map(c => ({ label: c.name, value: c.id }))
)

const filteredTasks = computed(() => {
  if (!currentFilter.value) return tasks.value
  return tasks.value.filter(t => t.status === currentFilter.value)
})

const getPriorityLabel = (priority: string) => {
  const labels: Record<string, string> = {
    LOW: '低',
    NORMAL: '中',
    HIGH: '高'
  }
  return labels[priority] || priority
}

const getPriorityColor = (priority: string) => {
  const colors: Record<string, 'green' | 'yellow' | 'red'> = {
    LOW: 'green',
    NORMAL: 'yellow',
    HIGH: 'red'
  }
  return colors[priority] || 'gray'
}

const getTaskTypeLabel = (type: CleaningTaskType) => {
  const labels: Record<CleaningTaskType, string> = {
    CHECKOUT: '退房清洁',
    DAILY: '日常清洁',
    SPECIAL: '特殊清洁'
  }
  return labels[type] || type
}

const getStatusLabel = (status: CleaningTaskStatus) => {
  const labels: Record<CleaningTaskStatus, string> = {
    PENDING: '待处理',
    IN_PROGRESS: '进行中',
    COMPLETED: '已完成',
    CANCELLED: '已取消'
  }
  const extra: Record<string, string> = { ASSIGNED: '已派发' }
  return labels[status] || extra[status] || status
}

const getStatusClass = (status: CleaningTaskStatus) => {
  const classes: Record<CleaningTaskStatus, string> = {
    PENDING: 'status-pending',
    IN_PROGRESS: 'status-in-progress',
    COMPLETED: 'status-completed',
    CANCELLED: 'status-cancelled'
  }
  const extra: Record<string, string> = { ASSIGNED: 'status-pending' }
  return classes[status] || extra[status] || ''
}

const openAssignModal = (task?: CleaningTask) => {
  if (task) {
    editingTask.value = task
    Object.assign(formState, {
      roomId: task.roomId,
      taskType: task.taskType,
      cleanerId: task.cleanerId || 0,
      priority: task.priority,
      remark: task.remark
    })
  } else {
    editingTask.value = null
    Object.assign(formState, {
      roomId: rooms.value[0]?.id || 0,
      taskType: 'DAILY' as CleaningTaskType,
      cleanerId: cleaners.value[0]?.id || 0,
      priority: 'NORMAL' as const,
      remark: ''
    })
  }
  assignModalOpen.value = true
}

const handleSubmit = async () => {
  if (!editingTask.value && !formState.roomId) {
    alert('请选择房间')
    return
  }
  if (!formState.taskType) {
    alert('请选择任务类型')
    return
  }
  if (!formState.cleanerId) {
    alert('请选择保洁员')
    return
  }
  if (!formState.priority) {
    alert('请选择优先级')
    return
  }
  try {
    submitting.value = true
    if (editingTask.value) {
      await api.put(`/cleaning-tasks/${editingTask.value.id}/assign?cleanerId=${formState.cleanerId}`)
    } else {
      await api.post('/cleaning-tasks', formState)
    }
    assignModalOpen.value = false
    await loadTasks()
  } catch (error: any) {
    console.error('保存失败:', error)
  } finally {
    submitting.value = false
  }
}

const handleStart = async (task: CleaningTask) => {
  try {
    await api.put(`/cleaning-tasks/${task.id}/status?status=IN_PROGRESS`)
    await loadTasks()
  } catch (error: any) {
    console.error('开始任务失败:', error)
  }
}

const handleComplete = async (task: CleaningTask) => {
  try {
    await api.put(`/cleaning-tasks/${task.id}/status?status=COMPLETED`)
    await loadTasks()
  } catch (error: any) {
    console.error('完成任务失败:', error)
  }
}

const loadRooms = async () => {
  try {
    const response = await api.get<Room[]>('/rooms/list')
    rooms.value = response.data || []
  } catch (error: any) {
    console.error('加载房间失败:', error)
    rooms.value = []
  }
}

const loadCleaners = async () => {
  try {
    const response = await api.get<User[]>('/users/role/CLEANER')
    cleaners.value = response.data || []
  } catch (error: any) {
    console.error('加载保洁员失败:', error)
    cleaners.value = []
  }
}

const loadTasks = async () => {
  try {
    const response = await api.get<PageResult<CleaningTask>>('/cleaning-tasks/page', { pageNum: 1, pageSize: 100 })
    tasks.value = response.data.records || []
  } catch (error: any) {
    console.error('加载任务失败:', error)
    tasks.value = []
  }
}

onMounted(async () => {
  await loadRooms()
  await loadCleaners()
  await loadTasks()
})
</script>
