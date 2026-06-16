export type UserRole = 'ADMIN' | 'MANAGER' | 'RECEPTION' | 'CLEANER'

export type RoomStatus = 'AVAILABLE' | 'OCCUPIED' | 'CLEANING' | 'MAINTENANCE'

export type BookingStatus = 'PENDING' | 'CHECKED_IN' | 'CHECKED_OUT' | 'CANCELLED'

export type CleaningTaskStatus = 'PENDING' | 'IN_PROGRESS' | 'COMPLETED' | 'CANCELLED'

export type CleaningTaskType = 'CHECKOUT' | 'DAILY' | 'SPECIAL'

export interface User {
  id: number
  username: string
  name: string
  phone: string
  role: UserRole
  status: number
  createdAt: string
  updatedAt: string
}

export interface LoginRequest {
  username: string
  password: string
}

export interface LoginResponse {
  token: string
  user: User
}

export interface RoomType {
  id: number
  name: string
  price: number
  bedType: string
  capacity: number
  description: string
  images: string
  status: number
  createdAt: string
  updatedAt: string
}

export interface Room {
  id: number
  roomNo: string
  floor: number
  roomTypeId: number
  roomType?: RoomType
  status: RoomStatus
  remark: string
  createdAt: string
  updatedAt: string
}

export interface Booking {
  id: number
  bookingNo: string
  roomId: number
  room?: Room
  guestName: string
  guestPhone: string
  guestIdCard: string
  checkinDate: string
  checkoutDate: string
  days: number
  totalAmount: number
  deposit: number
  status: BookingStatus
  tags: string
  remark: string
  unitPrice: number
  createdBy: number
  createdAt: string
  updatedAt: string
}

export interface Checkin {
  id: number
  bookingId: number
  booking?: Booking
  roomId: number
  room?: Room
  guestName: string
  guestPhone: string
  guestIdCard: string
  actualCheckin: string
  expectedCheckout: string
  deposit: number
  remark: string
  createdBy: number
  createdAt: string
  updatedAt: string
}

export interface Checkout {
  id: number
  bookingId: number
  booking?: Booking
  checkinId: number
  checkin?: Checkin
  roomId: number
  room?: Room
  actualCheckout: string
  days: number
  roomCharge: number
  extraCharge: number
  totalAmount: number
  depositRefund: number
  paymentMethod: string
  remark: string
  createdBy: number
  createdAt: string
}

export interface CleaningTask {
  id: number
  taskNo: string
  roomId: number
  room?: Room
  bookingId: number
  booking?: Booking
  cleanerId: number
  cleaner?: User
  taskType: CleaningTaskType
  status: CleaningTaskStatus
  priority: 'LOW' | 'NORMAL' | 'HIGH'
  assignedAt: string
  startedAt?: string
  completedAt?: string
  remark: string
  createdBy: number
  createdAt: string
  updatedAt: string
}

export interface ApiResponse<T = any> {
  code: number
  message: string
  data: T
}

export interface PageResult<T> {
  records: T[]
  total: number
  size: number
  current: number
  pages: number
}

export interface StatisticsData {
  totalRooms: number
  availableRooms: number
  occupiedRooms: number
  cleaningRooms: number
  maintenanceRooms: number
  todayCheckins: number
  todayCheckouts: number
  pendingBookings: number
  pendingCleaningTasks: number
}

export interface RoomStatusCount {
  status: RoomStatus
  count: number
}

export interface ExtendStayRequest {
  checkinId: number
  newExpectedCheckout: string
}

export interface CheckoutRequest {
  checkinId: number
  extraCharge?: number
  paymentMethod?: string
  remark?: string
}
