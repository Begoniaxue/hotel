<template>
  <div class="page-container">
    <div class="page-header">
      <h1 class="page-title">入住登记</h1>
    </div>

    <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
      <UCard>
        <template #header>
          <h3 class="font-semibold">待入住预订</h3>
        </template>
        <div class="space-y-3">
          <div
            v-for="booking in pendingBookings"
            :key="booking.id"
            class="p-4 border rounded-lg hover:bg-gray-50 cursor-pointer transition"
            @click="selectBooking(booking)"
            :class="{ 'border-primary-500 bg-primary-50': selectedBooking?.id === booking.id }"
          >
            <div class="flex justify-between items-start">
              <div>
                <h4 class="font-semibold">{{ booking.bookingNo }}</h4>
                <p class="text-sm text-gray-600">{{ booking.guestName }} - {{ booking.guestPhone }}</p>
                <p class="text-sm text-gray-500 mt-1">
                  {{ booking.checkinDate }} 至 {{ booking.checkoutDate }}
                </p>
              </div>
              <div class="text-right">
                <UBadge class="status-pending">待入住</UBadge>
                <p class="text-sm font-semibold text-green-600 mt-1">¥{{ booking.totalAmount }}</p>
                <p class="text-xs text-gray-500">房间: {{ booking.room?.roomNo || '-' }}</p>
              </div>
            </div>
          </div>
          <div v-if="pendingBookings.length === 0" class="text-center py-8 text-gray-500">
            暂无待入住预订
          </div>
        </div>
      </UCard>

      <UCard v-if="selectedBooking">
        <template #header>
          <h3 class="font-semibold">入住登记</h3>
        </template>
        <div class="space-y-4">
          <div class="p-4 bg-gray-50 rounded-lg space-y-2">
            <p><strong>预订编号:</strong> {{ selectedBooking.bookingNo }}</p>
            <p><strong>客人姓名:</strong> {{ selectedBooking.guestName }}</p>
            <p><strong>联系电话:</strong> {{ selectedBooking.guestPhone }}</p>
            <p><strong>房间:</strong> {{ selectedBooking.room?.roomNo }}</p>
            <p><strong>入住日期:</strong> {{ selectedBooking.checkinDate }}</p>
            <p><strong>退房日期:</strong> {{ selectedBooking.checkoutDate }}</p>
            <p><strong>房费:</strong> ¥{{ selectedBooking.totalAmount }}</p>
            <p><strong>押金:</strong> ¥{{ selectedBooking.deposit }}</p>
          </div>

          <form @submit.prevent="handleCheckin">
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1">身份证号</label>
              <UInput v-model="formState.guestIdCard" placeholder="请输入身份证号" />
            </div>

            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1">续住天数</label>
              <UInput v-model.number="formState.extraDays" type="number" placeholder="0" min="0" />
              <p v-if="formState.extraDays > 0" class="text-sm text-gray-500 mt-1">
                增加费用: ¥{{ extraAmount }} (¥{{ pricePerDay }}/天 × {{ formState.extraDays }}天)
              </p>
            </div>

            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1">备注</label>
              <UTextarea v-model="formState.remark" placeholder="请输入备注信息" rows="2" />
            </div>

            <div v-if="formState.extraDays > 0" class="p-3 bg-blue-50 rounded-lg">
              <p class="text-sm">
                <strong>新退房日期:</strong> {{ newCheckoutDate }}
              </p>
              <p class="text-sm font-semibold text-green-600">
                <strong>总金额:</strong> ¥{{ totalAmount }}
              </p>
            </div>

            <div class="flex justify-end space-x-3 pt-4">
              <UButton variant="ghost" @click="selectedBooking = null">
                取消
              </UButton>
              <UButton type="submit" :loading="submitting">
                确认入住
              </UButton>
            </div>
          </form>
        </div>
      </UCard>

      <UCard v-else>
        <div class="flex flex-col items-center justify-center py-16 text-gray-500">
          <p class="text-4xl mb-4">👈</p>
          <p>请从左侧选择要办理入住的预订</p>
        </div>
      </UCard>
    </div>

    <UCard class="mt-6 table-fixed-actions">
      <template #header>
        <h3 class="font-semibold">续住管理</h3>
      </template>
      <UTable :rows="checkedInList" :columns="checkinColumns">
        <template #roomNo-data="{ row }">
          <span>{{ row.room?.roomNo || row.roomNo || '-' }}</span>
        </template>
        <template #status-data="{ row }">
          <UBadge class="status-occupied">已入住</UBadge>
        </template>
        <template #actions-data="{ row }">
          <UButton size="sm" variant="ghost" @click="openExtendModal(row)">
            续住
          </UButton>
        </template>
      </UTable>
      <div v-if="checkedInList.length === 0" class="text-center py-8 text-gray-500">
        暂无已入住记录
      </div>
    </UCard>

    <UModal v-model="extendModalOpen" title="续住登记">
      <form @submit.prevent="handleExtend">
        <div class="space-y-4" v-if="extendCheckin">
          <div class="p-4 bg-gray-50 rounded-lg space-y-2">
            <p><strong>房间:</strong> {{ extendCheckin.room?.roomNo }}</p>
            <p><strong>客人姓名:</strong> {{ extendCheckin.guestName }}</p>
            <p><strong>当前预计退房:</strong> {{ extendCheckin.expectedCheckout }}</p>
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">续住天数</label>
            <UInput v-model.number="extendFormState.days" type="number" placeholder="请输入续住天数" min="1" />
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">备注</label>
            <UTextarea v-model="extendFormState.remark" placeholder="请输入备注信息" rows="2" />
          </div>
        </div>

        <div class="flex justify-end space-x-3 mt-6">
          <UButton variant="ghost" @click="extendModalOpen = false">
            取消
          </UButton>
          <UButton type="submit" :loading="extending">
            确认续住
          </UButton>
        </div>
      </form>
    </UModal>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import dayjs from 'dayjs'
