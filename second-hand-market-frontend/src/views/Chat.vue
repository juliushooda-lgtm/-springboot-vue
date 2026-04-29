<template>
  <div class="chat-page">
    <!-- 左侧会话列表 -->
    <div class="chat-sidebar">
      <div class="sidebar-header">
        <h3>消息</h3>
        <el-badge :value="totalUnread" :hidden="!totalUnread" class="unread-badge">
          <el-icon :size="20"><Bell /></el-icon>
        </el-badge>
      </div>

      <div v-if="conversations.length === 0 && !loadingConv" class="empty-conv">
        <el-icon :size="40"><ChatDotRound /></el-icon>
        <p>暂无消息</p>
      </div>

      <div v-loading="loadingConv" class="conv-list">
        <div
          v-for="conv in conversations"
          :key="conv.peerId"
          class="conv-item"
          :class="{ active: activePeerId === conv.peerId }"
          @click="openChat(conv.peerId)"
        >
          <el-avatar :src="conv.peer_avatar" :size="44">{{ conv.peer_nickname?.[0] }}</el-avatar>
          <div class="conv-info">
            <div class="conv-name">{{ conv.peer_nickname }}</div>
            <div class="conv-last">{{ conv.isMine ? '我：' : '' }}{{ conv.content }}</div>
          </div>
          <div class="conv-meta">
            <span class="conv-time">{{ formatTime(conv.created_at) }}</span>
            <el-badge v-if="!conv.isMine && !conv.is_read" is-dot class="unread-dot" />
          </div>
        </div>
      </div>
    </div>

    <!-- 右侧聊天区 -->
    <div class="chat-main">
      <!-- 未选择会话 -->
      <div v-if="!activePeerId" class="chat-empty">
        <el-icon :size="80" color="#ddd"><ChatDotRound /></el-icon>
        <p>选择一个会话开始聊天</p>
        <el-button @click="router.push('/')">去逛逛</el-button>
      </div>

      <template v-else>
        <!-- 聊天头部 -->
        <div class="chat-header">
          <el-avatar :src="peerInfo?.avatar" :size="36">{{ peerInfo?.nickname?.[0] }}</el-avatar>
          <div class="peer-info">
            <span class="peer-name">{{ peerInfo?.nickname }}</span>
            <span class="peer-credit">信誉分 {{ peerInfo?.creditScore }}</span>
          </div>
          <button class="close-btn" @click="activePeerId = null"><el-icon><Close /></el-icon></button>
        </div>

        <!-- 消息列表 -->
        <div ref="msgListRef" class="msg-list" v-loading="loadingMsg">
          <div v-if="messages.length === 0 && !loadingMsg" class="msg-empty">
            <p>发送第一条消息吧 👋</p>
          </div>

          <div v-for="msg in messages" :key="msg.id"
            class="msg-item" :class="{ mine: msg.isMine }">
            <el-avatar v-if="!msg.isMine" :src="msg.from_avatar" :size="34">
              {{ msg.from_nickname?.[0] }}
            </el-avatar>
            <div class="msg-bubble">
              <div class="bubble-content">{{ msg.content }}</div>
              <div class="bubble-time">{{ formatFullTime(msg.created_at) }}</div>
            </div>
            <el-avatar v-if="msg.isMine" :src="userStore.avatar" :size="34">
              {{ userStore.nickname?.[0] }}
            </el-avatar>
          </div>
        </div>

        <!-- 输入框 -->
        <div class="chat-input">
          <el-input
            v-model="inputContent"
            type="textarea"
            :rows="3"
            placeholder="输入消息，Enter 发送，Shift+Enter 换行"
            resize="none"
            @keydown.enter.exact.prevent="handleSend"
          />
          <div class="input-actions">
            <span class="char-count">{{ inputContent.length }}/500</span>
            <el-button type="primary" :loading="sending" @click="handleSend"
              :disabled="!inputContent.trim()">
              发送
            </el-button>
          </div>
        </div>
      </template>
    </div>
  </div>
</template>

