<template>
  <div class="page-container">
    <div class="page-header">
      <h1 class="page-title">预订管理</h1>
      <UButton @click="openModal()">
        新增预订
      </UButton>
    </div>

    <UCard class="table-fixed-actions">
      <UTable :rows="bookings" :columns="columns">
        <template #room-data="{ row }">
          <span>{{ row.room?.roomNo || '-' }}</span>
        </template>
        <template #totalAmount-data="{ row }">
          <span class="font-semibold text-green-600">¥{{ row.totalAmount }}</span>
        </template>
        <template #deposit-data="{ row }">
          <span class="text-blue-600">¥{{ row.deposit }}</span>
        </template>
        <template #status-data="{ row }">
          <UBadge :class="getStatusClass(row.status)">
            {{ getStatusLabel(row.status) }}
          </UBadge>
        </template>
        <template #actions-data="{ row }">
          <div class="flex space-x-2">
            <UButton size="sm" variant="ghost" @click="openModal(row)">
              查看
            </UButton>
            <UButton
              v-if="row.status === 'PENDING'"
              size="sm"
              variant="ghost"
              color="red"
              @click="handleCancel(row)"
            >
              取消
            </UButton>
          </div>
        </template>
      </UTable>
      <div v-if="bookings.length === 0" class="text-center py-8 text-gray-500">
        暂无预订数据
      </div>
    </UCard>

    <UModal v-model="modalOpen" :title="editingBooking ? '预订详情' : '新增预订'">
      <form @submit.prevent="handleSubmit">
        <div class="space-y-4">
          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">客人姓名</label>
            <UInput v-model="formState.guestName" placeholder="请输入客人姓名" :disabled="!!editingBooking" />
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">联系电话</label>
            <UInput v-model="formState.guestPhone" placeholder="请输入联系电话" :disabled="!!editingBooking" />
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">身份证号</label>
            <UInput v-model="formState.guestIdCard" placeholder="请输入身份证号" :disabled="!!editingBooking" />
          </div>

          <div class="grid grid-cols-2 gap-4">
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1">入住日期</label>
              <UInput v-model="formState.checkinDate" type="date" :disabled="!!editingBooking" />
            </div>
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1">退房日期</label>
              <UInput v-model="formState.checkoutDate" type="date" :disabled="!!editingBooking" />
            </div>
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">选择房间</label>
            <USelect v-model="formState.roomId" :options="availableRoomOptions" placeholder="请选择房间" :disabled="!!editingBooking" />
            <p v-if="conflictWarning && !editingBooking" class="text-sm text-red-500 mt-1">
              ⚠️ {{ conflictWarning }}
            </p>
          </div>

          <div class="grid grid-cols-2 gap-4">
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1">房费金额</label>
              <UInput v-model.number="formState.totalAmount" type="number" placeholder="自动计算" :disabled="!!editingBooking || !!selectedRoom" />
            </div>
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1">押金</label>
              <UInput v-model.number="formState.deposit" type="number" placeholder="请输入押金" :disabled="!!editingBooking" />
            </div>
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">备注</label>
            <UTextarea v-model="formState.remark" placeholder="请输入备注信息" rows="2" :disabled="!!editingBooking" />
          </div>

          <div v-if="editingBooking" class="p-4 bg-gray-50 rounded-lg space-y-2">
            <p><strong>预订编号:</strong> {{ editingBooking.bookingNo }}</p>
            <p><strong>状态:</strong> 
              <UBadge :class="getStatusClass(editingBooking.status)">
                {{ getStatusLabel(editingBooking.status) }}
              </UBadge>
            </p>
            <p><strong>创建时间:</strong> {{ formatDate(editingBooking.createdAt) }}</p>
          </div>
        </div>

        <div class="flex justify-end space-x-3 mt-6">
          <UButton variant="ghost" @click="modalOpen = false">
            关闭
          </UButton>
          <UButton v-if="!editingBooking" type="submit" :loading="submitting">
            创建预订
          </UButton>
        </div>
      </form>
    </UModal>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, watch, onMounted } from 'vue'
import dayjs from 'dayjs'
import type { Booking, BookingStatus, Room, RoomType, PageResult } from '~/types'

const api = useApi()

const bookings = ref<Booking[]>([])
const rooms = ref<Room[]>([])
const roomTypes = ref<RoomType[]>([])
const modalOpen = ref(false)
const editingBooking = ref<Booking | null>(null)
const submitting = ref(false)
const conflictWarning = ref('')

const formState = reactive({
  guestName: '',
  guestPhone: '',
  guestIdCard: '',
  checkinDate: '',
  checkoutDate: '',
  roomId: 0,
  totalAmount: 0,
  deposit: 200,
  remark: ''
})

const columns = [
  { key: 'bookingNo', label: '预订编号' },
  { key: 'guestName', label: '客人姓名' },
  { key: 'guestPhone', label: '联系电话' },
  { key: 'checkinDate', label: '入住日期' },
  { key: 'checkoutDate', label: '退房日期' },
  { key: 'room', label: '房间' },
  { key: 'totalAmount', label: '金额' },
  { key: 'deposit', label: '押金' },
  { key: 'status', label: '状态' },
  { key: 'actions', label: '操作' }
]

const availableRoomOptions = computed(() => 
  rooms.value
    .filter(r => r.status === 'AVAILABLE')
    .map(r => ({ 
      label: `${r.roomNo} - ${r.roomType?.name || ''} (¥${r.roomType?.price || 0}/晚)`, 
      value: r.id 
    }))
)

