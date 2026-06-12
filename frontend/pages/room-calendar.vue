<template>
  <div class="page-container room-calendar-page">
    <div class="page-header">
      <h1 class="page-title">房态日历</h1>
      <div class="calendar-controls">
        <div class="date-nav">
          <UButton size="sm" variant="ghost" @click="prevWeek">
            ← 上一周
          </UButton>
          <span class="current-date-label">{{ currentMonthLabel }}</span>
          <UButton size="sm" variant="ghost" @click="nextWeek">
            下一周 →
          </UButton>
          <UButton size="sm" variant="outline" @click="goToToday">
            今天
          </UButton>
        </div>
        <div class="view-legend">
          <div class="legend-item">
            <span class="legend-color legend-available"></span>
            <span>空房</span>
          </div>
          <div class="legend-item">
            <span class="legend-color legend-occupied"></span>
            <span>已入住</span>
          </div>
          <div class="legend-item">
            <span class="legend-color legend-pending"></span>
            <span>已预订</span>
          </div>
          <div class="legend-item">
            <span class="legend-color legend-cleaning"></span>
            <span>清洁中</span>
          </div>
          <div class="legend-item">
            <span class="legend-color legend-maintenance"></span>
            <span>维修中</span>
          </div>
        </div>
      </div>
    </div>

    <UCard class="calendar-card">
      <div class="calendar-container">
        <div class="calendar-sidebar">
          <div class="calendar-sidebar-header">
            房间
          </div>
          <div class="calendar-sidebar-body">
            <div
              v-for="room in rooms"
              :key="room.id"
              class="room-row-header"
            >
              <div class="room-info">
                <span class="room-no">{{ room.roomNo }}</span>
                <span class="room-type">{{ room.roomType?.name || '-' }}</span>
              </div>
              <span :class="['room-status-dot', `status-${room.status.toLowerCase()}`]"></span>
            </div>
          </div>
        </div>

        <div class="calendar-grid-wrapper" ref="gridWrapperRef">
          <div class="calendar-header-row">
            <div
              v-for="date in dateRange"
              :key="date.format('YYYY-MM-DD')"
              :class="['calendar-header-cell', { 'is-today': date.isSame(dayjs(), 'day'), 'is-weekend': isWeekend(date) }]"
            >
              <div class="date-weekday">{{ weekdayLabels[date.day()] }}</div>
              <div class="date-number">{{ date.format('MM/DD') }}</div>
            </div>
          </div>

          <div class="calendar-body">
            <div
              v-for="room in rooms"
              :key="room.id"
              class="calendar-row"
            >
              <div
                v-for="date in dateRange"
                :key="date.format('YYYY-MM-DD')"
                :class="['calendar-cell', { 'is-today': date.isSame(dayjs(), 'day'), 'is-weekend': isWeekend(date), 'is-past': date.isBefore(dayjs(), 'day'), 'is-unavailable': room.status === 'MAINTENANCE' || room.status === 'CLEANING', 'is-maintenance': room.status === 'MAINTENANCE', 'is-cleaning': room.status === 'CLEANING' }]"
                @click="handleCellClick(room, date)"
                @dragover.prevent="handleDragOver($event, room, date)"
                @drop="handleDrop($event, room, date)"
                @dragleave="handleDragLeave($event)"
                :data-room-id="room.id"
                :data-date="date.format('YYYY-MM-DD')"
              >
                <div class="cell-room-status" v-if="getCellRoomStatus(room, date)">
                  {{ getCellRoomStatus(room, date) }}
                </div>
              </div>
            </div>

            <div class="booking-layer">
              <div
                v-for="booking in visibleBookings"
                :key="booking.id"
                :class="['booking-block', `booking-status-${booking.status.toLowerCase()}`, { 'is-dragging': dragState.bookingId === booking.id, 'is-checked-out': booking.status === 'CHECKED_OUT' }]"
                :style="getBookingStyle(booking)"
                :draggable="booking.status === 'PENDING'"
                @dragstart="handleDragStart($event, booking)"
                @dragend="handleDragEnd($event)"
                @click.stop="handleBookingClick(booking)"
              >
                <div class="booking-guest">{{ booking.guestName }}</div>
                <div class="booking-info" v-if="booking.status !== 'CHECKED_OUT'">
                  {{ booking.room?.roomNo }} · {{ booking.days }}晚
                </div>
                <div v-if="booking.status === 'CHECKED_OUT'" class="booking-rebook" @click.stop="handleRebookFromHistory(booking)">
                  重新预订
                </div>
              </div>
            </div>

            <div
              v-if="dragState.isDragging && dragState.preview"
              class="booking-block booking-preview"
              :style="dragState.preview.style"
            >
              <div class="booking-guest">{{ dragState.preview.guestName }}</div>
              <div class="booking-info">拖动中...</div>
            </div>
          </div>
        </div>
      </div>
    </UCard>

    <UModal v-model="bookingModalOpen" :title="modalTitle">
      <form @submit.prevent="handleBookingSubmit" v-if="selectedBooking || isCreating">
        <div class="space-y-4">
          <div v-if="selectedBooking">
            <label class="block text-sm font-medium text-gray-700 mb-1">预订编号</label>
            <UInput v-model="formState.bookingNo" disabled />
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">客人姓名</label>
            <UInput v-model="formState.guestName" placeholder="请输入客人姓名" :disabled="!isCreating" />
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">联系电话</label>
            <UInput v-model="formState.guestPhone" placeholder="请输入联系电话" :disabled="!isCreating" />
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">身份证号</label>
            <UInput v-model="formState.guestIdCard" placeholder="请输入身份证号" :disabled="!isCreating" />
          </div>

          <div class="grid grid-cols-2 gap-4">
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1">入住日期</label>
              <UInput v-model="formState.checkinDate" type="date" @change="calculateAmount" />
            </div>
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1">退房日期</label>
              <UInput v-model="formState.checkoutDate" type="date" @change="calculateAmount" />
            </div>
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">选择房间</label>
            <USelect v-model="formState.roomId" :options="roomOptions" placeholder="请选择房间" :disabled="!isCreating" />
            <p v-if="conflictWarning" class="text-sm text-red-500 mt-1">
              ⚠️ {{ conflictWarning }}
            </p>
          </div>

          <div class="grid grid-cols-2 gap-4">
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1">房费金额</label>
              <UInput v-model.number="formState.totalAmount" type="number" placeholder="自动计算" :disabled="!isCreating" />
            </div>
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1">押金</label>
              <UInput v-model.number="formState.deposit" type="number" placeholder="请输入押金" :disabled="!isCreating" />
            </div>
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">状态</label>
            <UBadge :class="getStatusClass(formState.status)">
              {{ getStatusLabel(formState.status) }}
            </UBadge>
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">备注</label>
            <UTextarea v-model="formState.remark" placeholder="请输入备注信息" rows="2" :disabled="!isCreating" />
          </div>
        </div>

        <div class="flex justify-end space-x-3 mt-6">
          <UButton variant="ghost" @click="bookingModalOpen = false">
            关闭
          </UButton>
          <UButton v-if="isCreating" type="submit" :loading="submitting">
            创建预订
          </UButton>
          <UButton v-if="selectedBooking && selectedBooking.status === 'CHECKED_OUT'" color="green" @click="handleRebookFromDetail">
            重新预订
          </UButton>
          <UButton v-if="selectedBooking && selectedBooking.status === 'PENDING'" color="red" variant="ghost" @click="handleCancelBooking">
            取消预订
          </UButton>
        </div>
      </form>
    </UModal>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, watch, nextTick } from 'vue'
