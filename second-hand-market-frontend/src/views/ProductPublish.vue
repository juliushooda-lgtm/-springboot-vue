<template>
  <div class="publish-page">
    <div class="container">
      <div class="publish-header">
        <h1>发布闲置商品</h1>
        <p>让你的闲置物品找到新主人</p>
      </div>

      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="120px"
        class="publish-form"
      >
        <!-- 商品图片 -->
        <el-form-item label="商品图片" prop="images" required>
          <ImageUpload
            v-model="form.images"
            :limit="9"
            :max-size="5"
            @change="handleImagesChange"
          />
          <div class="form-tip">
            最多上传9张图片，每张不超过5MB，第一张为主图
          </div>
        </el-form-item>

        <!-- 商品标题 -->
        <el-form-item label="商品标题" prop="title">
          <el-input
            v-model="form.title"
            placeholder="请输入商品标题，简洁明了"
            maxlength="100"
            show-word-limit
            clearable
          />
        </el-form-item>

        <!-- 商品分类 -->
        <el-form-item label="商品分类" prop="categoryId">
          <el-select
            v-model="form.categoryId"
            placeholder="请选择商品分类"
            style="width: 100%"
          >
            <el-option
              v-for="category in categories"
              :key="category.id"
              :label="category.name"
              :value="category.id"
            />
          </el-select>
        </el-form-item>

        <!-- 新旧程度 -->
        <el-form-item label="新旧程度" prop="conditionType">
          <el-radio-group v-model="form.conditionType">
            <el-radio :label="1">全新</el-radio>
            <el-radio :label="2">几乎全新</el-radio>
            <el-radio :label="3">轻微使用</el-radio>
            <el-radio :label="4">明显使用</el-radio>
          </el-radio-group>
        </el-form-item>

        <!-- 价格信息 -->
        <el-form-item label="出售价格" prop="price">
          <el-input-number
            v-model="form.price"
            :min="0.01"
            :max="999999"
            :precision="2"
            :step="1"
            controls-position="right"
            style="width: 200px"
          />
          <span class="price-unit">元</span>
        </el-form-item>

        <el-form-item label="原价" prop="originalPrice">
          <el-input-number
            v-model="form.originalPrice"
            :min="0"
            :max="999999"
            :precision="2"
            :step="1"
            controls-position="right"
            style="width: 200px"
          />
          <span class="price-unit">元（选填）</span>
        </el-form-item>

        <!-- 库存数量 -->
        <el-form-item label="库存数量" prop="stock">
          <el-input-number
            v-model="form.stock"
            :min="1"
            :max="9999"
            controls-position="right"
            style="width: 200px"
          />
          <span class="price-unit">件</span>
        </el-form-item>

        <!-- 所在地 -->
        <el-form-item label="所在地" prop="location">
          <el-input
            v-model="form.location"
            placeholder="请输入所在地，如：北京市朝阳区"
            maxlength="50"
            clearable
          />
        </el-form-item>

        <!-- 商品描述 -->
        <el-form-item label="商品描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="8"
            placeholder="请详细描述商品的使用情况、购买时间、转手原因等信息"
            maxlength="2000"
            show-word-limit
          />
        </el-form-item>

        <!-- 操作按钮 -->
        <el-form-item>
          <div class="form-actions">
            <el-button @click="handleCancel">取消</el-button>
            <el-button type="primary" :loading="submitting" @click="handleSubmit">
              {{ submitting ? '发布中...' : '立即发布' }}
            </el-button>
          </div>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import ImageUpload from '@/components/ImageUpload.vue'
import { publishProduct } from '@/api/product'

const router = useRouter()
const formRef = ref(null)
const submitting = ref(false)

// 分类列表
const categories = ref([
  { id: 1, name: '数码产品' },
  { id: 2, name: '图书音像' },
  { id: 3, name: '服装鞋包' },
  { id: 4, name: '家居生活' },
  { id: 5, name: '运动户外' },
  { id: 6, name: '其他' }
])

