<template>
  <div class="comment-section">
    <div class="section-title">
      <el-icon><ChatDotRound /></el-icon>
      商品留言 <span class="count">{{ total }}</span>
    </div>

    <!-- 输入框 -->
    <div v-if="userStore.isLogin" class="comment-input-area">
      <el-avatar :src="userStore.avatar" :size="38">{{ userStore.nickname?.[0] }}</el-avatar>
      <div class="input-box">
        <el-input v-model="content" type="textarea" :rows="2"
          placeholder="说点什么吧，支持回复哦..." maxlength="500" resize="none" />
        <div class="input-footer">
          <span class="char-tip">{{ content.length }}/500</span>
          <el-button type="primary" size="small" :loading="submitting"
            :disabled="!content.trim()" @click="handleSubmit">
            发布
          </el-button>
        </div>
      </div>
    </div>
    <div v-else class="login-tip" @click="router.push('/login')">
      <el-icon><User /></el-icon> 登录后发表留言
    </div>

    <!-- 评论列表 -->
    <div v-loading="loading" class="comment-list">
      <template v-if="comments.length > 0">
        <div v-for="comment in comments" :key="comment.id" class="comment-item">
          <!-- 主评论 -->
          <div class="comment-main">
            <el-avatar :src="comment.user?.avatar" :size="36">{{ comment.user?.nickname?.[0] }}</el-avatar>
            <div class="comment-body">
              <div class="comment-header">
                <span class="comment-author">{{ comment.user?.nickname }}</span>
                <span class="comment-time">{{ formatTime(comment.createdAt) }}</span>
              </div>
              <div class="comment-content">{{ comment.content }}</div>
              <div class="comment-actions">
                <button class="action-btn" @click="toggleReply(comment)">
                  <el-icon><ChatDotRound /></el-icon>
                  回复 {{ comment.children?.length ? `(${comment.children.length})` : '' }}
                </button>
                <button v-if="canDelete(comment)" class="action-btn danger" @click="handleDelete(comment.id)">
                  <el-icon><Delete /></el-icon> 删除
                </button>
              </div>

              <!-- 子回复 -->
              <div v-if="comment.children?.length" class="reply-list">
                <div v-for="reply in comment.children" :key="reply.id" class="reply-item">
                  <el-avatar :src="reply.user?.avatar" :size="28">{{ reply.user?.nickname?.[0] }}</el-avatar>
                  <div class="reply-body">
                    <span class="reply-author">{{ reply.user?.nickname }}</span>
                    <span class="reply-content">{{ reply.content }}</span>
                    <span class="reply-time">{{ formatTime(reply.createdAt) }}</span>
                    <button v-if="canDelete(reply)" class="action-btn danger small" @click="handleDelete(reply.id)">删除</button>
                  </div>
                </div>
              </div>

              <!-- 回复输入框 -->
              <div v-if="replyingTo === comment.id" class="reply-input">
                <el-input v-model="replyContent" type="textarea" :rows="2"
                  :placeholder="`回复 ${comment.user?.nickname}...`" maxlength="200" resize="none" />
                <div class="reply-actions">
                  <el-button size="small" @click="replyingTo = null">取消</el-button>
                  <el-button size="small" type="primary" :loading="submitting"
                    :disabled="!replyContent.trim()" @click="handleReply(comment.id)">
                    回复
                  </el-button>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div v-if="hasMore" class="load-more">
          <el-button text :loading="loadingMore" @click="loadMore">
            查看更多留言 <el-icon><ArrowDown /></el-icon>
          </el-button>
        </div>
      </template>

      <div v-else-if="!loading" class="empty-comment">
        <el-icon :size="40" color="#ddd"><ChatDotRound /></el-icon>
        <p>还没有留言，来说第一句吧</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { ElMessage } from 'element-plus'
import { ChatDotRound, Delete, User, ArrowDown } from '@element-plus/icons-vue'
import request from '@/api/request'

const props = defineProps({ productId: { type: Number, required: true } })
const router = useRouter()
const userStore = useUserStore()

const comments = ref([])
const total = ref(0)
const loading = ref(false)
const loadingMore = ref(false)
const submitting = ref(false)
const content = ref('')
const replyContent = ref('')
const replyingTo = ref(null)
const page = ref(1)
const pageSize = 10

const hasMore = computed(() => comments.value.length < total.value)

const formatTime = (t) => {
  if (!t) return ''
  const d = new Date(t)
  const now = new Date()
  const diff = (now - d) / 1000
  if (diff < 60) return '刚刚'
  if (diff < 3600) return `${Math.floor(diff / 60)}分钟前`
  if (diff < 86400) return `${Math.floor(diff / 3600)}小时前`
  if (diff < 86400 * 7) return `${Math.floor(diff / 86400)}天前`
  return d.toLocaleDateString('zh-CN')
}

