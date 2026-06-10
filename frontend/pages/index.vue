<template>
  <div class="page-container">
    <div class="page-header">
      <h1 class="page-title">数据概览</h1>
      <UBadge size="lg" variant="solid">{{ today }}</UBadge>
    </div>

    <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4 mb-6">
      <UCard class="stat-card">
        <div class="flex items-center justify-between">
          <div>
            <p class="text-gray-500 text-sm">总房间数</p>
            <p class="text-3xl font-bold text-gray-800 mt-1">{{ statistics.totalRooms || 0 }}</p>
          </div>
          <div class="w-12 h-12 bg-blue-100 rounded-full flex items-center justify-center text-2xl">
            🏨
          </div>
        </div>
      </UCard>

      <UCard class="stat-card">
        <div class="flex items-center justify-between">
          <div>
            <p class="text-gray-500 text-sm">今日入住</p>
            <p class="text-3xl font-bold text-green-600 mt-1">{{ statistics.todayCheckins || 0 }}</p>
          </div>
          <div class="w-12 h-12 bg-green-100 rounded-full flex items-center justify-center text-2xl">
            ✅
          </div>
        </div>
      </UCard>

      <UCard class="stat-card">
        <div class="flex items-center justify-between">
          <div>
            <p class="text-gray-500 text-sm">今日退房</p>
            <p class="text-3xl font-bold text-orange-600 mt-1">{{ statistics.todayCheckouts || 0 }}</p>
          </div>
          <div class="w-12 h-12 bg-orange-100 rounded-full flex items-center justify-center text-2xl">
            🚪
          </div>
        </div>
      </UCard>

      <UCard class="stat-card">
        <div class="flex items-center justify-between">
          <div>
            <p class="text-gray-500 text-sm">待处理预订</p>
            <p class="text-3xl font-bold text-purple-600 mt-1">{{ statistics.pendingBookings || 0 }}</p>
          </div>
          <div class="w-12 h-12 bg-purple-100 rounded-full flex items-center justify-center text-2xl">
            📅
          </div>
        </div>
      </UCard>
    </div>

    <div class="grid grid-cols-1 md:grid-cols-2 gap-6 mb-6">
      <div class="grid grid-cols-3 gap-4">
        <UCard class="stat-card">
          <div class="text-center">
            <p class="text-2xl font-bold text-green-600">{{ statistics.availableRooms || 0 }}</p>
            <p class="text-sm text-gray-500 mt-1">空闲</p>
          </div>
        </UCard>
        <UCard class="stat-card">
          <div class="text-center">
            <p class="text-2xl font-bold text-red-600">{{ statistics.occupiedRooms || 0 }}</p>
            <p class="text-sm text-gray-500 mt-1">入住</p>
          </div>
        </UCard>
        <UCard class="stat-card">
          <div class="text-center">
            <p class="text-2xl font-bold text-yellow-600">{{ statistics.cleaningRooms || 0 }}</p>
            <p class="text-sm text-gray-500 mt-1">打扫</p>
          </div>
        </UCard>
      </div>

      <UCard class="stat-card">
        <template #header>
          <h3 class="font-semibold">房间状态分布</h3>
        </template>
        <div class="h-64">
          <v-chart :option="pieChartOption" autoresize />
        </div>
      </UCard>
    </div>

    <UCard>
      <template #header>
        <h3 class="font-semibold">近期预订</h3>
      </template>
      <UTable :rows="recentBookings" :columns="bookingColumns">
        <template #status-data="{ row }">
          <UBadge :variant="getBookingBadgeVariant(row.status)">
            {{ getBookingStatusLabel(row.status) }}
          </UBadge>
        </template>
      </UTable>
      <div v-if="recentBookings.length === 0" class="text-center py-8 text-gray-500">
        暂无预订数据
      </div>
    </UCard>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { use } from 'echarts/core'
