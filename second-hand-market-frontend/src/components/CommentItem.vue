<template>
  <div class="comment-item">
    <el-avatar :src="comment.user.avatar" :size="40">
      {{ comment.user.nickname[0] }}
    </el-avatar>

    <div class="comment-content">
      <div class="comment-header">
        <span class="username">{{ comment.user.nickname }}</span>
        <span class="time">{{ formatTime(comment.createdAt) }}</span>
      </div>

      <div class="comment-text">{{ comment.content }}</div>

      <div class="comment-actions">
        <el-button text size="small" @click="handleReply">
          <el-icon><ChatDotRound /></el-icon>
          回复
        </el-button>
        <el-button
          v-if="isMyComment"
          text
          size="small"
          type="danger"
          @click="handleDelete"
        >
          <el-icon><Delete /></el-icon>
          删除
        </el-button>
      </div>

      <!-- 子评论 -->
      <div v-if="comment.children && comment.children.length > 0" class="children-comments">
        <CommentItem
          v-for="child in comment.children"
          :key="child.id"
          :comment="child"
          @reply="$emit('reply', child)"
          @delete="$emit('delete', child.id)"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useUserStore } from '@/store/user'
import { ChatDotRound, Delete } from '@element-plus/icons-vue'
import { ElMessageBox } from 'element-plus'

const props = defineProps({
  comment: {
    type: Object,
    required: true
  }
})

const emit = defineEmits(['reply', 'delete'])

const userStore = useUserStore()

const isMyComment = computed(() => {
  return userStore.userId === props.comment.user.id
})

// 格式化时间
const formatTime = (time) => {
  const date = new Date(time)
  const now = new Date()
  const diff = now - date

  const minute = 60 * 1000
  const hour = 60 * minute
  const day = 24 * hour

  if (diff < minute) {
    return '刚刚'
  } else if (diff < hour) {
    return Math.floor(diff / minute) + '分钟前'
  } else if (diff < day) {
    return Math.floor(diff / hour) + '小时前'
  } else if (diff < 7 * day) {
    return Math.floor(diff / day) + '天前'
  } else {
    return date.toLocaleDateString()
  }
}

// 回复
const handleReply = () => {
  emit('reply', props.comment)
}

// 删除
const handleDelete = async () => {
  try {
    await ElMessageBox.confirm('确定要删除这条评论吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    emit('delete', props.comment.id)
  } catch {
    // 取消删除
  }
}
</script>

<style scoped lang="scss">
.comment-item {
  display: flex;
  gap: 12px;
  padding: 16px 0;
  border-bottom: 1px solid #f0f0f0;

  &:last-child {
    border-bottom: none;
  }

  .comment-content {
    flex: 1;
    min-width: 0;

    .comment-header {
      display: flex;
      align-items: center;
      gap: 12px;
      margin-bottom: 8px;

      .username {
        font-size: 14px;
        font-weight: 500;
        color: #303133;
      }

      .time {
        font-size: 12px;
        color: #909399;
      }
    }

    .comment-text {
      font-size: 14px;
      color: #606266;
      line-height: 1.6;
      margin-bottom: 8px;
      word-break: break-word;
    }

    .comment-actions {
      display: flex;
      gap: 16px;

      .el-button {
        padding: 0;
        height: auto;
      }
    }

    .children-comments {
      margin-top: 16px;
      padding-left: 24px;
      border-left: 2px solid #f0f0f0;

      .comment-item {
        padding: 12px 0;
      }
    }
  }
}
</style>
