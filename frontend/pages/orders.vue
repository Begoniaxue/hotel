<template>
  <div class="page-container">
    <div class="page-header">
      <h1 class="page-title">订单管理</h1>
      <div class="flex items-center space-x-3">
        <span v-if="selectedIds.length > 0" class="text-sm text-gray-600">已选 {{ selectedIds.length }} 项</span>
      </div>
    </div>

    <UCard class="mb-6">
      <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-5 gap-4">
        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1">关键词</label>
          <UInput
            v-model="queryParams.keyword"
            placeholder="订单号/姓名/手机号"
            @keyup.enter="searchOrders"
          />
        </div>
        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1">状态</label>
          <USelect
            v-model="queryParams.status"
            :options="statusOptions"
            placeholder="全部状态"
            @change="searchOrders"
          />
        </div>
        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1">标签</label>
          <USelect
            v-model="queryParams.tag"
            :options="tagFilterOptions"
            placeholder="全部标签"
            @change="searchOrders"
          />
        </div>
        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1">入住日期</label>
          <UInput v-model="queryParams.startDate" type="date" @change="searchOrders" />
        </div>
        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1">退房日期</label>
          <UInput v-model="queryParams.endDate" type="date" @change="searchOrders" />
        </div>
      </div>
      <div class="flex justify-end mt-4 space-x-2">
        <UButton variant="ghost" @click="resetQuery">
          重置
        </UButton>
        <UButton @click="searchOrders">
          搜索
        </UButton>
      </div>
    </UCard>

    <UCard v-if="selectedIds.length > 0" class="mb-4 border-l-4 border-l-blue-500 bg-blue-50">
      <div class="flex flex-wrap items-center justify-between gap-3">
        <div class="flex items-center space-x-2">
          <span class="text-sm font-medium text-blue-700">
            已选择 {{ selectedIds.length }} 个订单
          </span>
        </div>
        <div class="flex flex-wrap gap-2">
          <UButton size="sm" variant="outline" @click="openRescheduleModal">
            批量改期
          </UButton>
          <UButton size="sm" variant="outline" color="red" @click="openCancelModal">
            批量取消
          </UButton>
          <UButton size="sm" variant="outline" @click="openNotifyModal">
            批量通知
          </UButton>
          <div :ref="el => batchTagButtonRef = el as any">
            <UButton 
              size="sm" 
              variant="outline"
              @click.stop="toggleBatchTagDropdown"
            >
              批量打标
            </UButton>
          </div>
          <UButton size="sm" variant="ghost" @click="clearSelection">
            取消选择
          </UButton>
        </div>
      </div>
    </UCard>

    <UCard class="table-fixed-actions">
      <UTable :rows="orders" :columns="columns">
        <template #select-data="{ row }">
          <UCheckbox
            :model-value="selectedIds.includes(row.id)"
            @update:model-value="(val: boolean) => toggleSelect(row.id, val)"
          />
        </template>
        <template #select-header>
          <UCheckbox
            :model-value="isAllSelected"
            :indeterminate="isIndeterminate"
            @update:model-value="toggleSelectAll"
          />
        </template>
        <template #orderNo-data="{ row }">
          <div class="font-mono text-sm text-gray-900">ORD{{ String(row.id).padStart(8, '0') }}</div>
        </template>
        <template #roomNo-data="{ row }">
          <span>{{ row.room?.roomNo || '-' }}</span>
        </template>
        <template #bookingNo-data="{ row }">
          <span class="font-mono text-xs text-gray-600">{{ row.bookingNo }}</span>
        </template>
        <template #guestIdCard-data="{ row }">
          <span class="font-mono text-sm text-gray-600">{{ row.guestIdCard || '-' }}</span>
        </template>
        <template #tags-data="{ row }">
          <div class="flex flex-wrap gap-1">
            <UBadge
              v-for="tag in parseTags(row.tags)"
              :key="tag"
              :class="getTagClass(tag)"
              size="xs"
            >
              {{ getTagLabel(tag) }}
            </UBadge>
            <span v-if="!row.tags" class="text-xs text-gray-400">-</span>
          </div>
        </template>
        <template #unitPrice-data="{ row }">
          <span class="text-gray-700">¥{{ row.unitPrice || '-' }}</span>
        </template>
        <template #totalAmount-data="{ row }">
          <span class="font-semibold text-green-600">¥{{ row.totalAmount }}</span>
        </template>
        <template #status-data="{ row }">
          <UBadge :class="getStatusClass(row.status)" size="sm">
            {{ getStatusLabel(row.status) }}
          </UBadge>
        </template>
        <template #actions-data="{ row }">
          <div class="flex space-x-1">
            <div class="relative">
              <div :ref="el => setButtonRef(row.id, el as any)">
                <UButton 
                  size="sm" 
                  variant="ghost"
                  @click.stop="toggleTagDropdown(row.id)"
                >
                  标签
                </UButton>
              </div>
            </div>
            <UButton
              v-if="row.status === 'PENDING'"
              size="sm"
              variant="ghost"
              color="red"
              @click="handleSingleCancel(row)"
            >
              取消
            </UButton>
          </div>
        </template>
      </UTable>
      <div v-if="orders.length === 0" class="text-center py-12 text-gray-500">
        暂无订单数据
      </div>
    </UCard>

    <Teleport to="body">
      <div 
        v-if="openTagDropdownId !== null"
        class="fixed z-[99999] orders-custom-tag-dropdown bg-white dark:bg-slate-800 border border-gray-200 dark:border-slate-600 rounded-lg shadow-xl min-w-[160px] py-2"
        :style="dropdownStyle"
        @click.stop
      >
        <template v-for="(item, idx) in currentTagMenuItems" :key="idx">
          <div v-if="item.divider" class="h-px bg-gray-200 dark:bg-slate-600 my-1 mx-2"></div>
          <button
            v-else
            class="w-full px-4 py-2 text-left text-sm hover:bg-gray-100 dark:hover:bg-slate-700 flex items-center gap-2 transition-colors"
            :class="{ 'opacity-50 cursor-not-allowed': item.disabled }"
            :disabled="item.disabled"
            @click.stop="handleTagMenuItemClick(item)"
          >
            <span 
              class="w-5 h-5 rounded flex items-center justify-center text-xs font-bold shrink-0"
              :class="item.isRemove ? 'bg-red-100 text-red-600 dark:bg-red-900/30 dark:text-red-400' : 'bg-green-100 text-green-600 dark:bg-green-900/30 dark:text-green-400'"
            >
              {{ item.prefix }}
            </span>
            <span 
              class="inline-flex items-center px-2 py-0.5 rounded-full text-xs font-medium"
              :class="getTagClass(item.tagValue)"
              v-if="item.tagValue"
            >
              {{ item.label }}
            </span>
            <span v-else class="text-gray-600 dark:text-gray-400">{{ item.label }}</span>
          </button>
        </template>
      </div>
    </Teleport>

    <Teleport to="body">
      <div 
        v-if="showBatchTagDropdown"
        class="fixed z-[99999] orders-custom-tag-dropdown bg-white dark:bg-slate-800 border border-gray-200 dark:border-slate-600 rounded-lg shadow-xl min-w-[160px] py-2"
        :style="batchTagDropdownStyle"
        @click.stop
      >
        <template v-for="(item, idx) in batchTagMenuItems" :key="idx">
          <div v-if="item.divider" class="h-px bg-gray-200 dark:bg-slate-600 my-1 mx-2"></div>
          <button
            v-else
            class="w-full px-4 py-2 text-left text-sm hover:bg-gray-100 dark:hover:bg-slate-700 flex items-center gap-2 transition-colors"
            :class="{ 'opacity-50 cursor-not-allowed': item.disabled }"
            :disabled="item.disabled"
            @click.stop="handleBatchTagMenuItemClick(item)"
          >
            <span 
              class="w-5 h-5 rounded flex items-center justify-center text-xs font-bold shrink-0"
              :class="item.isRemove ? 'bg-red-100 text-red-600 dark:bg-red-900/30 dark:text-red-400' : 'bg-green-100 text-green-600 dark:bg-green-900/30 dark:text-green-400'"
            >
              {{ item.prefix }}
            </span>
            <span 
              class="inline-flex items-center px-2 py-0.5 rounded-full text-xs font-medium"
              :class="getTagClass(item.tagValue)"
              v-if="item.tagValue"
            >
              {{ item.label }}
            </span>
            <span v-else class="text-gray-600 dark:text-gray-400">{{ item.label }}</span>
          </button>
        </template>
      </div>
    </Teleport>

    <div v-if="pagination.total > 0" class="flex justify-center mt-6">
      <UPagination
      v-model="currentPage"
      :total="pagination.total"
      :page-size="queryParams.pageSize"
      :page-count="Math.ceil(pagination.total / queryParams.pageSize)"
      @change="handlePageChange"
    />
    </div>

    <UModal v-model="rescheduleModalOpen" title="批量改期">
      <div class="space-y-4">
        <p class="text-sm text-gray-600">
          将对 <strong>{{ selectedIds.length }}</strong> 个订单修改为以下日期（仅对"待入住"状态的订单生效）
        </p>
        <div class="grid grid-cols-2 gap-4">
          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">新入住日期</label>
            <UInput v-model="rescheduleForm.newCheckinDate" type="date" />
          </div>
          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">新退房日期</label>
            <UInput v-model="rescheduleForm.newCheckoutDate" type="date" />
          </div>
        </div>
      </div>
      <div class="flex justify-end space-x-3 mt-6">
        <UButton variant="ghost" @click="rescheduleModalOpen = false">
          取消
        </UButton>
        <UButton @click="handleBatchReschedule" :loading="submitting">
          确认改期
        </UButton>
      </div>
    </UModal>

    <UModal v-model="cancelModalOpen" title="批量取消订单">
      <div class="space-y-4">
        <p class="text-sm text-gray-600">
          确定要取消选中的 <strong>{{ selectedIds.length }}</strong> 个订单吗？（仅对"待入住"状态的订单生效）
        </p>
        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1">取消原因</label>
          <UTextarea v-model="cancelForm.reason" placeholder="请输入取消原因（可选）" rows="3" />
        </div>
      </div>
      <div class="flex justify-end space-x-3 mt-6">
        <UButton variant="ghost" @click="cancelModalOpen = false">
          返回
        </UButton>
        <UButton color="red" @click="handleBatchCancel" :loading="submitting">
          确认取消
        </UButton>
      </div>
    </UModal>

    <UModal v-model="notifyModalOpen" title="批量发送通知">
      <div class="space-y-4">
        <p class="text-sm text-gray-600">
          将向选中的 <strong>{{ selectedIds.length }}</strong> 个订单的预订人发送通知
        </p>
        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1">通知内容</label>
          <UTextarea v-model="notifyForm.content" placeholder="请输入通知内容" rows="4" />
        </div>
        <div class="p-3 bg-gray-50 rounded-lg">
          <p class="text-xs text-gray-500">快捷模板：</p>
          <div class="flex flex-wrap gap-2 mt-2">
            <UButton
              v-for="tpl in notifyTemplates"
              :key="tpl"
              size="xs"
              variant="outline"
              @click="notifyForm.content = tpl"
            >
              {{ tpl }}
            </UButton>
          </div>
        </div>
      </div>
      <div class="flex justify-end space-x-3 mt-6">
        <UButton variant="ghost" @click="notifyModalOpen = false">
          取消
        </UButton>
        <UButton @click="handleBatchNotify" :loading="submitting">
          发送通知
        </UButton>
      </div>
    </UModal>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, onUnmounted, nextTick } from 'vue'
