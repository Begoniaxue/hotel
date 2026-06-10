<template>
  <div class="page-container">
    <div class="page-header">
      <h1 class="page-title">房间管理</h1>
      <div class="flex space-x-2">
        <USelect v-model="filterStatus" :options="statusFilterOptions" placeholder="筛选状态" />
        <UButton @click="openModal()">
          新增房间
        </UButton>
      </div>
    </div>

    <div class="grid-cards">
      <UCard
        v-for="room in filteredRooms"
        :key="room.id"
        class="room-card"
        :class="{
          'border-l-4 border-green-500': room.status === 'AVAILABLE',
          'border-l-4 border-red-500': room.status === 'OCCUPIED',
          'border-l-4 border-yellow-500': room.status === 'CLEANING',
          'border-l-4 border-blue-500': room.status === 'MAINTENANCE'
        }"
      >
        <div class="flex justify-between items-start mb-3">
          <div>
            <h3 class="text-xl font-bold">{{ room.roomNo }}</h3>
            <p class="text-sm text-gray-500">{{ room.roomType?.name || '未设置' }}</p>
          </div>
          <UBadge :class="getStatusClass(room.status)">
            {{ getStatusLabel(room.status) }}
          </UBadge>
        </div>
        <div class="space-y-1 text-sm text-gray-600 mb-3">
          <p>楼层: {{ room.floor }}楼</p>
          <p v-if="room.remark">备注: {{ room.remark }}</p>
        </div>
        <div class="flex space-x-2">
          <UButton size="sm" variant="ghost" @click="openModal(room)">
            编辑
          </UButton>
          <UButton size="sm" variant="ghost" @click="openStatusModal(room)">
            状态
          </UButton>
        </div>
      </UCard>
    </div>

    <div v-if="filteredRooms.length === 0" class="text-center py-16 text-gray-500">
      暂无房间数据
    </div>

    <UModal v-model="modalOpen" :title="editingRoom ? '编辑房间' : '新增房间'">
      <form @submit.prevent="handleSubmit">
        <div class="space-y-4">
          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">房间号</label>
            <UInput v-model="formState.roomNo" placeholder="如: 101" />
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">楼层</label>
            <UInput v-model.number="formState.floor" type="number" placeholder="请输入楼层" />
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">房型</label>
            <USelect v-model="formState.roomTypeId" :options="roomTypeOptions" placeholder="请选择房型" />
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">状态</label>
            <USelect v-model="formState.status" :options="statusOptions" />
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">备注</label>
            <UTextarea v-model="formState.remark" placeholder="请输入备注信息" rows="2" />
          </div>
        </div>

        <div class="flex justify-end space-x-3 mt-6">
          <UButton variant="ghost" @click="modalOpen = false">
            取消
          </UButton>
          <UButton type="submit" :loading="submitting">
            {{ editingRoom ? '保存' : '创建' }}
          </UButton>
        </div>
      </form>
    </UModal>

    <UModal v-model="statusModalOpen" title="修改房间状态">
      <div class="space-y-4">
        <p class="text-gray-600">
          房间 <strong>{{ statusRoom?.roomNo }}</strong> 当前状态: 
          <UBadge :class="getStatusClass(statusRoom?.status || 'AVAILABLE')" class="ml-2">
            {{ getStatusLabel(statusRoom?.status || 'AVAILABLE') }}
          </UBadge>
        </p>
        <div class="grid grid-cols-2 gap-3">
          <UButton
            v-for="status in ['AVAILABLE', 'OCCUPIED', 'CLEANING', 'MAINTENANCE']"
            :key="status"
            :variant="newStatus === status ? 'solid' : 'outline'"
            @click="newStatus = status as RoomStatus"
          >
            {{ getStatusLabel(status as RoomStatus) }}
          </UButton>
        </div>
        <div class="flex justify-end space-x-3 mt-4">
          <UButton variant="ghost" @click="statusModalOpen = false">
            取消
          </UButton>
          <UButton @click="handleStatusUpdate" :loading="updatingStatus">
            确认修改
          </UButton>
        </div>
      </div>
    </UModal>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import type { Room, RoomStatus, RoomType, PageResult } from '~/types'

const api = useApi()