const canDelete = (comment) => {
  return userStore.isLogin && (
    userStore.userInfo?.id === comment.userId ||
    userStore.userInfo?.role === 1
  )
}

const fetchComments = async (append = false) => {
  if (append) loadingMore.value = true
  else loading.value = true
  try {
    const res = await request({ url: `/products/${props.productId}/comments`, method: 'get', params: { page: page.value, size: pageSize } })
    if (append) comments.value.push(...(res.data.list || []))
    else comments.value = res.data.list || []
    total.value = res.data.total || 0
  } finally { loading.value = false; loadingMore.value = false }
}

const handleSubmit = async () => {
  submitting.value = true
  try {
    await request({ url: `/products/${props.productId}/comments`, method: 'post', data: { content: content.value, parentId: 0 } })
    content.value = ''
    page.value = 1
    await fetchComments()
    ElMessage.success('发布成功')
  } finally { submitting.value = false }
}

const toggleReply = (comment) => {
  replyingTo.value = replyingTo.value === comment.id ? null : comment.id
  replyContent.value = ''
}

const handleReply = async (parentId) => {
  submitting.value = true
  try {
    await request({ url: `/products/${props.productId}/comments`, method: 'post', data: { content: replyContent.value, parentId } })
    replyContent.value = ''
    replyingTo.value = null
    page.value = 1
    await fetchComments()
    ElMessage.success('回复成功')
  } finally { submitting.value = false }
}

const handleDelete = async (commentId) => {
  await request({ url: `/products/${props.productId}/comments/${commentId}`, method: 'delete' })
  page.value = 1
  await fetchComments()
  ElMessage.success('删除成功')
}

const loadMore = async () => {
  page.value++
  await fetchComments(true)
}

onMounted(fetchComments)
</script>

<style scoped lang="scss">
.comment-section { margin-top: 24px; }

.section-title {
  display: flex; align-items: center; gap: 8px;
  font-size: 16px; font-weight: 700; color: #1a1a1a;
  margin-bottom: 20px;
  .count { color: #667eea; font-size: 14px; }
}

.comment-input-area {
  display: flex; gap: 12px; margin-bottom: 24px;
  background: #f9f9fb; border-radius: 14px; padding: 14px;
}

.input-box { flex: 1; }
.input-footer {
  display: flex; justify-content: space-between; align-items: center; margin-top: 8px;
  .char-tip { font-size: 12px; color: #ccc; }
}

.login-tip {
  display: flex; align-items: center; gap: 8px;
  padding: 14px 20px; background: #f9f9fb; border-radius: 12px;
  color: #aaa; font-size: 14px; cursor: pointer; margin-bottom: 24px;
  &:hover { background: #f0f0f5; color: #667eea; }
}

.comment-list { display: flex; flex-direction: column; gap: 0; }

.comment-item {
  padding: 16px 0;
  border-bottom: 1px solid #f5f5f5;
  &:last-child { border-bottom: none; }
}

.comment-main { display: flex; gap: 12px; }

.comment-body { flex: 1; }

.comment-header {
  display: flex; align-items: center; gap: 10px; margin-bottom: 6px;
  .comment-author { font-size: 14px; font-weight: 600; color: #1a1a1a; }
  .comment-time { font-size: 12px; color: #bbb; }
}

.comment-content { font-size: 14px; color: #333; line-height: 1.7; margin-bottom: 8px; }

.comment-actions { display: flex; gap: 12px; }

.action-btn {
  display: flex; align-items: center; gap: 4px;
  border: none; background: none; font-size: 12px; color: #aaa;
  cursor: pointer; padding: 2px 0;
  &:hover { color: #667eea; }
  &.danger:hover { color: #f56c6c; }
  &.small { font-size: 11px; }
}

.reply-list {
  margin-top: 12px; background: #f9f9fb; border-radius: 10px; padding: 10px 12px;
  display: flex; flex-direction: column; gap: 10px;
}

.reply-item { display: flex; gap: 8px; align-items: flex-start; }

.reply-body {
  flex: 1; font-size: 13px; line-height: 1.6;
  .reply-author { font-weight: 600; color: #667eea; margin-right: 6px; }
  .reply-content { color: #444; }
  .reply-time { font-size: 11px; color: #ccc; margin-left: 8px; }
}

.reply-input {
  margin-top: 12px; background: #f0f0f5; border-radius: 10px; padding: 10px;
}

.reply-actions { display: flex; justify-content: flex-end; gap: 8px; margin-top: 8px; }

.load-more { text-align: center; padding: 12px 0; }

.empty-comment {
  display: flex; flex-direction: column; align-items: center;
  padding: 40px 0; gap: 12px;
  p { color: #ccc; font-size: 14px; margin: 0; }
}
</style>