import type { Booking, BookingStatus, PageResult } from '~/types'

const api = useApi()

const orders = ref<Booking[]>([])
const selectedIds = ref<number[]>([])
const currentPage = ref(1)
const submitting = ref(false)

const openTagDropdownId = ref<number | null>(null)
const buttonRefs = ref<Map<number, HTMLElement>>(new Map())
const dropdownStyle = ref({})

const showBatchTagDropdown = ref(false)
const batchTagButtonRef = ref<HTMLElement | null>(null)
const batchTagDropdownStyle = ref({})

const queryParams = reactive({
  keyword: '',
  status: '',
  tag: '',
  startDate: '',
  endDate: '',
  pageNum: 1,
  pageSize: 20
})

const pagination = reactive({
  total: 0,
  pages: 0
})

const statusOptions = [
  { label: '全部', value: '' },
  { label: '待入住', value: 'PENDING' },
  { label: '已入住', value: 'CHECKED_IN' },
  { label: '已退房', value: 'CHECKED_OUT' },
  { label: '已取消', value: 'CANCELLED' }
]

const tagOptions = [
  { value: 'VIP', label: 'VIP', class: 'bg-purple-100 text-purple-700' },
  { value: 'LONG_STAY', label: '长租', class: 'bg-blue-100 text-blue-700' },
  { value: 'GROUP', label: '团队单', class: 'bg-amber-100 text-amber-700' }
]

