<template>
  <div class="home-container">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #409eff, #66b1ff);">
              <el-icon size="32"><OfficeBuilding /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.totalRooms }}</div>
              <div class="stat-label">总房间数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #67c23a, #85ce61);">
              <el-icon size="32"><CircleCheck /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.availableRooms }}</div>
              <div class="stat-label">空房数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #e6a23c, #ebb563);">
              <el-icon size="32"><User /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.occupiedRooms }}</div>
              <div class="stat-label">已入住</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #f56c6c, #f78989);">
              <el-icon size="32"><Tools /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.maintenanceRooms }}</div>
              <div class="stat-label">维护中</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="welcome-card" shadow="never">
      <div class="welcome-content">
        <h2>欢迎使用酒店客房管理系统</h2>
        <p>本系统基于 Spring Boot + Vue3 开发，提供完整的客房管理功能。</p>
        <div class="quick-actions">
          <el-button type="primary" @click="router.push('/room/list')">
            <el-icon><List /></el-icon>
            查看客房列表
          </el-button>
          <el-button type="success" @click="router.push('/room/available')">
            <el-icon><Search /></el-icon>
            查询空房
          </el-button>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { 
  OfficeBuilding, 
  CircleCheck, 
  User, 
  Tools,
  List,
  Search
} from '@element-plus/icons-vue'
import { getRoomPage, getAvailableRooms } from '@/api/room'

const router = useRouter()

const stats = ref({
  totalRooms: 0,
  availableRooms: 0,
  occupiedRooms: 0,
  maintenanceRooms: 0
})

const loadStats = async () => {
  try {
    const res = await getRoomPage({ pageNum: 1, pageSize: 1000 })
    const rooms = res.data?.records || []
    
    stats.value.totalRooms = res.data?.total || 0
    stats.value.availableRooms = rooms.filter(r => r.status === '空闲').length
    stats.value.occupiedRooms = rooms.filter(r => r.status === '已入住').length
    stats.value.maintenanceRooms = rooms.filter(r => r.status === '维护中').length
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

onMounted(() => {
  loadStats()
})
</script>

<style lang="scss" scoped>
.home-container {
  .stat-card {
    margin-bottom: 20px;

    .stat-content {
      display: flex;
      align-items: center;
      gap: 20px;

      .stat-icon {
        width: 64px;
        height: 64px;
        border-radius: 12px;
        display: flex;
        align-items: center;
        justify-content: center;
        color: #fff;
      }

      .stat-info {
        .stat-value {
          font-size: 28px;
          font-weight: 600;
          color: #303133;
        }

        .stat-label {
          font-size: 14px;
          color: #909399;
          margin-top: 4px;
        }
      }
    }
  }

  .welcome-card {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    color: #fff;
    border: none;

    .welcome-content {
      text-align: center;
      padding: 20px;

      h2 {
        margin-bottom: 16px;
        font-size: 24px;
      }

      p {
        margin-bottom: 24px;
        opacity: 0.9;
      }

      .quick-actions {
        display: flex;
        justify-content: center;
        gap: 16px;

        .el-button {
          font-size: 16px;
          padding: 12px 24px;

          .el-icon {
            margin-right: 8px;
          }
        }
      }
    }
  }
}
</style>
