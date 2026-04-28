<template>
  <div class="available-rooms-container">
    <el-card class="header-card">
      <div class="header-content">
        <h3>空房查询</h3>
        <el-button type="primary" @click="refreshData">
          <el-icon><Refresh /></el-icon>
          刷新
        </el-button>
      </div>
    </el-card>

    <el-card class="rooms-card">
      <el-row :gutter="20">
        <el-col :span="6" v-for="room in availableRooms" :key="room.id">
          <el-card shadow="hover" class="room-card">
            <div class="room-header">
              <span class="room-number">{{ room.roomNumber }}</span>
              <el-tag type="success">空闲</el-tag>
            </div>
            <div class="room-info">
              <div class="info-item">
                <span class="label">房间类型:</span>
                <span class="value">{{ room.roomType }}</span>
              </div>
              <div class="info-item">
                <span class="label">楼层:</span>
                <span class="value">{{ room.floor }}楼</span>
              </div>
              <div class="info-item">
                <span class="label">价格:</span>
                <span class="value price">¥{{ room.price?.toFixed(2) }}/天</span>
              </div>
            </div>
            <div class="room-desc" v-if="room.description">
              {{ room.description }}
            </div>
            <div class="room-actions">
              <el-button type="primary" size="small" @click="handleView(room)">
                查看详情
              </el-button>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <el-empty v-if="availableRooms.length === 0 && !loading" description="暂无空闲房间" />
    </el-card>

    <el-dialog v-model="detailVisible" title="房间详情" width="500px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="房间号">{{ currentRoom.roomNumber }}</el-descriptions-item>
        <el-descriptions-item label="房间类型">{{ currentRoom.roomType }}</el-descriptions-item>
        <el-descriptions-item label="楼层">{{ currentRoom.floor }}楼</el-descriptions-item>
        <el-descriptions-item label="价格">¥{{ currentRoom.price?.toFixed(2) }}/天</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag type="success">{{ currentRoom.status }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ currentRoom.createTime }}</el-descriptions-item>
        <el-descriptions-item label="描述" :span="2">{{ currentRoom.description || '暂无描述' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'
import { getAvailableRooms } from '@/api/room'

const loading = ref(false)
const detailVisible = ref(false)
const availableRooms = ref([])
const currentRoom = reactive({
  id: null,
  roomNumber: '',
  roomType: '',
  price: null,
  floor: null,
  status: '',
  description: '',
  createTime: ''
})

const loadData = async () => {
  loading.value = true
  try {
    const res = await getAvailableRooms()
    availableRooms.value = res.data || []
  } catch (error) {
    console.error('获取空房列表失败:', error)
  } finally {
    loading.value = false
  }
}

const refreshData = () => {
  ElMessage.success('刷新成功')
  loadData()
}

const handleView = (room) => {
  Object.assign(currentRoom, room)
  detailVisible.value = true
}

onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
.available-rooms-container {
  .header-card {
    margin-bottom: 20px;

    .header-content {
      display: flex;
      justify-content: space-between;
      align-items: center;

      h3 {
        margin: 0;
        font-size: 18px;
        color: #303133;
      }
    }
  }

  .rooms-card {
    .room-card {
      margin-bottom: 20px;
      transition: transform 0.3s ease, box-shadow 0.3s ease;

      &:hover {
        transform: translateY(-4px);
      }

      .room-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 16px;
        padding-bottom: 12px;
        border-bottom: 1px solid #ebeef5;

        .room-number {
          font-size: 20px;
          font-weight: 600;
          color: #303133;
        }
      }

      .room-info {
        margin-bottom: 12px;

        .info-item {
          display: flex;
          justify-content: space-between;
          margin-bottom: 8px;
          font-size: 14px;

          .label {
            color: #909399;
          }

          .value {
            color: #303133;
            font-weight: 500;

            &.price {
              color: #f56c6c;
              font-size: 16px;
            }
          }
        }
      }

      .room-desc {
        font-size: 13px;
        color: #606266;
        margin-bottom: 16px;
        padding: 8px;
        background-color: #f5f7fa;
        border-radius: 4px;
      }

      .room-actions {
        text-align: center;
      }
    }
  }
}
</style>