const selectedRoom = computed(() => 
  rooms.value.find(r => r.id === formState.roomId)
)

watch([() => formState.checkinDate, () => formState.checkoutDate, () => formState.roomId], () => {
  calculateAmount()
  checkConflict()
}, { deep: true })

const calculateAmount = () => {
  if (selectedRoom.value && formState.checkinDate && formState.checkoutDate) {
    const checkIn = dayjs(formState.checkinDate)
    const checkOut = dayjs(formState.checkoutDate)
    const nights = checkOut.diff(checkIn, 'day')
    if (nights > 0 && selectedRoom.value.roomType) {
      formState.totalAmount = nights * selectedRoom.value.roomType.price
    }
  }
}

const checkConflict = async () => {
  if (!formState.roomId || !formState.checkinDate || !formState.checkoutDate) {
    conflictWarning.value = ''
    return
  }
  
  try {
    const response = await api.get<boolean>('/bookings/check-conflict', {
      roomId: formState.roomId,
      checkinDate: formState.checkinDate,
      checkoutDate: formState.checkoutDate
    })
    if (response.data) {
      conflictWarning.value = '该房间在所选日期已被预订，请选择其他房间或调整日期'
    } else {
      conflictWarning.value = ''
    }
  } catch (error) {
    conflictWarning.value = ''
  }
}

const getStatusLabel = (status: BookingStatus) => {
  const labels: Record<BookingStatus, string> = {
    PENDING: '待入住',
    CHECKED_IN: '已入住',
    CHECKED_OUT: '已退房',
    CANCELLED: '已取消'
  }
  return labels[status] || status
}

const getStatusClass = (status: BookingStatus) => {
  const classes: Record<BookingStatus, string> = {
    PENDING: 'status-pending',
    CHECKED_IN: 'status-occupied',
    CHECKED_OUT: 'status-completed',
    CANCELLED: 'status-cancelled'
  }
  return classes[status] || ''
}

const formatDate = (date: string) => dayjs(date).format('YYYY-MM-DD HH:mm')

const openModal = (booking?: Booking) => {
  if (booking) {
    editingBooking.value = booking
    Object.assign(formState, {
      guestName: booking.guestName,
      guestPhone: booking.guestPhone,
      guestIdCard: booking.guestIdCard,
      checkinDate: booking.checkinDate,
      checkoutDate: booking.checkoutDate,
      roomId: booking.roomId,
      totalAmount: booking.totalAmount,
      deposit: booking.deposit,
      remark: booking.remark
    })
  } else {
    editingBooking.value = null
    Object.assign(formState, {
      guestName: '',
      guestPhone: '',
      guestIdCard: '',
      checkinDate: dayjs().format('YYYY-MM-DD'),
      checkoutDate: dayjs().add(1, 'day').format('YYYY-MM-DD'),
      roomId: rooms.value.find(r => r.status === 'AVAILABLE')?.id || 0,
      totalAmount: 0,
      deposit: 200,
      remark: ''
    })
    conflictWarning.value = ''
    calculateAmount()
  }
  modalOpen.value = true
}

const handleSubmit = async () => {
  if (!formState.guestName) {
    alert('请输入客人姓名')
    return
  }
  if (!formState.guestPhone) {
    alert('请输入联系电话')
    return
  }
  if (!formState.guestIdCard) {
    alert('请输入身份证号')
    return
  }
  if (!formState.checkinDate) {
    alert('请选择入住日期')
    return
  }
  if (!formState.checkoutDate) {
    alert('请选择退房日期')
    return
  }
  if (!formState.roomId) {
    alert('请选择房间')
    return
  }
  if (!formState.totalAmount || formState.totalAmount <= 0) {
    alert('请输入房费金额')
    return
  }
  if (formState.deposit < 0) {
    alert('押金不能为负数')
    return
  }
  if (conflictWarning.value) {
    alert('该房间存在日期冲突，请调整后再提交')
    return
  }
  try {
    submitting.value = true
    await api.post('/bookings', formState)
    modalOpen.value = false
    await loadBookings()
  } catch (error: any) {
    console.error('创建预订失败:', error)
  } finally {
    submitting.value = false
  }
}

const handleCancel = async (booking: Booking) => {
  if (!confirm(`取消预订"${booking.bookingNo}"吗？`)) return
  try {
    await api.put(`/bookings/${booking.id}/cancel`)
    await loadBookings()
  } catch (error: any) {
    console.error('取消失败:', error)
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

const loadRoomTypes = async () => {
  try {
    const response = await api.get<RoomType[]>('/room-types/list')
    roomTypes.value = response.data || []
    rooms.value = rooms.value.map(r => ({
      ...r,
      roomType: roomTypes.value.find(rt => rt.id === r.roomTypeId)
    }))
  } catch (error: any) {
    console.error('加载房型失败:', error)
  }
}

const loadBookings = async () => {
  try {
    const response = await api.get<PageResult<Booking>>('/bookings/page', { pageNum: 1, pageSize: 100 })
    bookings.value = response.data.records || []
  } catch (error: any) {
    console.error('加载预订失败:', error)
    bookings.value = []
  }
}

onMounted(async () => {
  await loadRooms()
  await loadRoomTypes()
  await loadBookings()
})
</script>
