<template>
  <el-container class="app-container">
    <el-header class="app-header">
      <div class="logo">
        <el-icon size="24"><OfficeBuilding /></el-icon>
        <span>酒店客房管理系统</span>
      </div>
      <div class="header-right">
        <el-dropdown>
          <span class="user-info">
            <el-avatar :size="32" icon="UserFilled" />
            <span class="username">管理员</span>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item>个人信息</el-dropdown-item>
              <el-dropdown-item divided>退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </el-header>
    <el-container>
      <el-aside width="220px" class="app-aside">
        <el-menu
          :default-active="activeMenu"
          class="aside-menu"
          router
        >
          <el-menu-item index="/">
            <el-icon><HomeFilled /></el-icon>
            <span>首页</span>
          </el-menu-item>
          <el-sub-menu index="room">
            <template #title>
              <el-icon><OfficeBuilding /></el-icon>
              <span>客房管理</span>
            </template>
            <el-menu-item index="/room/list">
              <span>客房列表</span>
            </el-menu-item>
            <el-menu-item index="/room/available">
              <span>空房查询</span>
            </el-menu-item>
          </el-sub-menu>
          <el-menu-item index="/reservation/list">
            <el-icon><Calendar /></el-icon>
            <span>预约管理</span>
          </el-menu-item>
        </el-menu>
      </el-aside>
      <el-main class="app-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { HomeFilled, OfficeBuilding, UserFilled, Calendar } from '@element-plus/icons-vue'

const route = useRoute()

const activeMenu = computed(() => {
  return route.path
})
</script>

<style lang="scss" scoped>
.app-container {
  height: 100vh;
}

.app-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: linear-gradient(135deg, #409eff 0%, #67c23a 100%);
  color: #fff;
  padding: 0 20px;

  .logo {
    display: flex;
    align-items: center;
    gap: 10px;
    font-size: 20px;
    font-weight: 600;
  }

  .header-right {
    display: flex;
    align-items: center;

    .user-info {
      display: flex;
      align-items: center;
      gap: 8px;
      cursor: pointer;

      .username {
        font-size: 14px;
      }
    }
  }
}

.app-aside {
  background-color: #304156;

  .aside-menu {
    border-right: none;
    background-color: #304156;
  }

  :deep(.el-menu-item) {
    background-color: #304156;
    color: #bfcbd9;

    &:hover {
      background-color: #263445;
    }

    &.is-active {
      background-color: #409eff;
      color: #fff;
    }
  }

  :deep(.el-sub-menu__title) {
    color: #bfcbd9;

    &:hover {
      background-color: #263445;
    }
  }

  :deep(.el-menu--inline) {
    background-color: #1f2d3d;

    .el-menu-item {
      background-color: #1f2d3d;
    }
  }
}

.app-main {
  background-color: #f0f2f5;
  padding: 20px;
}
</style>