import dayjs from 'dayjs'
import type { Booking, BookingStatus, Room, RoomType } from '~/types'

const api = useApi()

const rooms = ref<Room[]>([])
const roomTypes = ref<RoomType[]>([])
const bookings = ref<Booking[]>([])
const gridWrapperRef = ref<HTMLElement | null>(null)

const currentDate = ref(dayjs())
const bookingModalOpen = ref(false)
const selectedBooking = ref<Booking | null>(null)
const isCreating = ref(false)
const submitting = ref(false)
const conflictWarning = ref('')

const weekdayLabels = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']

const CELL_WIDTH = 120
const CELL_HEIGHT = 60
const ROOM_HEADER_WIDTH = 160

const formState = reactive({
  bookingNo: '',
  guestName: '',
  guestPhone: '',
  guestIdCard: '',
  checkinDate: '',
  checkoutDate: '',
  roomId: 0,
  totalAmount: 0,
  deposit: 200,
  status: 'PENDING' as BookingStatus,
  remark: ''
})

const dragState = reactive({
  isDragging: false,
  bookingId: null as number | null,
  booking: null as Booking | null,
  startDate: '',
  startRoomId: 0,
  preview: null as { style: Record<string, string>, guestName: string } | null
})

const currentMonthLabel = computed(() => {
  const start = dateRange.value[0]
  const end = dateRange.value[dateRange.value.length - 1]
  if (start.month() === end.month()) {
    return start.format('YYYY年M月')
  }
  return `${start.format('YYYY年M月')} - ${end.format('M月')}`
})

