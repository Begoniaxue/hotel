<template>
  <div class="page-container">
    <div class="page-header">
      <h1 class="page-title">退房结算</h1>
    </div>

    <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
      <UCard>
        <template #header>
          <h3 class="font-semibold">已入住房间</h3>
        </template>
        <div class="space-y-3">
          <div
            v-for="checkin in occupiedCheckins"
            :key="checkin.id"
            class="p-4 border rounded-lg hover:bg-gray-50 cursor-pointer transition"
            @click="selectCheckin(checkin)"
            :class="{ 'border-primary-500 bg-primary-50': selectedCheckin?.id === checkin.id }"
          >
            <div class="flex justify-between items-start">
              <div>
                <h4 class="font-semibold">房间 {{ checkin.room?.roomNo }}</h4>
                <p class="text-sm text-gray-600">{{ checkin.guestName }} - {{ checkin.guestPhone }}</p>
                <p class="text-sm text-gray-500 mt-1">
                  入住: {{ formatDate(checkin.actualCheckin) }}
                </p>
                <p class="text-xs text-gray-400">
                  预计退房: {{ checkin.expectedCheckout }}
                </p>
              </div>
              <div class="text-right">
                <UBadge class="status-occupied">已入住</UBadge>
                <p class="text-sm font-semibold text-green-600 mt-1">¥{{ bookingTotalAmount || 0 }}</p>
              </div>
            </div>
          </div>
          <div v-if="occupiedCheckins.length === 0" class="text-center py-8 text-gray-500">
            暂无已入住房间
          </div>
        </div>
      </UCard>

      <UCard v-if="selectedCheckin">
        <template #header>
          <h3 class="font-semibold">退房结算</h3>
        </template>
        <div class="space-y-4">
          <div class="p-4 bg-gray-50 rounded-lg space-y-2">
            <p><strong>房间:</strong> {{ selectedCheckin.room?.roomNo }}</p>
            <p><strong>客人姓名:</strong> {{ selectedCheckin.guestName }}</p>
            <p><strong>联系电话:</strong> {{ selectedCheckin.guestPhone }}</p>
            <p><strong>入住时间:</strong> {{ formatDate(selectedCheckin.actualCheckin) }}</p>
            <p><strong>预计退房:</strong> {{ selectedCheckin.expectedCheckout }}</p>
            <p><strong>实际退房:</strong> {{ actualCheckoutDate }}</p>
          </div>

          <div class="p-4 border rounded-lg space-y-3">
            <div class="flex justify-between">
              <span class="text-gray-600">房费</span>
              <span class="font-semibold">¥{{ roomCharge }}</span>
            </div>
            <div class="flex justify-between">
              <span class="text-gray-600">入住天数</span>
              <span class="font-semibold">{{ stayDays }} 天</span>
            </div>
            <div v-if="extraCharge > 0" class="flex justify-between text-orange-600">
              <span>逾期费用 ({{ extraDays }}天 × ¥{{ pricePerDay }}/天)</span>
              <span class="font-semibold">+¥{{ extraCharge }}</span>
            </div>
            <div class="flex justify-between">
              <span class="text-gray-600">押金</span>
              <span class="font-semibold text-blue-600">¥{{ selectedCheckin.deposit || 0 }}</span>
            </div>
            <hr />
            <div class="flex justify-between text-lg">
              <span class="font-semibold">总金额</span>
              <span class="font-bold text-green-600">¥{{ totalAmount }}</span>
            </div>
            <div class="flex justify-between text-lg text-blue-600">
              <span class="font-semibold">押金退还</span>
              <span class="font-bold">¥{{ depositRefund }}</span>
            </div>
          </div>

          <form @submit.prevent="handleCheckout">
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1">额外费用</label>
              <UInput v-model.number="formState.extraCharge" type="number" placeholder="请输入额外费用" min="0" />
            </div>

            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1">支付方式</label>
              <USelect v-model="formState.paymentMethod" :options="paymentOptions" placeholder="请选择支付方式" />
            </div>

            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1">备注</label>
              <UTextarea v-model="formState.remark" placeholder="请输入备注信息" rows="2" />
            </div>

            <div class="flex justify-end space-x-3 pt-4">
              <UButton variant="ghost" @click="selectedCheckin = null">
                取消
              </UButton>
              <UButton type="submit" :loading="submitting">
                确认退房
              </UButton>
            </div>
          </form>
        </div>
      </UCard>

      <UCard v-else>
        <div class="flex flex-col items-center justify-center py-16 text-gray-500">
          <p class="text-4xl mb-4">👈</p>
          <p>请从左侧选择要办理退房的房间</p>
        </div>
      </UCard>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import dayjs from 'dayjs'
