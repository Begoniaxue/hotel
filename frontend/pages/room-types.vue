<template>
  <div class="page-container">
    <div class="page-header">
      <h1 class="page-title">房型管理</h1>
      <UButton @click="openModal()">
        新增房型
      </UButton>
    </div>

    <UCard class="table-fixed-actions">
      <UTable :rows="roomTypes" :columns="columns">
        <template #images-data="{ row }">
          <img v-if="row.imageList && row.imageList.length > 0" :src="row.imageList[0]" class="w-16 h-12 object-cover rounded" />
          <span v-else class="text-gray-400">无图片</span>
        </template>
        <template #price-data="{ row }">
          <span class="font-semibold text-green-600">¥{{ row.price }}/晚</span>
        </template>
        <template #status-data="{ row }">
          <UBadge :variant="row.status === 1 ? 'solid' : 'outline'" :color="row.status === 1 ? 'green' : 'gray'">
            {{ row.status === 1 ? '上架' : '下架' }}
          </UBadge>
        </template>
        <template #actions-data="{ row }">
          <div class="flex space-x-2">
            <UButton size="sm" variant="ghost" @click="openModal(row)">
              编辑
            </UButton>
            <UButton size="sm" variant="ghost" color="red" @click="handleDelete(row)">
              删除
            </UButton>
          </div>
        </template>
      </UTable>
      <div v-if="roomTypes.length === 0" class="text-center py-8 text-gray-500">
        暂无房型数据
      </div>
    </UCard>

    <UModal v-model="modalOpen" :title="editingRoomType ? '编辑房型' : '新增房型'">
      <form @submit.prevent="handleSubmit">
        <div class="space-y-4">
          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">房型名称</label>
            <UInput v-model="formState.name" placeholder="请输入房型名称" />
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">价格</label>
            <UInput v-model.number="formState.price" type="number" placeholder="请输入价格" />
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">床型</label>
            <USelect v-model="formState.bedType" :options="bedTypeOptions" placeholder="请选择床型" />
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">容纳人数</label>
            <UInput v-model.number="formState.capacity" type="number" placeholder="请输入容纳人数" />
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">描述</label>
            <UTextarea v-model="formState.description" placeholder="请输入房型描述" rows="3" />
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">图片</label>
            <div class="space-y-2">
              <input type="file" accept="image/*" @change="handleImageUpload" class="block w-full text-sm text-gray-500 file:mr-4 file:py-2 file:px-4 file:rounded-md file:border-0 file:text-sm file:font-semibold file:bg-primary-50 file:text-primary-700 hover:file:bg-primary-100" />
              <div v-if="formState.imageList && formState.imageList.length > 0" class="flex flex-wrap gap-2">
                <img v-for="(img, idx) in formState.imageList" :key="idx" :src="img" class="w-20 h-16 object-cover rounded" />
              </div>
            </div>
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">状态</label>
            <USelect v-model="formState.status" :options="statusOptions" />
          </div>
        </div>

        <div class="flex justify-end space-x-3 mt-6">
          <UButton variant="ghost" @click="modalOpen = false">
            取消
          </UButton>
          <UButton type="submit" :loading="submitting">
            {{ editingRoomType ? '保存' : '创建' }}
          </UButton>
        </div>
      </form>
    </UModal>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import type { RoomType, PageResult } from '~/types'

const api = useApi()

const roomTypes = ref<(RoomType & { imageList: string[] })[]>([])
const modalOpen = ref(false)
const editingRoomType = ref<RoomType | null>(null)
const submitting = ref(false)

const formState = reactive({
  name: '',
  price: 0,
  bedType: '',
  capacity: 1,
  description: '',
  images: '',
  imageList: [] as string[],
  status: 1 as number
})

const bedTypeOptions = [
  { label: '单人床', value: 'SINGLE' },
  { label: '双人床', value: 'DOUBLE' },
  { label: '大床', value: 'QUEEN' },
  { label: '特大床', value: 'KING' },
  { label: '双床', value: 'TWIN' }
]

const statusOptions = [
  { label: '上架', value: 1 },
  { label: '下架', value: 0 }
]

const columns = [
  { key: 'images', label: '图片' },
  { key: 'name', label: '房型名称' },
  { key: 'price', label: '价格' },
  { key: 'bedType', label: '床型' },
  { key: 'capacity', label: '容纳人数' },
  { key: 'description', label: '描述' },
  { key: 'status', label: '状态' },
  { key: 'actions', label: '操作' }
]

const parseImages = (imagesStr: string): string[] => {
  if (!imagesStr) return []
  try {
    const parsed = JSON.parse(imagesStr)
    return Array.isArray(parsed) ? parsed : [parsed]
  } catch {
    return [imagesStr]
  }
}

const openModal = (roomType?: RoomType) => {
  if (roomType) {
    editingRoomType.value = roomType
    const imageList = parseImages(roomType.images)
    Object.assign(formState, {
      name: roomType.name,
      price: roomType.price,
      bedType: roomType.bedType,
      capacity: roomType.capacity,
      description: roomType.description,
      images: roomType.images,
      imageList: imageList,
      status: roomType.status
    })
  } else {
    editingRoomType.value = null
    Object.assign(formState, {
      name: '',
      price: 0,
      bedType: '',
      capacity: 1,
      description: '',
      images: '',
      imageList: [],
      status: 1
    })
  }
  modalOpen.value = true
}

const handleImageUpload = async (event: Event) => {
  const target = event.target as HTMLInputElement
  const file = target.files?.[0]
  if (!file) return

  try {
    const response = await api.upload<string>('/upload', file)
    formState.imageList.push(response.data)
    formState.images = JSON.stringify(formState.imageList)
  } catch (error: any) {
    console.error('图片上传失败:', error)
  }
}

const handleSubmit = async () => {
  if (!formState.name) {
    alert('请输入房型名称')
    return
  }
  if (!formState.price || formState.price <= 0) {
    alert('请输入价格，价格必须大于0')
    return
  }
  if (!formState.bedType) {
    alert('请选择床型')
    return
  }
  if (!formState.capacity || formState.capacity < 1) {
    alert('请输入容纳人数，至少容纳1人')
    return
  }
  if (formState.status === undefined || formState.status === null) {
    alert('请选择状态')
    return
  }

  try {
    submitting.value = true
    const submitData = {
      name: formState.name,
      price: formState.price,
      bedType: formState.bedType,
      capacity: formState.capacity,
      description: formState.description,
      images: formState.images,
      status: formState.status
    }
    if (editingRoomType.value) {
      await api.put('/room-types', { id: editingRoomType.value.id, ...submitData })
    } else {
      await api.post('/room-types', submitData)
    }
    modalOpen.value = false
    await loadRoomTypes()
  } catch (error: any) {
    console.error('保存失败:', error)
  } finally {
    submitting.value = false
  }
}

const handleDelete = async (roomType: RoomType) => {
  if (!confirm(`确定要删除房型"${roomType.name}"吗？`)) return
  try {
    await api.del(`/room-types/${roomType.id}`)
    await loadRoomTypes()
  } catch (error: any) {
    console.error('删除失败:', error)
  }
}

const loadRoomTypes = async () => {
  try {
    const response = await api.get<PageResult<RoomType>>('/room-types/page', { pageNum: 1, pageSize: 100 })
    const records = response.data.records || []
    roomTypes.value = records.map(rt => ({
      ...rt,
      imageList: parseImages(rt.images)
    }))
  } catch (error: any) {
    console.error('加载房型失败:', error)
    roomTypes.value = []
  }
}

onMounted(() => {
  loadRoomTypes()
})
</script>