<script setup>
import { ref, nextTick, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { getConversations, getMessages, sendMessage, getPeerInfo } from '@/api/message'
import { Bell, ChatDotRound, Close } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const conversations = ref([])
const messages = ref([])
const peerInfo = ref(null)
const activePeerId = ref(null)
const inputContent = ref('')
const loadingConv = ref(false)
const loadingMsg = ref(false)
const sending = ref(false)
const totalUnread = ref(0)
const msgListRef = ref(null)

const formatTime = (t) => {
  if (!t) return ''
  const d = new Date(t)
  const now = new Date()
  if (d.toDateString() === now.toDateString()) return d.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
  return d.toLocaleDateString('zh-CN', { month: 'numeric', day: 'numeric' })
}

const formatFullTime = (t) => {
  if (!t) return ''
  return new Date(t).toLocaleString('zh-CN', { month: 'numeric', day: 'numeric', hour: '2-digit', minute: '2-digit' })
}

const scrollToBottom = async () => {
  await nextTick()
  if (msgListRef.value) msgListRef.value.scrollTop = msgListRef.value.scrollHeight
}

const fetchConversations = async () => {
  loadingConv.value = true
  try {
    const res = await getConversations()
    conversations.value = res.data || []
    totalUnread.value = conversations.value.filter(c => !c.isMine && !c.is_read).length
  } finally { loadingConv.value = false }
}

const openChat = async (peerId) => {
  activePeerId.value = peerId
  loadingMsg.value = true
  try {
    const [msgRes, infoRes] = await Promise.all([getMessages(peerId), getPeerInfo(peerId)])
    messages.value = msgRes.data || []
    peerInfo.value = infoRes.data
    // 标记已读
    const conv = conversations.value.find(c => c.peerId === peerId)
    if (conv) conv.is_read = 1
    scrollToBottom()
  } finally { loadingMsg.value = false }
}

const handleSend = async () => {
  const content = inputContent.value.trim()
  if (!content || sending.value) return
  sending.value = true
  try {
    const res = await sendMessage(activePeerId.value, content)
    messages.value.push(res.data)
    inputContent.value = ''
    scrollToBottom()
    // 更新会话列表
    fetchConversations()
  } catch (e) {
    ElMessage.error('发送失败')
  } finally { sending.value = false }
}

onMounted(async () => {
  await fetchConversations()
  // 如果 URL 带了 peerId 参数，直接打开对话
  const peerId = route.query.peerId
  if (peerId) openChat(Number(peerId))
})
</script>

<style scoped lang="scss">
.chat-page {
  display: flex;
  height: 100vh;
  background: #f7f8fc;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif;
}

/* ===== 左侧会话列表 ===== */
.chat-sidebar {
  width: 300px;
  flex-shrink: 0;
  background: #fff;
  border-right: 1px solid #f0f0f0;
  display: flex;
  flex-direction: column;
}

.sidebar-header {
  padding: 20px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1px solid #f5f5f5;
  h3 { margin: 0; font-size: 18px; font-weight: 700; }
}

.empty-conv {
  flex: 1; display: flex; flex-direction: column;
  align-items: center; justify-content: center;
  color: #ccc; gap: 12px;
  p { margin: 0; font-size: 14px; }
}

.conv-list { flex: 1; overflow-y: auto; }

.conv-item {
  display: flex; align-items: center; gap: 12px;
  padding: 14px 16px; cursor: pointer; transition: background 0.15s;
  border-bottom: 1px solid #fafafa;

  &:hover { background: #f9f9f9; }
  &.active { background: linear-gradient(135deg, rgba(102,126,234,0.08), rgba(118,75,162,0.08)); }
}

.conv-info { flex: 1; min-width: 0; }
.conv-name { font-size: 14px; font-weight: 500; color: #1a1a1a; margin-bottom: 3px; }
.conv-last { font-size: 12px; color: #aaa; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }

.conv-meta { display: flex; flex-direction: column; align-items: flex-end; gap: 4px; }
.conv-time { font-size: 11px; color: #ccc; }

/* ===== 右侧聊天区 ===== */
.chat-main {
  flex: 1; display: flex; flex-direction: column; min-width: 0;
}

.chat-empty {
  flex: 1; display: flex; flex-direction: column;
  align-items: center; justify-content: center; gap: 16px;
  p { color: #bbb; font-size: 15px; margin: 0; }
}

.chat-header {
  padding: 14px 20px; background: #fff;
  border-bottom: 1px solid #f0f0f0;
  display: flex; align-items: center; gap: 12px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.04);
}

.peer-info { flex: 1; }
.peer-name { display: block; font-size: 15px; font-weight: 600; color: #1a1a1a; }
.peer-credit { font-size: 12px; color: #aaa; }

.close-btn {
  width: 32px; height: 32px; border: none; background: #f4f5f7;
  border-radius: 8px; display: flex; align-items: center; justify-content: center;
  cursor: pointer; color: #888;
  &:hover { background: #eee; }
}

.msg-list {
  flex: 1; overflow-y: auto; padding: 20px;
  display: flex; flex-direction: column; gap: 16px;
  background: #f7f8fc;
}

.msg-empty {
  flex: 1; display: flex; align-items: center; justify-content: center;
  p { color: #ccc; font-size: 14px; }
}

.msg-item {
  display: flex; align-items: flex-end; gap: 10px;

  &.mine {
    flex-direction: row-reverse;
    .bubble-content {
      background: linear-gradient(135deg, #667eea, #764ba2);
      color: #fff;
      border-radius: 18px 4px 18px 18px;
    }
    .bubble-time { text-align: right; }
  }
}

.msg-bubble { max-width: 60%; }

.bubble-content {
  background: #fff;
  padding: 10px 14px;
  border-radius: 4px 18px 18px 18px;
  font-size: 14px;
  line-height: 1.6;
  word-break: break-word;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06);
}

.bubble-time {
  font-size: 11px; color: #bbb; margin-top: 4px; padding: 0 4px;
}

.chat-input {
  background: #fff; border-top: 1px solid #f0f0f0; padding: 16px 20px;

  :deep(.el-textarea__inner) {
    border-radius: 12px; border-color: #eee; resize: none;
    &:focus { border-color: #667eea; box-shadow: 0 0 0 3px rgba(102,126,234,0.1); }
  }
}

.input-actions {
  display: flex; justify-content: space-between; align-items: center; margin-top: 10px;
  .char-count { font-size: 12px; color: #ccc; }
}
</style>