// 表单数据
const form = reactive({
  images: [],
  title: '',
  categoryId: null,
  conditionType: 2,
  price: null,
  originalPrice: null,
  stock: 1,
  location: '',
  description: ''
})

// 表单验证规则
const rules = {
  images: [
    { required: true, message: '请上传商品图片', trigger: 'change' },
    {
      validator: (rule, value, callback) => {
        if (value.length === 0) {
          callback(new Error('请至少上传一张商品图片'))
        } else {
          callback()
        }
      },
      trigger: 'change'
    }
  ],
  title: [
    { required: true, message: '请输入商品标题', trigger: 'blur' },
    { min: 5, max: 100, message: '标题长度在 5 到 100 个字符', trigger: 'blur' }
  ],
  categoryId: [
    { required: true, message: '请选择商品分类', trigger: 'change' }
  ],
  conditionType: [
    { required: true, message: '请选择新旧程度', trigger: 'change' }
  ],
  price: [
    { required: true, message: '请输入出售价格', trigger: 'blur' },
    { type: 'number', min: 0.01, message: '价格必须大于0', trigger: 'blur' }
  ],
  stock: [
    { required: true, message: '请输入库存数量', trigger: 'blur' },
    { type: 'number', min: 1, message: '库存必须大于0', trigger: 'blur' }
  ],
  location: [
    { required: true, message: '请输入所在地', trigger: 'blur' }
  ],
  description: [
    { required: true, message: '请输入商品描述', trigger: 'blur' },
    { min: 10, max: 2000, message: '描述长度在 10 到 2000 个字符', trigger: 'blur' }
  ]
}

// 图片改变
const handleImagesChange = (images) => {
  form.images = images
}

// 提交表单
const handleSubmit = async () => {
  try {
    // 验证表单
    await formRef.value.validate()

    submitting.value = true

    // 提交数据
    const data = {
      ...form,
      mainImage: form.images[0] // 第一张图片作为主图
    }

    await publishProduct(data)

    ElMessage.success('发布成功！')
    
    // 跳转到我的发布页面
    setTimeout(() => {
      router.push('/my-products')
    }, 1000)
  } catch (error) {
    console.error('发布失败:', error)
    if (error.errors) {
      // 表单验证失败
      ElMessage.error('请完善表单信息')
    } else {
      ElMessage.error('发布失败，请重试')
    }
  } finally {
    submitting.value = false
  }
}

// 取消
const handleCancel = () => {
  router.back()
}
</script>

<style scoped lang="scss">
.publish-page {
  min-height: 100vh;
  background: #f5f7fa;
  padding: 40px 0;
}

.container {
  max-width: 900px;
  margin: 0 auto;
  padding: 0 24px;
}

.publish-header {
  text-align: center;
  margin-bottom: 40px;

  h1 {
    font-size: 32px;
    font-weight: 600;
    color: #303133;
    margin: 0 0 12px;
  }

  p {
    font-size: 16px;
    color: #909399;
    margin: 0;
  }
}

.publish-form {
  background: #fff;
  border-radius: 12px;
  padding: 40px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);

  .form-tip {
    margin-top: 8px;
    font-size: 13px;
    color: #909399;
    line-height: 1.5;
  }

  .price-unit {
    margin-left: 12px;
    color: #606266;
  }

  .form-actions {
    display: flex;
    justify-content: center;
    gap: 16px;
    margin-top: 32px;

    .el-button {
      min-width: 120px;
    }
  }

  :deep(.el-form-item__label) {
    font-weight: 500;
  }

  :deep(.el-textarea__inner) {
    font-family: inherit;
  }
}

@media (max-width: 768px) {
  .publish-form {
    padding: 24px 16px;
  }

  .publish-header h1 {
    font-size: 24px;
  }
}
</style>
