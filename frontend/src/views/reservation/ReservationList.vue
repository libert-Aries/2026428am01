<template>
  <div class="reservation-list-container">
    <el-card class="filter-card">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="客户姓名">
          <el-input
            v-model="queryParams.customerName"
            placeholder="请输入客户姓名"
            clearable
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="客户电话">
          <el-input
            v-model="queryParams.customerPhone"
            placeholder="请输入客户电话"
            clearable
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择状态" clearable>
            <el-option label="已预约" value="已预约" />
            <el-option label="已取消" value="已取消" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            查询
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card">
      <template #header>
        <div class="card-header">
          <span>预约列表</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增预约
          </el-button>
        </div>
      </template>

      <el-table
        v-loading="loading"
        :data="reservationList"
        border
        stripe
        style="width: 100%"
      >
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column prop="reservationNo" label="预约编号" width="180" align="center" />
        <el-table-column prop="roomNumber" label="房间号" width="100" align="center" />
        <el-table-column prop="roomType" label="房间类型" width="100" align="center" />
        <el-table-column prop="customerName" label="客户姓名" width="100" align="center" />
        <el-table-column prop="customerPhone" label="客户电话" width="120" align="center" />
        <el-table-column prop="checkInDate" label="入住日期" width="120" align="center" />
        <el-table-column prop="checkOutDate" label="退房日期" width="120" align="center" />
        <el-table-column prop="deposit" label="押金(元)" width="100" align="center">
          <template #default="scope">
            <span style="color: #f56c6c; font-weight: 500;">
              ¥{{ scope.row.deposit?.toFixed(2) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="scope">
            <el-tag :type="getStatusTagType(scope.row.status)">
              {{ scope.row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" align="center" />
        <el-table-column label="操作" width="320" align="center" fixed="right">
          <template #default="scope">
            <el-button
              v-if="scope.row.status === '已预约'"
              type="primary"
              link
              @click="handleEdit(scope.row)"
            >
              <el-icon><Edit /></el-icon>
              编辑
            </el-button>
            <el-dropdown
              v-if="scope.row.status === '已预约'"
              trigger="click"
              @command="(cmd) => handleCommand(cmd, scope.row)"
            >
              <el-button type="warning" link>
                更多操作
                <el-icon class="el-icon--right"><ArrowDown /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="changeRoom">
                    <el-icon><House /></el-icon>
                    更换房间
                  </el-dropdown-item>
                  <el-dropdown-item command="exchangeRoom">
                    <el-icon><ArrowLeftRight /></el-icon>
                    房间交换
                  </el-dropdown-item>
                  <el-dropdown-item command="updateInfo">
                    <el-icon><EditPen /></el-icon>
                    修改信息
                  </el-dropdown-item>
                  <el-dropdown-item command="cancel" divided>
                    <el-icon><Close /></el-icon>
                    取消预约
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
            <el-button
              v-if="scope.row.status !== '已预约'"
              type="warning"
              link
              @click="handleCancel(scope.row)"
              disabled
            >
              <el-icon><Close /></el-icon>
              取消
            </el-button>
            <el-button type="primary" link @click="handleView(scope.row)">
              <el-icon><View /></el-icon>
              详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="queryParams.pageNum"
        v-model:page-size="queryParams.pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="getReservationList"
        @current-change="getReservationList"
        style="margin-top: 20px; justify-content: flex-end; display: flex;"
      />
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
      >
        <el-form-item label="选择房间" prop="roomId">
          <el-select
            v-model="form.roomId"
            placeholder="请选择房间"
            style="width: 100%"
            @change="handleRoomChange"
          >
            <el-option
              v-for="room in availableRooms"
              :key="room.id"
              :label="`${room.roomNumber} - ${room.roomType} - ¥${room.price}/天`"
              :value="room.id"
            />
          </el-select>
          <div v-if="form.roomId" class="room-info-tip">
            <el-text size="small" type="info">
              房间价格: ¥{{ selectedRoom?.price?.toFixed(2) }}/天，楼层: {{ selectedRoom?.floor }}楼
            </el-text>
          </div>
        </el-form-item>
        <el-form-item label="客户姓名" prop="customerName">
          <el-input v-model="form.customerName" placeholder="请输入客户姓名" />
        </el-form-item>
        <el-form-item label="客户电话" prop="customerPhone">
          <el-input v-model="form.customerPhone" placeholder="请输入客户电话" maxlength="11" />
        </el-form-item>
        <el-form-item label="入住日期" prop="checkInDate">
          <el-date-picker
            v-model="form.checkInDate"
            type="date"
            placeholder="选择入住日期"
            :disabled-date="disabledCheckInDate"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="退房日期" prop="checkOutDate">
          <el-date-picker
            v-model="form.checkOutDate"
            type="date"
            placeholder="选择退房日期"
            :disabled-date="disabledCheckOutDate"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="押金" prop="deposit">
          <el-input-number
            v-model="form.deposit"
            :min="0"
            :precision="2"
            :step="50"
            placeholder="请输入押金"
            style="width: 100%"
          />
          <div class="deposit-tip">
            <el-text size="small" type="info">
              建议收取房费的1-2倍作为押金
            </el-text>
          </div>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input
            v-model="form.remark"
            type="textarea"
            :rows="3"
            placeholder="请输入备注"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" :loading="submitLoading" @click="handleSubmit">
            确定
          </el-button>
        </span>
      </template>
    </el-dialog>

    <el-dialog
      v-model="changeRoomVisible"
      title="更换房间"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="changeRoomRef"
        :model="changeRoomForm"
        :rules="changeRoomRules"
        label-width="100px"
      >
        <el-form-item label="当前房间">
          <el-input :value="`${currentReservation.roomNumber} - ${currentReservation.roomType}`" disabled />
        </el-form-item>
        <el-form-item label="选择房间" prop="newRoomId">
          <el-select
            v-model="changeRoomForm.newRoomId"
            placeholder="请选择新房间"
            style="width: 100%"
          >
            <el-option
              v-for="room in availableRooms"
              :key="room.id"
              :label="`${room.roomNumber} - ${room.roomType} - ¥${room.price}/天`"
              :value="room.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="新押金" prop="newDeposit">
          <el-input-number
            v-model="changeRoomForm.newDeposit"
            :min="0"
            :precision="2"
            :step="50"
            placeholder="请输入新押金"
            style="width: 100%"
          />
          <div class="deposit-tip">
            <el-text size="small" type="info">
              当前押金: ¥{{ currentReservation.deposit?.toFixed(2) }}
            </el-text>
          </div>
        </el-form-item>
        <el-form-item label="更换原因" prop="reason">
          <el-input
            v-model="changeRoomForm.reason"
            type="textarea"
            :rows="3"
            placeholder="请输入更换原因"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="changeRoomVisible = false">取消</el-button>
          <el-button type="primary" :loading="changeRoomLoading" @click="handleChangeRoom">
            确定更换
          </el-button>
        </span>
      </template>
    </el-dialog>

    <el-dialog
      v-model="exchangeRoomVisible"
      title="房间交换"
      width="550px"
      :close-on-click-modal="false"
    >
      <el-descriptions :column="2" border size="small" style="margin-bottom: 20px;">
        <el-descriptions-item label="当前预约">
          <el-tag type="primary">{{ currentReservation.roomNumber }}</el-tag>
          - {{ currentReservation.customerName }}({{ currentReservation.customerPhone }})
        </el-descriptions-item>
        <el-descriptions-item label="入住日期">
          {{ currentReservation.checkInDate }} 至 {{ currentReservation.checkOutDate }}
        </el-descriptions-item>
      </el-descriptions>
      <el-form
        ref="exchangeRoomRef"
        :model="exchangeRoomForm"
        :rules="exchangeRoomRules"
        label-width="120px"
      >
        <el-form-item label="选择交换预约" prop="reservationIdB">
          <el-select
            v-model="exchangeRoomForm.reservationIdB"
            placeholder="请选择要交换的预约"
            style="width: 100%"
          >
            <el-option
              v-for="item in exchangeableReservations"
              :key="item.id"
              :label="`${item.roomNumber} - ${item.customerName}(${item.customerPhone}) - ${item.checkInDate}~${item.checkOutDate}`"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="交换原因" prop="reason">
          <el-input
            v-model="exchangeRoomForm.reason"
            type="textarea"
            :rows="3"
            placeholder="请输入交换原因"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="exchangeRoomVisible = false">取消</el-button>
          <el-button type="primary" :loading="exchangeRoomLoading" @click="handleExchangeRoom">
            确定交换
          </el-button>
        </span>
      </template>
    </el-dialog>

    <el-dialog
      v-model="updateInfoVisible"
      title="修改入住人员信息"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-descriptions :column="2" border size="small" style="margin-bottom: 20px;">
        <el-descriptions-item label="原姓名">{{ currentReservation.customerName }}</el-descriptions-item>
        <el-descriptions-item label="原电话">{{ currentReservation.customerPhone }}</el-descriptions-item>
        <el-descriptions-item label="原押金">¥{{ currentReservation.deposit?.toFixed(2) }}</el-descriptions-item>
        <el-descriptions-item label="房间">{{ currentReservation.roomNumber }}</el-descriptions-item>
      </el-descriptions>
      <el-form
        ref="updateInfoRef"
        :model="updateInfoForm"
        :rules="updateInfoRules"
        label-width="100px"
      >
        <el-form-item label="新姓名" prop="newCustomerName">
          <el-input v-model="updateInfoForm.newCustomerName" placeholder="不修改请留空" />
        </el-form-item>
        <el-form-item label="新电话" prop="newCustomerPhone">
          <el-input v-model="updateInfoForm.newCustomerPhone" placeholder="不修改请留空" maxlength="11" />
        </el-form-item>
        <el-form-item label="新押金" prop="newDeposit">
          <el-input-number
            v-model="updateInfoForm.newDeposit"
            :min="0"
            :precision="2"
            :step="50"
            placeholder="不修改请留空"
            style="width: 100%"
            :controls="false"
          />
        </el-form-item>
        <el-form-item label="修改原因" prop="reason">
          <el-input
            v-model="updateInfoForm.reason"
            type="textarea"
            :rows="3"
            placeholder="请输入修改原因"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="updateInfoVisible = false">取消</el-button>
          <el-button type="primary" :loading="updateInfoLoading" @click="handleUpdateInfo">
            确定修改
          </el-button>
        </span>
      </template>
    </el-dialog>

    <el-dialog v-model="detailVisible" title="预约详情" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="预约编号">{{ currentReservation.reservationNo }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusTagType(currentReservation.status)">
            {{ currentReservation.status }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="房间号">{{ currentReservation.roomNumber }}</el-descriptions-item>
        <el-descriptions-item label="房间类型">{{ currentReservation.roomType }}</el-descriptions-item>
        <el-descriptions-item label="客户姓名">{{ currentReservation.customerName }}</el-descriptions-item>
        <el-descriptions-item label="客户电话">{{ currentReservation.customerPhone }}</el-descriptions-item>
        <el-descriptions-item label="入住日期">{{ currentReservation.checkInDate }}</el-descriptions-item>
        <el-descriptions-item label="退房日期">{{ currentReservation.checkOutDate }}</el-descriptions-item>
        <el-descriptions-item label="押金">
          <span style="color: #f56c6c; font-weight: 500;">
            ¥{{ currentReservation.deposit?.toFixed(2) }}
          </span>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ currentReservation.createTime }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">
          {{ currentReservation.remark || '暂无备注' }}
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Search,
  Refresh,
  Plus,
  Edit,
  Close,
  View,
  ArrowDown,
  House,
  ArrowLeftRight,
  EditPen
} from '@element-plus/icons-vue'
import {
  getReservationPage,
  addReservation,
  updateReservation,
  cancelReservation,
  changeRoom,
  exchangeRoom,
  updateCustomerInfo,
  getExchangeableReservations
} from '@/api/reservation'
import { getAvailableRooms } from '@/api/room'

const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const detailVisible = ref(false)
const changeRoomVisible = ref(false)
const exchangeRoomVisible = ref(false)
const updateInfoVisible = ref(false)
const changeRoomLoading = ref(false)
const exchangeRoomLoading = ref(false)
const updateInfoLoading = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const changeRoomRef = ref(null)
const exchangeRoomRef = ref(null)
const updateInfoRef = ref(null)
const availableRooms = ref([])
const exchangeableReservations = ref([])

const reservationList = ref([])
const total = ref(0)

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  customerName: '',
  customerPhone: '',
  status: ''
})

const defaultForm = {
  id: null,
  roomId: null,
  customerName: '',
  customerPhone: '',
  checkInDate: '',
  checkOutDate: '',
  deposit: null,
  remark: ''
}

const form = reactive({ ...defaultForm })

const currentReservation = reactive({
  id: null,
  reservationNo: '',
  roomId: null,
  roomNumber: '',
  roomType: '',
  customerName: '',
  customerPhone: '',
  checkInDate: '',
  checkOutDate: '',
  deposit: null,
  status: '',
  remark: '',
  createTime: ''
})

const changeRoomForm = reactive({
  reservationId: null,
  newRoomId: null,
  newDeposit: null,
  reason: ''
})

const exchangeRoomForm = reactive({
  reservationIdA: null,
  reservationIdB: null,
  reason: ''
})

const updateInfoForm = reactive({
  reservationId: null,
  newCustomerName: '',
  newCustomerPhone: '',
  newDeposit: null,
  reason: ''
})

const rules = {
  roomId: [
    { required: true, message: '请选择房间', trigger: 'change' }
  ],
  customerName: [
    { required: true, message: '请输入客户姓名', trigger: 'blur' }
  ],
  customerPhone: [
    { required: true, message: '请输入客户电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
  ],
  checkInDate: [
    { required: true, message: '请选择入住日期', trigger: 'change' }
  ],
  checkOutDate: [
    { required: true, message: '请选择退房日期', trigger: 'change' }
  ],
  deposit: [
    { required: true, message: '请输入押金', trigger: 'blur' },
    { type: 'number', min: 0, message: '押金必须大于等于0', trigger: 'blur' }
  ]
}

const changeRoomRules = {
  newRoomId: [
    { required: true, message: '请选择新房间', trigger: 'change' }
  ],
  reason: [
    { required: true, message: '请输入更换原因', trigger: 'blur' }
  ]
}

const exchangeRoomRules = {
  reservationIdB: [
    { required: true, message: '请选择要交换的预约', trigger: 'change' }
  ],
  reason: [
    { required: true, message: '请输入交换原因', trigger: 'blur' }
  ]
}

const updateInfoRules = {
  reason: [
    { required: true, message: '请输入修改原因', trigger: 'blur' }
  ]
}

const dialogTitle = computed(() => isEdit.value ? '编辑预约' : '新增预约')

const selectedRoom = computed(() => {
  return availableRooms.value.find(r => r.id === form.roomId)
})

const getStatusTagType = (status) => {
  const typeMap = {
    '已预约': 'success',
    '已取消': 'danger'
  }
  return typeMap[status] || 'info'
}

const disabledCheckInDate = (time) => {
  return time.getTime() < Date.now() - 8.64e7
}

const disabledCheckOutDate = (time) => {
  if (!form.checkInDate) {
    return time.getTime() < Date.now() - 8.64e7
  }
  const checkInTime = new Date(form.checkInDate).getTime()
  return time.getTime() <= checkInTime
}

const getReservationList = async () => {
  loading.value = true
  try {
    const res = await getReservationPage(queryParams)
    reservationList.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (error) {
    console.error('获取预约列表失败:', error)
  } finally {
    loading.value = false
  }
}

const loadAvailableRooms = async () => {
  try {
    const res = await getAvailableRooms()
    availableRooms.value = res.data || []
  } catch (error) {
    console.error('获取可用房间失败:', error)
  }
}

const loadExchangeableReservations = async (reservationId) => {
  try {
    const res = await getExchangeableReservations(reservationId)
    exchangeableReservations.value = res.data || []
  } catch (error) {
    console.error('获取可交换预约失败:', error)
  }
}

const handleSearch = () => {
  queryParams.pageNum = 1
  getReservationList()
}

const handleReset = () => {
  queryParams.customerName = ''
  queryParams.customerPhone = ''
  queryParams.status = ''
  handleSearch()
}

const resetForm = () => {
  Object.assign(form, defaultForm)
}

const resetChangeRoomForm = () => {
  changeRoomForm.reservationId = null
  changeRoomForm.newRoomId = null
  changeRoomForm.newDeposit = null
  changeRoomForm.reason = ''
}

const resetExchangeRoomForm = () => {
  exchangeRoomForm.reservationIdA = null
  exchangeRoomForm.reservationIdB = null
  exchangeRoomForm.reason = ''
}

const resetUpdateInfoForm = () => {
  updateInfoForm.reservationId = null
  updateInfoForm.newCustomerName = ''
  updateInfoForm.newCustomerPhone = ''
  updateInfoForm.newDeposit = null
  updateInfoForm.reason = ''
}

const handleRoomChange = (roomId) => {
  const room = availableRooms.value.find(r => r.id === roomId)
  if (room && !form.deposit) {
    form.deposit = room.price
  }
}

const handleAdd = () => {
  isEdit.value = false
  resetForm()
  loadAvailableRooms()
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  resetForm()
  loadAvailableRooms()
  Object.assign(form, {
    id: row.id,
    roomId: row.roomId,
    customerName: row.customerName,
    customerPhone: row.customerPhone,
    checkInDate: row.checkInDate,
    checkOutDate: row.checkOutDate,
    deposit: row.deposit,
    remark: row.remark
  })
  dialogVisible.value = true
}

const handleView = (row) => {
  Object.assign(currentReservation, row)
  detailVisible.value = true
}

const handleCancel = (row) => {
  ElMessageBox.confirm(`确定要取消预约编号为 ${row.reservationNo} 的预约吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await cancelReservation(row.id)
      ElMessage.success('取消成功')
      getReservationList()
    } catch (error) {
      console.error('取消失败:', error)
    }
  }).catch(() => {})
}

const handleCommand = (command, row) => {
  Object.assign(currentReservation, row)
  
  switch (command) {
    case 'changeRoom':
      openChangeRoomDialog(row)
      break
    case 'exchangeRoom':
      openExchangeRoomDialog(row)
      break
    case 'updateInfo':
      openUpdateInfoDialog(row)
      break
    case 'cancel':
      handleCancel(row)
      break
  }
}

const openChangeRoomDialog = (row) => {
  resetChangeRoomForm()
  changeRoomForm.reservationId = row.id
  changeRoomForm.newDeposit = row.deposit
  loadAvailableRooms()
  changeRoomVisible.value = true
}

const openExchangeRoomDialog = async (row) => {
  resetExchangeRoomForm()
  exchangeRoomForm.reservationIdA = row.id
  await loadExchangeableReservations(row.id)
  exchangeRoomVisible.value = true
}

const openUpdateInfoDialog = (row) => {
  resetUpdateInfoForm()
  updateInfoForm.reservationId = row.id
  updateInfoVisible.value = true
}

const handleChangeRoom = async () => {
  if (!changeRoomRef.value) return
  
  await changeRoomRef.value.validate(async (valid) => {
    if (valid) {
      changeRoomLoading.value = true
      try {
        await changeRoom(changeRoomForm)
        ElMessage.success('更换成功')
        changeRoomVisible.value = false
        getReservationList()
      } catch (error) {
        console.error('更换房间失败:', error)
      } finally {
        changeRoomLoading.value = false
      }
    }
  })
}

const handleExchangeRoom = async () => {
  if (!exchangeRoomRef.value) return
  
  await exchangeRoomRef.value.validate(async (valid) => {
    if (valid) {
      exchangeRoomLoading.value = true
      try {
        await exchangeRoom(exchangeRoomForm)
        ElMessage.success('交换成功')
        exchangeRoomVisible.value = false
        getReservationList()
      } catch (error) {
        console.error('交换房间失败:', error)
      } finally {
        exchangeRoomLoading.value = false
      }
    }
  })
}

const handleUpdateInfo = async () => {
  if (!updateInfoRef.value) return
  
  await updateInfoRef.value.validate(async (valid) => {
    if (valid) {
      const hasChange = updateInfoForm.newCustomerName || updateInfoForm.newCustomerPhone || 
                        updateInfoForm.newDeposit !== null
      if (!hasChange) {
        ElMessage.warning('请至少修改一项信息')
        return
      }
      
      updateInfoLoading.value = true
      try {
        await updateCustomerInfo(updateInfoForm)
        ElMessage.success('修改成功')
        updateInfoVisible.value = false
        getReservationList()
      } catch (error) {
        console.error('修改信息失败:', error)
      } finally {
        updateInfoLoading.value = false
      }
    }
  })
}

const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        if (isEdit.value) {
          await updateReservation(form)
          ElMessage.success('更新成功')
        } else {
          await addReservation(form)
          ElMessage.success('预约成功')
        }
        dialogVisible.value = false
        getReservationList()
      } catch (error) {
        console.error('提交失败:', error)
      } finally {
        submitLoading.value = false
      }
    }
  })
}

onMounted(() => {
  getReservationList()
})
</script>

<style lang="scss" scoped>
.reservation-list-container {
  .filter-card,
  .table-card {
    margin-bottom: 20px;
  }

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .room-info-tip {
    margin-top: 8px;
  }

  .deposit-tip {
    margin-top: 8px;
  }
}
</style>
