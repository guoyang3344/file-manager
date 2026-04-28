<template>
  <div class="admin-files-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>文件管理</span>
          <div class="header-actions">
            <el-input
              v-model="searchKeyword"
              placeholder="搜索文件名或描述"
              style="width: 250px"
              clearable
              @clear="handleSearch"
              @keyup.enter="handleSearch"
            >
              <template #append>
                <el-button :icon="Search" @click="handleSearch" />
              </template>
            </el-input>
            <el-button
              type="danger"
              :disabled="selectedFiles.length === 0"
              @click="handleBatchDelete"
            >
              <el-icon><Delete /></el-icon>
              批量删除
            </el-button>
          </div>
        </div>
      </template>

      <el-table
        v-loading="loading"
        :data="tableData"
        style="width: 100%"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="50" align="center" />
        <el-table-column prop="id" label="ID" width="80" align="center" />
        <el-table-column prop="userId" label="用户ID" width="80" align="center" />
        <el-table-column prop="originalName" label="文件名" min-width="200">
          <template #default="scope">
            <div class="file-name-cell">
              <el-icon :class="getFileIconClass(scope.row.fileType)">
                <component :is="getFileIcon(scope.row.fileType)" />
              </el-icon>
              <span :title="scope.row.originalName">{{ scope.row.originalName }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="fileType" label="类型" width="100" align="center">
          <template #default="scope">
            <el-tag size="small">{{ scope.row.fileType || '未知' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="fileSize" label="大小" width="120" align="center">
          <template #default="scope">
            {{ formatFileSize(scope.row.fileSize) }}
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" min-width="120" show-overflow-tooltip />
        <el-table-column prop="createTime" label="上传时间" width="180" align="center">
          <template #default="scope">
            {{ formatDate(scope.row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" align="center" fixed="right">
          <template #default="scope">
            <el-button type="danger" link size="small" @click="handleDelete(scope.row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getFilePage, deleteFile, deleteFiles } from '@/api/file'

const loading = ref(false)
const tableData = ref([])
const selectedFiles = ref([])
const searchKeyword = ref('')

const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const formatFileSize = (bytes) => {
  if (!bytes || bytes === 0) return '0 B'
  const k = 1024
  const sizes = ['B', 'KB', 'MB', 'GB', 'TB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i]
}

const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hour = String(date.getHours()).padStart(2, '0')
  const minute = String(date.getMinutes()).padStart(2, '0')
  const second = String(date.getSeconds()).padStart(2, '0')
  return `${year}-${month}-${day} ${hour}:${minute}:${second}`
}

const getFileIcon = (fileType) => {
  const type = (fileType || '').toLowerCase()
  const imageTypes = ['jpg', 'jpeg', 'png', 'gif', 'bmp', 'webp', 'svg']
  const docTypes = ['doc', 'docx', 'txt', 'pdf']
  const videoTypes = ['mp4', 'avi', 'mov', 'wmv', 'mkv', 'flv']
  const audioTypes = ['mp3', 'wav', 'flac', 'aac', 'ogg']
  const zipTypes = ['zip', 'rar', '7z', 'tar', 'gz']

  if (imageTypes.includes(type)) return 'Picture'
  if (docTypes.includes(type)) return 'Document'
  if (videoTypes.includes(type)) return 'VideoCamera'
  if (audioTypes.includes(type)) return 'Microphone'
  if (zipTypes.includes(type)) return 'Folder'
  return 'File'
}

const getFileIconClass = (fileType) => {
  const type = (fileType || '').toLowerCase()
  const imageTypes = ['jpg', 'jpeg', 'png', 'gif', 'bmp', 'webp', 'svg']
  const docTypes = ['doc', 'docx', 'txt', 'pdf']
  const videoTypes = ['mp4', 'avi', 'mov', 'wmv', 'mkv', 'flv']
  const audioTypes = ['mp3', 'wav', 'flac', 'aac', 'ogg']

  if (imageTypes.includes(type)) return 'file-icon image'
  if (docTypes.includes(type)) return 'file-icon doc'
  if (videoTypes.includes(type)) return 'file-icon video'
  if (audioTypes.includes(type)) return 'file-icon audio'
  return 'file-icon default'
}

const loadFileList = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: currentPage.value,
      pageSize: pageSize.value,
      keyword: searchKeyword.value || undefined
    }
    const res = await getFilePage(params)
    if (res.code === 200) {
      tableData.value = res.data.records
      total.value = res.data.total
    }
  } catch (error) {
    console.error('加载文件列表失败', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  currentPage.value = 1
  loadFileList()
}

const handleSelectionChange = (selection) => {
  selectedFiles.value = selection
}

const handleSizeChange = (val) => {
  pageSize.value = val
  loadFileList()
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  loadFileList()
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除文件 "${row.originalName}" 吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await deleteFile(row.id)
      if (res.code === 200) {
        ElMessage.success('删除成功')
        loadFileList()
      }
    } catch (error) {
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

const handleBatchDelete = () => {
  if (selectedFiles.value.length === 0) {
    ElMessage.warning('请先选择要删除的文件')
    return
  }

  ElMessageBox.confirm(`确定要删除选中的 ${selectedFiles.value.length} 个文件吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const ids = selectedFiles.value.map(item => item.id)
      const res = await deleteFiles(ids)
      if (res.code === 200) {
        ElMessage.success('批量删除成功')
        selectedFiles.value = []
        loadFileList()
      }
    } catch (error) {
      ElMessage.error('批量删除失败')
    }
  }).catch(() => {})
}

onMounted(() => {
  loadFileList()
})
</script>

<style scoped>
.admin-files-container {
  width: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 16px;
  font-weight: bold;
}

.header-actions {
  display: flex;
  gap: 15px;
  align-items: center;
}

.file-name-cell {
  display: flex;
  align-items: center;
  gap: 8px;
  overflow: hidden;
}

.file-name-cell span {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.file-icon {
  font-size: 20px;
  flex-shrink: 0;
}

.file-icon.image {
  color: #e6a23c;
}

.file-icon.doc {
  color: #409eff;
}

.file-icon.video {
  color: #67c23a;
}

.file-icon.audio {
  color: #909399;
}

.file-icon.default {
  color: #f56c6c;
}
</style>