const tagFilterOptions = [
  { label: '全部', value: '' },
  ...tagOptions.map(t => ({ label: t.label, value: t.value }))
]

const notifyTemplates = [
  '您好，您的预订已确认，请按时入住',
  '温馨提醒：您的入住日期即将到来',
  '您好，您的入住日期有调整，请知悉',
  '感谢您的入住，期待您的再次光临'
]

const columns = [
  { key: 'select', label: '', width: '48px' },
  { key: 'orderNo', label: '订单号' },
  { key: 'roomNo', label: '房号' },
  { key: 'bookingNo', label: '预订号' },
  { key: 'guestName', label: '预订人' },
  { key: 'guestPhone', label: '手机号' },
  { key: 'guestIdCard', label: '身份证号' },
  { key: 'tags', label: '标签' },
  { key: 'checkinDate', label: '入住日期' },
  { key: 'checkoutDate', label: '退房日期' },
  { key: 'unitPrice', label: '单价' },
  { key: 'totalAmount', label: '总价' },
  { key: 'status', label: '状态' },
  { key: 'actions', label: '操作' }
]

const isAllSelected = computed(() =>
  orders.value.length > 0 && orders.value.every(o => selectedIds.value.includes(o.id))
)

const isIndeterminate = computed(() => {
  const hasSelected = orders.value.some(o => selectedIds.value.includes(o.id))
  return hasSelected && !isAllSelected.value
})

