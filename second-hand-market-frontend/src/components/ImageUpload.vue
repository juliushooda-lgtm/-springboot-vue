<template>
  <div class="image-upload">
    <el-upload
      v-model:file-list="fileList"
      :action="uploadUrl"
      :headers="uploadHeaders"
      :on-preview="handlePreview"
      :on-remove="handleRemove"
      :on-success="handleSuccess"
      :on-error="handleError"
      :before-upload="beforeUpload"
      :limit="limit"
      :multiple="multiple"
      list-type="picture-card"
      :disabled="disabled"
    >
      <el-icon><Plus /></el-icon>
    </el-upload>

    <!-- 图片预览对话框 -->
    <el-dialog v-model="dialogVisible" title="图片预览" width="800px">
      <img :src="dialogImageUrl" alt="预览图片" style="width: 100%" />
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const props = defineProps({
  modelValue: {
    type: Array,
    default: () => []
  },
  limit: {
    type: Number,
    default: 9
  },
  multiple: {
    type: Boolean,
    default: true
  },
  disabled: {
    type: Boolean,
    default: false
  },
  maxSize: {
    type: Number,
    default: 5 // MB
  }
})

const emit = defineEmits(['update:modelValue', 'change'])

const uploadUrl = '/api/v1/upload/image'
const uploadHeaders = {
  Authorization: `Bearer ${localStorage.getItem('token')}`
}

const fileList = ref([])
const dialogVisible = ref(false)
const dialogImageUrl = ref('')

// 监听外部传入的值
watch(() => props.modelValue, (newVal) => {
  if (newVal && newVal.length > 0) {
    fileList.value = newVal.map((url, index) => ({
      name: `image-${index}`,
      url: url
    }))
  }
}, { immediate: true })

// 上传前校验
const beforeUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt5M = file.size / 1024 / 1024 < props.maxSize

  if (!isImage) {
    ElMessage.error('只能上传图片文件!')
    return false
  }
  if (!isLt5M) {
    ElMessage.error(`图片大小不能超过 ${props.maxSize}MB!`)
    return false
  }
  return true
}

// 上传成功
const handleSuccess = (response, file) => {
  if (response.code === 200) {
    const imageUrl = response.data.url
    const urls = fileList.value.map(item => item.url || item.response?.data?.url)
    emit('update:modelValue', urls)
    emit('change', urls)
    ElMessage.success('上传成功')
  } else {
    ElMessage.error(response.message || '上传失败')
  }
}

// 上传失败
const handleError = (error) => {
  console.error('上传失败:', error)
  ElMessage.error('上传失败，请重试')
}

// 移除图片
const handleRemove = (file) => {
  const urls = fileList.value
    .filter(item => item.uid !== file.uid)
    .map(item => item.url || item.response?.data?.url)
  emit('update:modelValue', urls)
  emit('change', urls)
}

// 预览图片
const handlePreview = (file) => {
  dialogImageUrl.value = file.url || file.response?.data?.url
  dialogVisible.value = true
}
</script>

<style scoped lang="scss">
.image-upload {
  :deep(.el-upload-list__item) {
    transition: all 0.3s;
  }
  
  :deep(.el-upload-list__item:hover) {
    transform: scale(1.05);
  }
}
</style>