import type { Booking, Checkin, PageResult } from '~/types'

const api = useApi()

const pendingBookings = ref<Booking[]>([])
const checkedInList = ref<Checkin[]>([])
const selectedBooking = ref<Booking | null>(null)
const extendCheckin = ref<Checkin | null>(null)
const submitting = ref(false)
const extending = ref(false)
const extendModalOpen = ref(false)

const formState = reactive({
  guestIdCard: '',
  extraDays: 0,
  remark: ''
})

const extendFormState = reactive({
  days: 1,
  remark: ''
})

const checkinColumns = [
  { key: 'roomNo', label: '房间' },
  { key: 'guestName', label: '客人姓名' },
  { key: 'actualCheckin', label: '入住时间' },
  { key: 'expectedCheckout', label: '预计退房' },
  { key: 'status', label: '状态' },
  { key: 'actions', label: '操作' }
]

const pricePerDay = computed(() => {
  if (!selectedBooking.value) return 0
  const checkIn = dayjs(selectedBooking.value.checkinDate)
  const checkOut = dayjs(selectedBooking.value.checkoutDate)
  const nights = checkOut.diff(checkIn, 'day') || 1
  return Math.floor(selectedBooking.value.totalAmount / nights)
})

const extraAmount = computed(() => pricePerDay.value * formState.extraDays)

const newCheckoutDate = computed(() => {
  if (!selectedBooking.value) return ''
  return dayjs(selectedBooking.value.checkoutDate).add(formState.extraDays, 'day').format('YYYY-MM-DD')
})

const totalAmount = computed(() => {
  if (!selectedBooking.value) return 0
  return selectedBooking.value.totalAmount + extraAmount.value
})

const selectBooking = (booking: Booking) => {
  selectedBooking.value = booking
  formState.guestIdCard = booking.guestIdCard
  formState.extraDays = 0
  formState.remark = ''
}

const handleCheckin = async () => {
  if (!selectedBooking.value) return
  if (!formState.guestIdCard.trim()) {
    alert('请输入身份证号')
    return
  }
  try {
    submitting.value = true
    const checkinData: any = {
      bookingId: selectedBooking.value.id,
      roomId: selectedBooking.value.roomId,
      guestName: selectedBooking.value.guestName,
      guestPhone: selectedBooking.value.guestPhone,
      guestIdCard: formState.guestIdCard,
      expectedCheckout: newCheckoutDate.value || selectedBooking.value.checkoutDate,
      deposit: selectedBooking.value.deposit,
      remark: formState.remark
    }
    await api.post('/checkins', checkinData)
    selectedBooking.value = null
    formState.guestIdCard = ''
    formState.extraDays = 0
    formState.remark = ''
    await loadData()
  } catch (error: any) {
    console.error('入住登记失败:', error)
  } finally {
    submitting.value = false
  }
}

const openExtendModal = (checkin: Checkin) => {
  extendCheckin.value = checkin
  extendFormState.days = 1
  extendFormState.remark = ''
  extendModalOpen.value = true
}

const handleExtend = async () => {
  if (!extendCheckin.value) return
  if (!extendFormState.days || extendFormState.days < 1) {
    alert('请输入续住天数（至少1天）')
    return
  }
  try {
    extending.value = true
    const newExpectedCheckout = dayjs(extendCheckin.value.expectedCheckout)
      .add(extendFormState.days, 'day')
      .format('YYYY-MM-DD')
    await api.post('/checkins/extend', {
      checkinId: extendCheckin.value.id,
      newExpectedCheckout: newExpectedCheckout
    })
    extendModalOpen.value = false
    await loadCheckedIn()
  } catch (error: any) {
    console.error('续住失败:', error)
  } finally {
    extending.value = false
  }
}

const loadPendingBookings = async () => {
  try {
    const response = await api.get<PageResult<Booking>>('/bookings/page', { pageNum: 1, pageSize: 100 })
    pendingBookings.value = (response.data.records || []).filter((b: Booking) => b.status === 'PENDING')
  } catch (error: any) {
    console.error('加载待入住预订失败:', error)
    pendingBookings.value = []
  }
}

const loadCheckedIn = async () => {
  try {
    const response = await api.get<PageResult<Checkin>>('/checkins/page', { pageNum: 1, pageSize: 100 })
    checkedInList.value = (response.data.records || []).filter((c: Checkin) => !c.actualCheckout)
  } catch (error: any) {
    console.error('加载已入住记录失败:', error)
    checkedInList.value = []
  }
}

const loadData = async () => {
  await Promise.all([loadPendingBookings(), loadCheckedIn()])
}

onMounted(() => {
  loadData()
})
</script>