const rooms = ref<Room[]>([])
const roomTypes = ref<RoomType[]>([])
const filterStatus = ref<string>('')
const modalOpen = ref(false)
const statusModalOpen = ref(false)
const editingRoom = ref<Room | null>(null)
const statusRoom = ref<Room | null>(null)
const newStatus = ref<RoomStatus>('AVAILABLE')
const submitting = ref(false)
const updatingStatus = ref(false)

const formState = reactive({
  roomNo: '',
  floor: 1,
  roomTypeId: 0,
  status: 'AVAILABLE' as RoomStatus,
  remark: ''
})

const statusOptions = [
  { label: '空闲', value: 'AVAILABLE' },
  { label: '入住', value: 'OCCUPIED' },
  { label: '打扫', value: 'CLEANING' },
  { label: '维修', value: 'MAINTENANCE' }
]

const statusFilterOptions = [
  { label: '全部', value: '' },
  ...statusOptions
]

const roomTypeOptions = computed(() => 
  roomTypes.value.map(rt => ({ label: rt.name, value: rt.id }))
)

const filteredRooms = computed(() => {
  if (!filterStatus.value) return rooms.value
  return rooms.value.filter(r => r.status === filterStatus.value)
})

const getStatusLabel = (status: RoomStatus) => {
  const labels: Record<RoomStatus, string> = {
    AVAILABLE: '空闲',
    OCCUPIED: '入住',
    CLEANING: '打扫',
    MAINTENANCE: '维修'
  }
  return labels[status] || status
}

const getStatusClass = (status: RoomStatus) => {
  const classes: Record<RoomStatus, string> = {
    AVAILABLE: 'status-available',
    OCCUPIED: 'status-occupied',
    CLEANING: 'status-cleaning',
    MAINTENANCE: 'status-maintenance'
  }
  return classes[status] || ''
}

const openModal = (room?: Room) => {
  if (room) {
    editingRoom.value = room
    Object.assign(formState, {
      roomNo: room.roomNo,
      floor: room.floor,
      roomTypeId: room.roomTypeId,
      status: room.status,
      remark: room.remark
    })
  } else {
    editingRoom.value = null
    Object.assign(formState, {
      roomNo: '',
      floor: 1,
      roomTypeId: roomTypes.value[0]?.id || 0,
      status: 'AVAILABLE' as RoomStatus,
      remark: ''
    })
  }
  modalOpen.value = true
}

const openStatusModal = (room: Room) => {
  statusRoom.value = room
  newStatus.value = room.status
  statusModalOpen.value = true
}

const handleSubmit = async () => {
  if (!formState.roomNo.trim()) {
    alert('请输入房间号')
    return
  }
  if (!formState.floor || formState.floor < 1) {
    alert('请输入楼层，楼层至少为1')
    return
  }
  if (!formState.roomTypeId || formState.roomTypeId === 0) {
    alert('请选择房型')
    return
  }
  if (!formState.status) {
    alert('请选择状态')
    return
  }
  try {
    submitting.value = true
    if (editingRoom.value) {
      await api.put('/rooms', { id: editingRoom.value.id, ...formState })
    } else {
      await api.post('/rooms', formState)
    }
    modalOpen.value = false
    await loadRooms()
  } catch (error: any) {
    console.error('保存失败:', error)
  } finally {
    submitting.value = false
  }
}

const handleStatusUpdate = async () => {
  if (!statusRoom.value) return
  try {
    updatingStatus.value = true
    await api.put(`/rooms/${statusRoom.value.id}/status?status=${newStatus.value}`)
    statusModalOpen.value = false
    await loadRooms()
  } catch (error: any) {
    console.error('状态更新失败:', error)
  } finally {
    updatingStatus.value = false
  }
}

const loadRoomTypes = async () => {
  try {
    const response = await api.get<RoomType[]>('/room-types/list')
    roomTypes.value = response.data || []
  } catch (error: any) {
    console.error('加载房型失败:', error)
    roomTypes.value = []
  }
}

const loadRooms = async () => {
  try {
    const response = await api.get<PageResult<Room>>('/rooms/page', { pageNum: 1, pageSize: 100 })
    rooms.value = response.data.records || []
  } catch (error: any) {
    console.error('加载房间失败:', error)
    rooms.value = []
  }
}

onMounted(async () => {
  await loadRoomTypes()
  await loadRooms()
})
</script>
