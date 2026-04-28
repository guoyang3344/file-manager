<template>
  <div class="upload-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>上传文件</span>
        </div>
      </template>
      
      <el-form :model="uploadForm" label-width="100px">
        <el-form-item label="选择文件">
          <el-upload
            class="upload-demo"
            drag
            :auto-upload="false"
            :on-change="handleFileChange"
            :file-list="fileList"
            :limit="1"
            multiple
          >
            <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
            <div class="el-upload__text">
              将文件拖到此处，或<em>点击上传</em>
            </div>
            <template #tip>
              <div class="el-upload__tip">
                支持所有类型文件上传，单个文件大小不超过100MB
              </div>
            </template>
          </el-upload>
        </el-form-item>
        
        <el-form-item label="文件描述">
          <el-input
            v-model="uploadForm.description"
            type="textarea"
            :rows="4"
            placeholder="请输入文件描述或回忆录内容（可选）"
          />
        </el-form-item>
        
        <el-form-item>
          <el-button
            type="primary"
            :loading="uploading"
            :disabled="fileList.length === 0"
            @click="handleUpload"
          >
            开始上传
          </el-button>
          <el-button @click="handleReset">
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <!-- 上传进度 -->
    <el-dialog v-model="showProgress" title="上传进度" width="500px" :close-on-click-modal="false">
      <el-progress
        :percentage="uploadProgress"
        :status="uploadStatus"
        :stroke-width="20"
      />
      <p style="text-align: center; margin-top: 20px;">{{ uploadMessage }}</p>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { uploadFile } from '@/api/file'

const router = useRouter()

const fileList = ref([])
const uploading = ref(false)
const showProgress = ref(false)
const uploadProgress = ref(0)
const uploadStatus = ref('')
const uploadMessage = ref('')

const uploadForm = reactive({
  description: ''
})

const handleFileChange = (uploadFile) => {
  fileList.value = [uploadFile]
}

const handleUpload = async () => {
  if (fileList.value.length === 0) {
    ElMessage.warning('请先选择文件')
    return
  }

  const file = fileList.value[0].raw
  if (!file) {
    ElMessage.warning('文件无效')
    return
  }

  uploading.value = true
  showProgress.value = true
  uploadProgress.value = 0
  uploadStatus.value = ''
  uploadMessage.value = '准备上传...'

  // 模拟进度
  const progressInterval = setInterval(() => {
    if (uploadProgress.value < 90) {
      uploadProgress.value += Math.random() * 10
    }
  }, 200)

  const formData = new FormData()
  formData.append('file', file)
  if (uploadForm.description) {
    formData.append('description', uploadForm.description)
  }

  try {
    uploadMessage.value = '正在上传...'
    const res = await uploadFile(formData)
    
    clearInterval(progressInterval)
    uploadProgress.value = 100
    uploadStatus.value = 'success'
    uploadMessage.value = '上传成功！'
    
    if (res.code === 200) {
      ElMessage.success('文件上传成功')
      
      // 延迟关闭对话框
      setTimeout(() => {
        showProgress.value = false
        // 跳转到我的文件页面
        router.push('/home/my-files')
      }, 1000)
    }
  } catch (error) {
    clearInterval(progressInterval)
    uploadStatus.value = 'exception'
    uploadMessage.value = '上传失败，请重试'
    ElMessage.error('文件上传失败')
  } finally {
    uploading.value = false
  }
}

const handleReset = () => {
  fileList.value = []
  uploadForm.description = ''
}
</script>

<style scoped>
.upload-container {
  max-width: 800px;
}

.card-header {
  font-size: 16px;
  font-weight: bold;
}

.upload-demo {
  width: 100%;
}

.upload-demo :deep(.el-upload-dragger) {
  width: 100%;
  padding: 40px 20px;
}

.upload-demo :deep(.el-icon--upload) {
  font-size: 60px;
  color: #409eff;
}

.upload-demo :deep(.el-upload__text) {
  font-size: 16px;
  margin-top: 20px;
}

.upload-demo :deep(.el-upload__text em) {
  color: #409eff;
  font-style: normal;
}

.upload-demo :deep(.el-upload__tip) {
  color: #999;
  margin-top: 15px;
}
</style>