const tagDropdownItems = computed(() => {
  const items: any[] = []
  tagOptions.forEach(t => {
    items.push({
      tagValue: t.value,
      label: t.label,
      prefix: '+',
      isRemove: false,
      tagClass: t.class,
      click: () => handleBatchTag(t.value, false)
    })
  })
  if (tagOptions.length > 0) {
    items.push({ divider: true })
  }
  tagOptions.forEach(t => {
    items.push({
      tagValue: t.value,
      label: t.label,
      prefix: '−',
      isRemove: true,
      tagClass: t.class,
      click: () => handleBatchTag(t.value, true)
    })
  })
  return items
})

const batchTagMenuItems = computed(() => {
  return tagDropdownItems.value
})

const toggleBatchTagDropdown = () => {
  showBatchTagDropdown.value = !showBatchTagDropdown.value
  if (showBatchTagDropdown.value) {
    nextTick(() => {
      updateBatchTagDropdownPosition()
    })
  }
}

const updateBatchTagDropdownPosition = () => {
  if (!batchTagButtonRef.value || !(batchTagButtonRef.value instanceof HTMLElement)) return
  const rect = batchTagButtonRef.value.getBoundingClientRect()
  batchTagDropdownStyle.value = {
    top: `${rect.bottom + 4}px`,
    left: `${rect.left}px`
  }
}

const handleBatchTagMenuItemClick = (item: any) => {
  if (item.disabled) return
  if (item.click) {
    item.click()
  }
  showBatchTagDropdown.value = false
}

const rescheduleModalOpen = ref(false)
const rescheduleForm = reactive({
  newCheckinDate: '',
  newCheckoutDate: ''
})

const cancelModalOpen = ref(false)
const cancelForm = reactive({
  reason: ''
})

const notifyModalOpen = ref(false)
const notifyForm = reactive({
  content: ''
})

