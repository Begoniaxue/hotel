<template>
  <div class="page-container">
    <div class="page-header">
      <h1 class="page-title">用户管理</h1>
      <UButton @click="openModal()">
        新增用户
      </UButton>
    </div>

    <UCard class="table-fixed-actions">
      <UTable :rows="users" :columns="columns">
        <template #role-data="{ row }">
          <UBadge :color="getRoleColor(row.role)" variant="solid">
            {{ getRoleLabel(row.role) }}
          </UBadge>
        </template>
        <template #status-data="{ row }">
          <UBadge :variant="row.status === 1 ? 'solid' : 'outline'" :color="row.status === 1 ? 'green' : 'gray'">
            {{ row.status === 1 ? '启用' : '禁用' }}
          </UBadge>
        </template>
        <template #actions-data="{ row }">
          <div class="flex space-x-2">
            <UButton size="sm" variant="ghost" @click="openModal(row)">
              编辑
            </UButton>
            <UButton 
              size="sm" 
              variant="ghost" 
              :color="row.status === 1 ? 'orange' : 'green'"
              @click="handleToggleStatus(row)"
            >
              {{ row.status === 1 ? '禁用' : '启用' }}
            </UButton>
            <UButton size="sm" variant="ghost" color="red" @click="handleDelete(row)">
              删除
            </UButton>
          </div>
        </template>
      </UTable>
      <div v-if="users.length === 0" class="text-center py-8 text-gray-500">
        暂无用户数据
      </div>
    </UCard>

    <UModal v-model="modalOpen" :title="editingUser ? '编辑用户' : '新增用户'">
      <form @submit.prevent="handleSubmit">
        <div class="space-y-4">
          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">用户名</label>
            <UInput v-model="formState.username" placeholder="请输入用户名" :disabled="!!editingUser" />
          </div>

          <div v-if="!editingUser">
            <label class="block text-sm font-medium text-gray-700 mb-1">密码</label>
            <UInput v-model="formState.password" type="password" placeholder="请输入密码" />
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">姓名</label>
            <UInput v-model="formState.name" placeholder="请输入姓名" />
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">联系电话</label>
            <UInput v-model="formState.phone" placeholder="请输入联系电话" />
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">角色</label>
            <USelect v-model="formState.role" :options="roleOptions" />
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
            {{ editingUser ? '保存' : '创建' }}
          </UButton>
        </div>
      </form>
    </UModal>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import type { User, UserRole, PageResult } from '~/types'

const api = useApi()

const users = ref<User[]>([])
const modalOpen = ref(false)
const editingUser = ref<User | null>(null)
const submitting = ref(false)

const formState = reactive({
  username: '',
  password: '',
  name: '',
  phone: '',
  role: 'RECEPTION' as UserRole,
  status: 1 as number
})

const roleOptions = [
  { label: '管理员', value: 'ADMIN' },
  { label: '店长', value: 'MANAGER' },
  { label: '前台', value: 'RECEPTION' },
  { label: '保洁', value: 'CLEANER' }
]

const statusOptions = [
  { label: '启用', value: 1 },
  { label: '禁用', value: 0 }
]

const columns = [
  { key: 'username', label: '用户名' },
  { key: 'name', label: '姓名' },
  { key: 'phone', label: '联系电话' },
  { key: 'role', label: '角色' },
  { key: 'status', label: '状态' },
  { key: 'createdAt', label: '创建时间' },
  { key: 'actions', label: '操作' }
]

const getRoleLabel = (role: UserRole) => {
  const labels: Record<UserRole, string> = {
    ADMIN: '管理员',
    MANAGER: '店长',
    RECEPTION: '前台',
    CLEANER: '保洁'
  }
  return labels[role] || role
}

const getRoleColor = (role: UserRole) => {
  const colors: Record<UserRole, 'red' | 'blue' | 'green' | 'yellow'> = {
    ADMIN: 'red',
    MANAGER: 'blue',
    RECEPTION: 'green',
    CLEANER: 'yellow'
  }
  return colors[role] || 'gray'
}

const openModal = (user?: User) => {
  if (user) {
    editingUser.value = user
    Object.assign(formState, {
      username: user.username,
      password: '',
      name: user.name,
      phone: user.phone,
      role: user.role,
      status: user.status
    })
  } else {
    editingUser.value = null
    Object.assign(formState, {
      username: '',
      password: '',
      name: '',
      phone: '',
      role: 'RECEPTION' as UserRole,
      status: 1
    })
  }
  modalOpen.value = true
}

const handleSubmit = async () => {
  if (!editingUser.value && !formState.username.trim()) {
    alert('请输入用户名')
    return
  }
  if (!editingUser.value && !formState.password.trim()) {
    alert('请输入密码')
    return
  }
  if (!editingUser.value && formState.password.trim().length < 6) {
    alert('密码至少6位')
    return
  }
  if (!formState.name.trim()) {
    alert('请输入姓名')
    return
  }
  if (!formState.phone.trim()) {
    alert('请输入联系电话')
    return
  }
  if (!formState.role) {
    alert('请选择角色')
    return
  }
  if (formState.status === undefined || formState.status === null) {
    alert('请选择状态')
    return
  }

  try {
    submitting.value = true
    if (editingUser.value) {
      await api.put('/users', {
        id: editingUser.value.id,
        name: formState.name,
        phone: formState.phone,
        role: formState.role,
        status: formState.status
      })
    } else {
      await api.post('/users', formState)
    }
    modalOpen.value = false
    await loadUsers()
  } catch (error: any) {
    console.error('保存失败:', error)
  } finally {
    submitting.value = false
  }
}

const handleToggleStatus = async (user: User) => {
  const newStatus = user.status === 1 ? 0 : 1
  const action = newStatus === 1 ? '启用' : '禁用'
  if (!confirm(`确定要${action}用户"${user.name}"吗？`)) return
  try {
    await api.put('/users', { id: user.id, status: newStatus })
    await loadUsers()
  } catch (error: any) {
    console.error(`${action}失败:`, error)
  }
}

const handleDelete = async (user: User) => {
  if (!confirm(`确定要删除用户"${user.name}"吗？`)) return
  try {
    await api.del(`/users/${user.id}`)
    await loadUsers()
  } catch (error: any) {
    console.error('删除失败:', error)
  }
}

const loadUsers = async () => {
  try {
    const response = await api.get<PageResult<User>>('/users/page', { pageNum: 1, pageSize: 100 })
    users.value = response.data.records || []
  } catch (error: any) {
    console.error('加载用户失败:', error)
    users.value = []
  }
}

onMounted(() => {
  loadUsers()
})
</script>
