<template>
  <!-- 图片上传组件 -->
  <div class="image-upload">
    <el-upload
      :action="'#'"
      :http-request="handleUpload"
      :before-upload="beforeUpload"
      list-type="picture-card"
      :file-list="fileList"
      :limit="limit"
      :on-exceed="handleExceed"
      :on-remove="handleRemove"
      accept=".jpg,.jpeg,.png"
    >
      <el-icon><Plus /></el-icon>
    </el-upload>
    <!-- 图片预览 -->
    <el-dialog v-model="previewVisible" title="图片预览" width="600px">
      <img :src="previewUrl" style="width: 100%;" alt="预览" />
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * 图片上传组件
 * 支持多张图片上传，图片预览，统一调用文件上传API
 */
import { ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { uploadFile } from '../api/file'
import { normalizeUploadPath, resolveUploadUrl } from '../utils/file'

const props = defineProps({
  /** 已上传的图片URL列表 */
  modelValue: { type: Array, default: () => [] },
  /** 最大上传数量 */
  limit: { type: Number, default: 5 }
})
const emit = defineEmits(['update:modelValue'])

// 文件列表（Element Upload用）
const fileList = ref([])
// 预览状态
const previewVisible = ref(false)
const previewUrl = ref('')

// 监听外部值变化，同步到文件列表
watch(() => props.modelValue, (urls) => {
  fileList.value = (urls || []).map((url, index) => ({
    name: `image_${index}`,
    url: resolveUploadUrl(url)
  }))
}, { immediate: true })

/** 上传前校验文件类型和大小 */
function beforeUpload(file) {
  const validTypes = ['image/jpeg', 'image/jpg', 'image/png']
  if (!validTypes.includes(file.type)) {
    ElMessage.error('只支持 JPG/PNG 格式图片')
    return false
  }
  if (file.size > 10 * 1024 * 1024) {
    ElMessage.error('图片大小不能超过10MB')
    return false
  }
  return true
}

/** 自定义上传请求 */
async function handleUpload(options) {
  try {
    const res = await uploadFile(options.file)
    const url = res.data
    // 更新文件列表
    const newList = [...props.modelValue, url]
    emit('update:modelValue', newList)
    ElMessage.success('上传成功')
  } catch {
    ElMessage.error('上传失败')
  }
}

/** 超出限制提示 */
function handleExceed() {
  ElMessage.warning(`最多上传${props.limit}张图片`)
}

/** 删除图片 */
function handleRemove(file, uploadFileList) {
  const urls = uploadFileList.map(f => {
    if (f.response) return normalizeUploadPath(f.response)
    return normalizeUploadPath(f.url || '')
  }).filter(Boolean)
  emit('update:modelValue', urls)
}
</script>

<style scoped>
.image-upload :deep(.el-upload--picture-card) {
  width: 100px;
  height: 100px;
}
.image-upload :deep(.el-upload-list--picture-card .el-upload-list__item) {
  width: 100px;
  height: 100px;
}
</style>