import type { Checkin, PageResult } from '~/types'

const api = useApi()

const occupiedCheckins = ref<Checkin[]>([])
const selectedCheckin = ref<Checkin | null>(null)
const submitting = ref(false)

const formState = reactive({
  extraCharge: 0,
  paymentMethod: 'CASH' as string,
  remark: ''
})

const paymentOptions = [
  { label: '现金', value: 'CASH' },
  { label: '微信支付', value: 'WECHAT' },
  { label: '支付宝', value: 'ALIPAY' },
  { label: '银行卡', value: 'CARD' }
]

const bookingTotalAmount = computed(() => {
  if (!selectedCheckin.value?.booking) return 0
  return selectedCheckin.value.booking.totalAmount
})

const actualCheckoutDate = computed(() => dayjs().format('YYYY-MM-DD HH:mm:ss'))

const stayDays = computed(() => {
  if (!selectedCheckin.value) return 0
  const checkIn = dayjs(selectedCheckin.value.actualCheckin)
  const checkOut = dayjs()
  return Math.max(1, checkOut.diff(checkIn, 'day'))
})

const pricePerDay = computed(() => {
  if (!selectedCheckin.value?.booking) return 0
  const originalDays = dayjs(selectedCheckin.value.booking.checkoutDate).diff(dayjs(selectedCheckin.value.booking.checkinDate), 'day') || 1
  return Math.floor(selectedCheckin.value.booking.totalAmount / originalDays)
})

const extraDays = computed(() => {
  if (!selectedCheckin.value) return 0
  const expected = dayjs(selectedCheckin.value.expectedCheckout)
  const actual = dayjs()
  return Math.max(0, actual.diff(expected, 'day'))
})

const extraCharge = computed(() => pricePerDay.value * extraDays.value)

const roomCharge = computed(() => {
  if (!selectedCheckin.value?.booking) return 0
  return selectedCheckin.value.booking.totalAmount
})

const totalAmount = computed(() => {
  return roomCharge.value + formState.extraCharge + extraCharge.value
})

const depositRefund = computed(() => {
  if (!selectedCheckin.value) return 0
  return selectedCheckin.value.deposit || 0
})

const formatDate = (date: string) => dayjs(date).format('YYYY-MM-DD HH:mm')

const selectCheckin = (checkin: Checkin) => {
  selectedCheckin.value = checkin
  formState.extraCharge = 0
  formState.paymentMethod = 'CASH'
  formState.remark = ''
}

const handleCheckout = async () => {
  if (!selectedCheckin.value) return
  if (!formState.paymentMethod) {
    alert('请选择支付方式')
    return
  }
  try {
    submitting.value = true
    const checkoutData: any = {
      checkinId: selectedCheckin.value.id,
      roomId: selectedCheckin.value.roomId,
      actualCheckout: actualCheckoutDate.value,
      days: stayDays.value,
      roomCharge: roomCharge.value,
      extraCharge: formState.extraCharge + extraCharge.value,
      totalAmount: totalAmount.value,
      depositRefund: depositRefund.value,
      paymentMethod: formState.paymentMethod,
      remark: formState.remark
    }
    await api.post('/checkouts', checkoutData)
    selectedCheckin.value = null
    await loadOccupiedCheckins()
  } catch (error: any) {
    console.error('退房失败:', error)
  } finally {
    submitting.value = false
  }
}

const loadOccupiedCheckins = async () => {
  try {
    const response = await api.get<PageResult<Checkin>>('/checkins/page', { pageNum: 1, pageSize: 100 })
    occupiedCheckins.value = (response.data.records || []).filter((c: Checkin) => !c.actualCheckout)
  } catch (error: any) {
    console.error('加载已入住房间失败:', error)
    occupiedCheckins.value = []
  }
}

onMounted(() => {
  loadOccupiedCheckins()
})
</script>
