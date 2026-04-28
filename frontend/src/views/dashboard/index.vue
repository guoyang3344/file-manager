<template>
  <div class="dashboard-container">
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon icon-blue">
              <el-icon><Folder /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.totalFiles }}</div>
              <div class="stat-label">我的文件数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon icon-green">
              <el-icon><Upload /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ formatFileSize(stats.totalSize) }}</div>
              <div class="stat-label">总占用空间</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon icon-orange">
              <el-icon><Clock /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.recentFiles }}</div>
              <div class="stat-label">近7天上传</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="welcome-card" style="margin-top: 20px;">
      <template #header>
        <div class="card-header">
          <span>欢迎使用文件管理系统</span>
        </div>
      </template>
      <div class="welcome-content">
        <p>您好，{{ userStore.userInfo?.nickname || userStore.userInfo?.username }}！</p>
        <p>这是一个功能完善的文件管理系统，您可以：</p>
        <ul>
          <li>
            <el-button type="primary" text @click="goToUpload">
              <el-icon><Upload /></el-icon>
              上传您的文件回忆录
            </el-button>
          </li>
          <li>
            <el-button type="success" text @click="goToMyFiles">
              <el-icon><FolderOpened /></el-icon>
              查看和管理我的文件
            </el-button>
          </li>
          <li v-if="userStore.isAdmin">
            <el-button type="danger" text @click="goToAdminFiles">
              <el-icon><Setting /></el-icon>
              管理所有用户上传的文件
            </el-button>
          </li>
        </ul>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { getUserFiles } from '@/api/file'

const router = useRouter()
const userStore = useUserStore()

const stats = reactive({
  totalFiles: 0,
  totalSize: 0,
  recentFiles: 0
})

const formatFileSize = (bytes) => {
  if (bytes === 0) return '0 B'
  const k = 1024
  const sizes = ['B', 'KB', 'MB', 'GB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i]
}

const loadStats = async () => {
  try {
    const res = await getUserFiles()
    if (res.code === 200) {
      const files = res.data
      stats.totalFiles = files.length
      stats.totalSize = files.reduce((sum, file) => sum + (file.fileSize || 0), 0)
      
      // 计算近7天的文件
      const sevenDaysAgo = new Date()
      sevenDaysAgo.setDate(sevenDaysAgo.getDate() - 7)
      stats.recentFiles = files.filter(file => {
        const createTime = new Date(file.createTime)
        return createTime >= sevenDaysAgo
      }).length
    }
  } catch (error) {
    console.error('加载统计数据失败', error)
  }
}

const goToUpload = () => {
  router.push('/home/upload')
}

const goToMyFiles = () => {
  router.push('/home/my-files')
}

const goToAdminFiles = () => {
  router.push('/home/admin-files')
}

onMounted(() => {
  userStore.initUserInfo()
  loadStats()
})
</script>

<style scoped>
.dashboard-container {
  padding: 0;
}

.stat-card {
  margin-bottom: 20px;
}

.stat-content {
  display: flex;
  align-items: center;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 20px;
}

.stat-icon .el-icon {
  font-size: 32px;
  color: #fff;
}

.icon-blue {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.icon-green {
  background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
}

.icon-orange {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #333;
}

.stat-label {
  font-size: 14px;
  color: #999;
  margin-top: 5px;
}

.card-header {
  font-size: 16px;
  font-weight: bold;
}

.welcome-content {
  color: #666;
  line-height: 2;
}

.welcome-content p {
  margin: 10px 0;
}

.welcome-content ul {
  list-style: none;
  padding: 0;
  margin: 20px 0;
}

.welcome-content li {
  margin: 10px 0;
}

.welcome-content .el-button {
  font-size: 16px;
}
</style>