import { PieChart } from 'echarts/charts'
import { TitleComponent, TooltipComponent, LegendComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'
import VChart from 'vue-echarts'
import dayjs from 'dayjs'
import type { StatisticsData, Booking, BookingStatus, PageResult } from '~/types'

use([TitleComponent, TooltipComponent, LegendComponent, PieChart, CanvasRenderer])

const api = useApi()

const statistics = ref<StatisticsData>({
  totalRooms: 0,
  availableRooms: 0,
  occupiedRooms: 0,
  cleaningRooms: 0,
  maintenanceRooms: 0,
  todayCheckins: 0,
  todayCheckouts: 0,
  pendingBookings: 0,
  pendingCleaningTasks: 0
})

const recentBookings = ref<Booking[]>([])

const today = computed(() => dayjs().format('YYYY-MM-DD'))

const bookingColumns = [
  { key: 'bookingNo', label: '预订编号' },
  { key: 'guestName', label: '客人姓名' },
  { key: 'guestPhone', label: '联系电话' },
  { key: 'checkinDate', label: '入住日期' },
  { key: 'checkoutDate', label: '退房日期' },
  { key: 'status', label: '状态' }
]

const pieChartOption = computed(() => ({
  tooltip: {
    trigger: 'item'
  },
  legend: {
    orient: 'vertical',
    left: 'left'
  },
  series: [
    {
      type: 'pie',
      radius: ['40%', '70%'],
      avoidLabelOverlap: false,
      itemStyle: {
        borderRadius: 10,
        borderColor: '#fff',
        borderWidth: 2
      },
      label: {
        show: false,
        position: 'center'
      },
      emphasis: {
        label: {
          show: true,
          fontSize: 20,
          fontWeight: 'bold'
        }
      },
      labelLine: {
        show: false
      },
      data: [
        { value: statistics.value.availableRooms, name: '空闲', itemStyle: { color: '#22c55e' } },
        { value: statistics.value.occupiedRooms, name: '入住', itemStyle: { color: '#ef4444' } },
        { value: statistics.value.cleaningRooms, name: '打扫', itemStyle: { color: '#eab308' } },
        { value: statistics.value.maintenanceRooms, name: '维修', itemStyle: { color: '#3b82f6' } }
      ]
    }
  ]
}))

const getBookingStatusLabel = (status: BookingStatus) => {
  const labels: Record<BookingStatus, string> = {
    PENDING: '待入住',
    CHECKED_IN: '已入住',
    CHECKED_OUT: '已退房',
    CANCELLED: '已取消'
  }
  return labels[status] || status
}

const getBookingBadgeVariant = (status: BookingStatus) => {
  const variants: Record<BookingStatus, 'outline' | 'solid' | 'soft'> = {
    PENDING: 'soft',
    CHECKED_IN: 'solid',
    CHECKED_OUT: 'solid',
    CANCELLED: 'outline'
  }
  return variants[status] || 'soft'
}

const loadData = async () => {
  try {
    const [roomsRes, bookingsRes] = await Promise.all([
      api.get<PageResult<any>>('/rooms/page', { pageNum: 1, pageSize: 1000 }),
      api.get<PageResult<Booking>>('/bookings/page', { pageNum: 1, pageSize: 10 })
    ])
    
    const rooms = roomsRes.data.records || []
    statistics.value = {
      totalRooms: rooms.length,
      availableRooms: rooms.filter((r: any) => r.status === 'AVAILABLE').length,
      occupiedRooms: rooms.filter((r: any) => r.status === 'OCCUPIED').length,
      cleaningRooms: rooms.filter((r: any) => r.status === 'CLEANING').length,
      maintenanceRooms: rooms.filter((r: any) => r.status === 'MAINTENANCE').length,
      todayCheckins: 0,
      todayCheckouts: 0,
      pendingBookings: bookingsRes.data.records?.filter((b: Booking) => b.status === 'PENDING').length || 0,
      pendingCleaningTasks: 0
    }
    recentBookings.value = bookingsRes.data.records || []
  } catch (error: any) {
    console.error('加载数据失败:', error)
    statistics.value = {
      totalRooms: 0,
      availableRooms: 0,
      occupiedRooms: 0,
      cleaningRooms: 0,
      maintenanceRooms: 0,
      todayCheckins: 0,
      todayCheckouts: 0,
      pendingBookings: 0,
      pendingCleaningTasks: 0
    }
    recentBookings.value = []
  }
}

onMounted(() => {
  loadData()
})
</script>