const dateRange = computed(() => {
  const startOfWeek = currentDate.value.startOf('week')
  const dates = []
  for (let i = 0; i < 14; i++) {
    dates.push(startOfWeek.add(i, 'day'))
  }
  return dates
})

const visibleBookings = computed(() => {
  return bookings.value.filter(b => {
    if (b.status === 'CANCELLED') return false
    const checkin = dayjs(b.checkinDate)
    const checkout = dayjs(b.checkoutDate)
    const rangeStart = dateRange.value[0]
    const rangeEnd = dateRange.value[dateRange.value.length - 1].add(1, 'day')
    return checkin.isBefore(rangeEnd) && checkout.isAfter(rangeStart)
  })
})

const roomOptions = computed(() => 
  rooms.value
    .filter(r => r.status === 'AVAILABLE')
    .map(r => ({ 
      label: `${r.roomNo} - ${r.roomType?.name || ''} (¥${r.roomType?.price || 0}/晚)`, 
      value: r.id 
    }))
)

const modalTitle = computed(() => {
  if (isCreating.value) return '新建预订'
  if (selectedBooking.value) return '预订详情'
  return '预订信息'
})

const isWeekend = (date: dayjs.Dayjs) => {
  const day = date.day()
  return day === 0 || day === 6
}

const prevWeek = () => {
  currentDate.value = currentDate.value.subtract(7, 'day')
}

const nextWeek = () => {
  currentDate.value = currentDate.value.add(7, 'day')
}