const parseTags = (tags: string) => {
  if (!tags) return []
  return tags.split(',').filter(Boolean)
}

const getTagLabel = (tag: string) => {
  const found = tagOptions.find(t => t.value === tag)
  return found ? found.label : tag
}

const getTagClass = (tag: string) => {
  const found = tagOptions.find(t => t.value === tag)
  return found ? found.class : 'bg-gray-100 text-gray-700'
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

const getTagActionItems = (row: Booking) => {
  const currentTags = parseTags(row.tags)
  const items: any[] = []
  const addItems = tagOptions.filter(t => !currentTags.includes(t.value))
  const removeItems = tagOptions.filter(t => currentTags.includes(t.value))

  addItems.forEach(t => {
    items.push({
      bookingId: row.id,
      tagValue: t.value,
      label: t.label,
      prefix: '+',
      isRemove: false,
      tagClass: t.class,
      click: () => handleSingleTag(row.id, t.value, false)
    })
  })

  if (removeItems.length > 0 && addItems.length > 0) {
    items.push({ divider: true })
  }

  removeItems.forEach(t => {
    items.push({
      bookingId: row.id,
      tagValue: t.value,
      label: t.label,
      prefix: '−',
      isRemove: true,
      tagClass: t.class,
      click: () => handleSingleTag(row.id, t.value, true)
    })
  })

  if (items.length === 0) {
    items.push({
      label: currentTags.length === 3 ? '已添加全部标签' : '无可用标签',
      disabled: true
    })
  }

  return items
}

const currentTagMenuItems = computed(() => {
  if (openTagDropdownId.value === null) return []
  const row = orders.value.find(o => o.id === openTagDropdownId.value)
  if (!row) return []
  return getTagActionItems(row)
})

const setButtonRef = (id: number, el: HTMLElement | null) => {
  if (el) {
    buttonRefs.value.set(id, el)
  }
}

const toggleTagDropdown = (id: number) => {
  if (openTagDropdownId.value === id) {
    openTagDropdownId.value = null
    return
  }
  openTagDropdownId.value = id
  nextTick(() => {
    updateDropdownPosition(id)
  })
}

const updateDropdownPosition = (id: number) => {
  const button = buttonRefs.value.get(id)
  if (!button || !(button instanceof HTMLElement)) return
  const rect = button.getBoundingClientRect()
  dropdownStyle.value = {
    top: `${rect.bottom + 4}px`,
    left: `${rect.left}px`
  }
}

const handleTagMenuItemClick = (item: any) => {
  if (item.disabled) return
  if (item.click) {
    item.click()
  }
  openTagDropdownId.value = null
}

const handleClickOutside = (e: MouseEvent) => {
  const target = e.target as HTMLElement
  if (!target.closest('.orders-custom-tag-dropdown')) {
    if (openTagDropdownId.value !== null) {
      openTagDropdownId.value = null
    }
    if (showBatchTagDropdown.value) {
      showBatchTagDropdown.value = false
    }
  }
}

onMounted(() => {
  document.addEventListener('click', handleClickOutside)
})

onUnmounted(() => {
  document.removeEventListener('click', handleClickOutside)
})

const toggleSelect = (id: number, checked: boolean) => {
  if (checked) {
    if (!selectedIds.value.includes(id)) {
      selectedIds.value.push(id)
    }
  } else {
    const idx = selectedIds.value.indexOf(id)
    if (idx > -1) {
      selectedIds.value.splice(idx, 1)
    }
  }
}

const toggleSelectAll = (checked: boolean) => {
  if (checked) {
    selectedIds.value = orders.value.map(o => o.id)
  } else {
    selectedIds.value = []
  }
}

const clearSelection = () => {
  selectedIds.value = []
}

const searchOrders = () => {
  currentPage.value = 1
  queryParams.pageNum = 1
  loadOrders()
}

const resetQuery = () => {
  queryParams.keyword = ''
  queryParams.status = ''
  queryParams.tag = ''
  queryParams.startDate = ''
  queryParams.endDate = ''
  currentPage.value = 1
  queryParams.pageNum = 1
  loadOrders()
}

const handlePageChange = (page: number) => {
  currentPage.value = page
  queryParams.pageNum = page
  loadOrders()
}

const openRescheduleModal = () => {
  rescheduleForm.newCheckinDate = ''
  rescheduleForm.newCheckoutDate = ''
  rescheduleModalOpen.value = true
}

const openCancelModal = () => {
  cancelForm.reason = ''
  cancelModalOpen.value = true
}

const openNotifyModal = () => {
  notifyForm.content = ''
  notifyModalOpen.value = true
}

const handleBatchReschedule = async () => {
  if (!rescheduleForm.newCheckinDate || !rescheduleForm.newCheckoutDate) {
    alert('请选择新的入住和退房日期')
    return
  }
  try {
    submitting.value = true
    await api.post('/orders/batch/reschedule', {
      ids: selectedIds.value,
      newCheckinDate: rescheduleForm.newCheckinDate,
      newCheckoutDate: rescheduleForm.newCheckoutDate
    })
    rescheduleModalOpen.value = false
    alert('改期成功')
    clearSelection()
    await loadOrders()
  } catch (error: any) {
    console.error('批量改期失败:', error)
    alert(error.message || '改期失败')
  } finally {
    submitting.value = false
  }
}

const handleBatchCancel = async () => {
  try {
    submitting.value = true
    await api.post('/orders/batch/cancel', {
      ids: selectedIds.value,
      reason: cancelForm.reason
    })
    cancelModalOpen.value = false
    alert('取消成功')
    clearSelection()
    await loadOrders()
  } catch (error: any) {
    console.error('批量取消失败:', error)
    alert(error.message || '取消失败')
  } finally {
    submitting.value = false
  }
}

const handleBatchNotify = async () => {
  if (!notifyForm.content.trim()) {
    alert('请输入通知内容')
    return
  }
  try {
    submitting.value = true
    await api.post('/orders/batch/notify', {
      ids: selectedIds.value,
      content: notifyForm.content
    })
    notifyModalOpen.value = false
    alert('通知已发送')
    clearSelection()
    await loadOrders()
  } catch (error: any) {
    console.error('发送通知失败:', error)
    alert(error.message || '发送失败')
  } finally {
    submitting.value = false
  }
}

const handleBatchTag = async (tag: string, remove: boolean) => {
  try {
    await api.post('/orders/batch/tags', {
      ids: selectedIds.value,
      tag,
      remove
    })
    alert(remove ? '标签已移除' : '标签已添加')
    clearSelection()
    await loadOrders()
  } catch (error: any) {
    console.error('批量打标失败:', error)
    alert(error.message || '操作失败')
  }
}

const handleSingleTag = async (id: number, tag: string, remove: boolean) => {
  try {
    await api.put(`/orders/${id}/tag?tag=${tag}&remove=${remove}`)
    await loadOrders()
  } catch (error: any) {
    console.error('设置标签失败:', error)
    alert(error.message || '操作失败')
  }
}

const handleSingleCancel = async (row: Booking) => {
  if (!confirm(`确定要取消订单"ORD${String(row.id).padStart(8, '0')}"吗？`)) return
  try {
    await api.put(`/bookings/${row.id}/cancel`)
    await loadOrders()
  } catch (error: any) {
    console.error('取消失败:', error)
    alert(error.message || '取消失败')
  }
}

const loadOrders = async () => {
  try {
    const params: Record<string, any> = { ...queryParams }
    if (!params.keyword) delete params.keyword
    if (!params.status) delete params.status
    if (!params.tag) delete params.tag
    if (!params.startDate) delete params.startDate
    if (!params.endDate) delete params.endDate
    const response = await api.get<PageResult<Booking>>('/orders/page', params)
    orders.value = response.data.records || []
    pagination.total = response.data.total || 0
    pagination.pages = response.data.pages || 0
    const stillSelected = selectedIds.value.filter(id =>
      orders.value.some(o => o.id === id)
    )
    selectedIds.value = stillSelected
  } catch (error: any) {
    console.error('加载订单失败:', error)
    orders.value = []
  }
}

onMounted(() => {
  loadOrders()
})
</script>