const goToToday = () => {
  currentDate.value = dayjs()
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

const getBookingStyle = (booking: Booking) => {
  const room = rooms.value.find(r => r.id === booking.roomId)
  if (!room) return { display: 'none' }

  const roomIndex = rooms.value.findIndex(r => r.id === booking.roomId)
  const checkinDate = dayjs(booking.checkinDate)
  const checkoutDate = dayjs(booking.checkoutDate)
  
  const rangeStart = dateRange.value[0]
  const startDiff = checkinDate.diff(rangeStart, 'day')
  const daysSpan = checkoutDate.diff(checkinDate, 'day')
  
  const left = Math.max(0, startDiff) * CELL_WIDTH
  const width = Math.min(daysSpan, dateRange.value.length - Math.max(0, startDiff)) * CELL_WIDTH
  const top = roomIndex * CELL_HEIGHT
  
  const isCheckedOut = booking.status === 'CHECKED_OUT'
  
  if (isCheckedOut) {
    return {
      left: `${left + 4}px`,
      top: `${top + 2}px`,
      width: `${Math.min(width - 8, 100)}px`,
      height: '20px',
      zIndex: '1'
    }
  }

  return {
    left: `${left + 2}px`,
    top: `${top + 3}px`,
    width: `${width - 4}px`,
    height: `${CELL_HEIGHT - 6}px`
  }
}

const getCellRoomStatus = (room: Room, date: dayjs.Dayjs) => {
  if (room.status === 'MAINTENANCE') return '维修'
  if (room.status === 'CLEANING') return '清洁'
  return null
}

const handleCellClick = (room: Room, date: dayjs.Dayjs) => {
  if (dragState.isDragging) return
  
  if (room.status === 'MAINTENANCE') {
    alert(`房间 ${room.roomNo} 处于维修状态，无法预订`)
    return
  }
  if (room.status === 'CLEANING') {
    alert(`房间 ${room.roomNo} 处于清洁状态，暂时无法预订`)
    return
  }
  
  isCreating.value = true
  selectedBooking.value = null
  
  Object.assign(formState, {
    guestName: '',
    guestPhone: '',
    guestIdCard: '',
    checkinDate: date.format('YYYY-MM-DD'),
    checkoutDate: date.add(1, 'day').format('YYYY-MM-DD'),
    roomId: room.id,
    totalAmount: 0,
    deposit: 200,
    status: 'PENDING',
    remark: ''
  })
  
  conflictWarning.value = ''
  calculateAmount()
  bookingModalOpen.value = true
}

const handleBookingClick = (booking: Booking) => {
  if (booking.status === 'CHECKED_OUT') {
    handleRebookFromHistory(booking)
    return
  }
  
  isCreating.value = false
  selectedBooking.value = booking
  
  Object.assign(formState, {
    bookingNo: booking.bookingNo,
    guestName: booking.guestName,
    guestPhone: booking.guestPhone,
    guestIdCard: booking.guestIdCard,
    checkinDate: booking.checkinDate,
    checkoutDate: booking.checkoutDate,
    roomId: booking.roomId,
    totalAmount: booking.totalAmount,
    deposit: booking.deposit,
    status: booking.status,
    remark: booking.remark
  })
  
  bookingModalOpen.value = true
}

const calculateAmount = () => {
  const room = rooms.value.find(r => r.id === formState.roomId)
  if (room && formState.checkinDate && formState.checkoutDate) {
    const checkIn = dayjs(formState.checkinDate)
    const checkOut = dayjs(formState.checkoutDate)
    const nights = checkOut.diff(checkIn, 'day')
    if (nights > 0 && room.roomType) {
      formState.totalAmount = nights * room.roomType.price
    }
  }
}

const checkConflict = async () => {
  if (!formState.roomId || !formState.checkinDate || !formState.checkoutDate) {
    conflictWarning.value = ''
    return
  }
  
  const checkIn = dayjs(formState.checkinDate)
  const checkOut = dayjs(formState.checkoutDate)
  
  const localConflict = bookings.value.find(b => {
    if (b.status === 'CANCELLED' || b.status === 'CHECKED_OUT') return false
    if (b.roomId !== formState.roomId) return false
    const bCheckin = dayjs(b.checkinDate)
    const bCheckout = dayjs(b.checkoutDate)
    return checkIn.isBefore(bCheckout) && checkOut.isAfter(bCheckin)
  })
  
  if (localConflict) {
    conflictWarning.value = `该房间在所选日期与预订"${localConflict.bookingNo}"冲突，请选择其他房间或调整日期`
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

const handleBookingSubmit = async () => {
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
  
  const selectedRoom = rooms.value.find(r => r.id === formState.roomId)
  if (!selectedRoom) {
    alert('请选择有效的房间')
    return
  }
  if (selectedRoom.status === 'MAINTENANCE') {
    alert(`房间 ${selectedRoom.roomNo} 处于维修状态，无法预订`)
    return
  }
  if (selectedRoom.status === 'CLEANING') {
    alert(`房间 ${selectedRoom.roomNo} 处于清洁状态，暂时无法预订`)
    return
  }
  
  const checkIn = dayjs(formState.checkinDate)
  const checkOut = dayjs(formState.checkoutDate)
  const localConflict = bookings.value.find(b => {
    if (b.status === 'CANCELLED' || b.status === 'CHECKED_OUT') return false
    if (b.roomId !== formState.roomId) return false
    const bCheckin = dayjs(b.checkinDate)
    const bCheckout = dayjs(b.checkoutDate)
    return checkIn.isBefore(bCheckout) && checkOut.isAfter(bCheckin)
  })
  
  if (localConflict) {
    alert(`该房间在所选日期与预订"${localConflict.bookingNo}"冲突，请调整后再提交`)
    return
  }
  
  try {
    submitting.value = true
    await api.post('/bookings', formState)
    bookingModalOpen.value = false
    await loadBookings()
  } catch (error: any) {
    console.error('创建预订失败:', error)
    alert(error.message || '创建预订失败')
  } finally {
    submitting.value = false
  }
}

const handleCancelBooking = async () => {
  if (!selectedBooking.value) return
  if (!confirm(`取消预订"${selectedBooking.value.bookingNo}"吗？`)) return
  try {
    await api.put(`/bookings/${selectedBooking.value.id}/cancel`)
    bookingModalOpen.value = false
    await loadBookings()
  } catch (error: any) {
    console.error('取消失败:', error)
  }
}

const handleRebookFromHistory = (booking: Booking) => {
  isCreating.value = true
  selectedBooking.value = null
  
  const today = dayjs()
  const startDate = today.isBefore(dayjs(booking.checkoutDate)) ? dayjs(booking.checkoutDate) : today
  
  Object.assign(formState, {
    guestName: booking.guestName,
    guestPhone: booking.guestPhone,
    guestIdCard: booking.guestIdCard,
    checkinDate: startDate.format('YYYY-MM-DD'),
    checkoutDate: startDate.add(booking.days, 'day').format('YYYY-MM-DD'),
    roomId: booking.roomId,
    totalAmount: 0,
    deposit: booking.deposit,
    status: 'PENDING',
    remark: ''
  })
  
  conflictWarning.value = ''
  calculateAmount()
  bookingModalOpen.value = true
}

const handleRebookFromDetail = () => {
  if (!selectedBooking.value) return
  const booking = selectedBooking.value
  
  isCreating.value = true
  selectedBooking.value = null
  
  const today = dayjs()
  const startDate = today.isBefore(dayjs(booking.checkoutDate)) ? dayjs(booking.checkoutDate) : today
  
  Object.assign(formState, {
    guestName: booking.guestName,
    guestPhone: booking.guestPhone,
    guestIdCard: booking.guestIdCard,
    checkinDate: startDate.format('YYYY-MM-DD'),
    checkoutDate: startDate.add(booking.days, 'day').format('YYYY-MM-DD'),
    roomId: booking.roomId,
    totalAmount: 0,
    deposit: booking.deposit,
    status: 'PENDING',
    remark: ''
  })
  
  conflictWarning.value = ''
  calculateAmount()
}

const handleDragStart = (event: DragEvent, booking: Booking) => {
  if (booking.status !== 'PENDING') {
    event.preventDefault()
    return
  }
  
  dragState.isDragging = true
  dragState.bookingId = booking.id
  dragState.booking = booking
  dragState.startDate = booking.checkinDate
  dragState.startRoomId = booking.roomId
  
  if (event.dataTransfer) {
    event.dataTransfer.effectAllowed = 'move'
    event.dataTransfer.setData('text/plain', String(booking.id))
  }
}

const handleDragEnd = () => {
  dragState.isDragging = false
  dragState.bookingId = null
  dragState.booking = null
  dragState.preview = null
  
  document.querySelectorAll('.calendar-cell').forEach(cell => {
    cell.classList.remove('drag-over')
  })
}

const handleDragOver = (event: DragEvent, room: Room, date: dayjs.Dayjs) => {
  if (!dragState.isDragging || !dragState.booking) return
  
  const cell = event.currentTarget as HTMLElement
  cell.classList.add('drag-over')
  
  const booking = dragState.booking
  const days = booking.days
  const roomIndex = rooms.value.findIndex(r => r.id === room.id)
  const rangeStart = dateRange.value[0]
  const startDiff = date.diff(rangeStart, 'day')
  const left = Math.max(0, startDiff) * CELL_WIDTH
  const width = Math.min(days, dateRange.value.length - Math.max(0, startDiff)) * CELL_WIDTH
  const top = roomIndex * CELL_HEIGHT
  
  dragState.preview = {
    guestName: booking.guestName,
    style: {
      left: `${left}px`,
      top: `${top}px`,
      width: `${width - 4}px`,
      height: `${CELL_HEIGHT - 6}px`
    }
  }
}

const handleDragLeave = (event: DragEvent) => {
  const cell = event.currentTarget as HTMLElement
  cell.classList.remove('drag-over')
}

const handleDrop = async (event: DragEvent, room: Room, date: dayjs.Dayjs) => {
  event.preventDefault()
  
  if (!dragState.isDragging || !dragState.booking) return
  
  const booking = dragState.booking
  const newCheckinDate = date.format('YYYY-MM-DD')
  const newCheckoutDate = date.add(booking.days, 'day').format('YYYY-MM-DD')
  
  if (room.id === booking.roomId && newCheckinDate === booking.checkinDate) {
    handleDragEnd()
    return
  }
  
  try {
    const response = await api.get<boolean>('/bookings/check-conflict', {
      roomId: room.id,
      checkinDate: newCheckinDate,
      checkoutDate: newCheckoutDate,
      excludeBookingId: booking.id
    })
    
    if (response.data) {
      alert('该房间在所选日期已被预订，无法改期')
      handleDragEnd()
      return
    }
    
    const updateData = {
      id: booking.id,
      roomId: room.id,
      checkinDate: newCheckinDate,
      checkoutDate: newCheckoutDate
    }
    
    await api.put('/bookings', updateData)
    await loadBookings()
  } catch (error: any) {
    console.error('改期失败:', error)
    alert(error.message || '改期失败')
  } finally {
    handleDragEnd()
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
    const startDate = dateRange.value[0].format('YYYY-MM-DD')
    const endDate = dateRange.value[dateRange.value.length - 1].add(1, 'day').format('YYYY-MM-DD')
    const response = await api.get<Booking[]>('/bookings/date-range', { startDate, endDate })
    bookings.value = response.data || []
  } catch (error: any) {
    console.error('加载预订失败:', error)
    bookings.value = []
  }
}

watch(() => currentDate.value, () => {
  loadBookings()
}, { deep: true })

watch([() => formState.roomId, () => formState.checkinDate, () => formState.checkoutDate], () => {
  if (isCreating.value) {
    checkConflict()
  }
})

onMounted(async () => {
  await loadRooms()
  await loadRoomTypes()
  await loadBookings()
})
</script>
