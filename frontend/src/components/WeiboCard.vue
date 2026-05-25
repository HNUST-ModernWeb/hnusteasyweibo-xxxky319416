
<template>
  <div class="weibo-card" @click="goDetail">
    <div class="card-header">
      <img 
        :src="weibo.user.avatar || 'https://via.placeholder.com/50'" 
        :alt="weibo.user.username" 
        class="user-avatar"
      />
      <div class="user-info">
        <span class="username">{{ weibo.user.username }}</span>
        <span class="time">{{ formatTime(weibo.createdAt) }}</span>
      </div>
    </div>
    
    <div class="card-content">
      <p class="content">{{ weibo.content }}</p>
      
      <div v-if="weibo.images && weibo.images.length" class="image-grid">
        <img 
          v-for="(img, index) in weibo.images" 
          :key="index" 
          :src="img" 
          :alt="`图片${index + 1}`"
          class="weibo-image"
        />
      </div>
    </div>
    
    <div class="card-actions">
      <button 
        class="action-btn" 
        :class="{ liked: weibo.liked }"
        @click.stop="handleLike"
      >
        <span class="action-icon">❤️</span>
        <span class="action-text">{{ weibo.likes }}</span>
      </button>
      <button class="action-btn" @click.stop="goDetail">
        <span class="action-icon">💬</span>
        <span class="action-text">{{ weibo.comments }}</span>
      </button>
      <button class="action-btn">
        <span class="action-icon">🔄</span>
        <span class="action-text">转发</span>
      </button>
    </div>
  </div>
</template>

<script setup>
import { ElMessage } from 'element-plus'
import { likeAPI } from '../api'

const props = defineProps({
  weibo: {
    type: Object,
    required: true
  }
})

const emit = defineEmits(['liked'])

const formatTime = (dateStr) => {
  const date = new Date(dateStr)
  const now = new Date()
  const diff = now.getTime() - date.getTime()
  
  const minutes = Math.floor(diff / (1000 * 60))
  const hours = Math.floor(diff / (1000 * 60 * 60))
  const days = Math.floor(diff / (1000 * 60 * 60 * 24))
  
  if (minutes < 1) return '刚刚'
  if (minutes < 60) return `${minutes}分钟前`
  if (hours < 24) return `${hours}小时前`
  if (days < 30) return `${days}天前`
  
  return date.toLocaleDateString('zh-CN')
}

const handleLike = async () => {
  const sessionId = localStorage.getItem('sessionId')
  if (!sessionId) {
    ElMessage.warning('请先登录')
    return
  }
  
  try {
    const result = await likeAPI.toggle(props.weibo.id)
    emit('liked', { id: props.weibo.id, liked: result.liked, likes: result.likes })
  } catch (error) {
    ElMessage.error(error.message || '操作失败')
  }
}

const goDetail = () => {
  window.location.href = `/weibo/${props.weibo.id}`
}
</script>

<style scoped>
.weibo-card {
  background: white;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  cursor: pointer;
  transition: box-shadow 0.3s, transform 0.3s;
}

.weibo-card:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
  transform: translateY(-2px);
}

.card-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}

.user-avatar {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  object-fit: cover;
}

.user-info {
  display: flex;
  flex-direction: column;
}

.username {
  font-weight: 600;
  color: #333;
  font-size: 15px;
}

.time {
  font-size: 12px;
  color: #999;
  margin-top: 2px;
}

.card-content {
  margin-bottom: 12px;
}

.content {
  font-size: 15px;
  line-height: 1.6;
  color: #333;
  white-space: pre-wrap;
  word-break: break-all;
}

.image-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 8px;
  margin-top: 12px;
}

.weibo-image {
  width: 100%;
  aspect-ratio: 1;
  object-fit: cover;
  border-radius: 8px;
}

.card-actions {
  display: flex;
  justify-content: space-around;
  padding-top: 12px;
  border-top: 1px solid #f0f0f0;
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  border: none;
  background: transparent;
  cursor: pointer;
  color: #666;
  font-size: 14px;
  border-radius: 20px;
  transition: all 0.3s;
}

.action-btn:hover {
  background: #f5f5f5;
  color: #667eea;
}

.action-btn.liked {
  color: #e74c3c;
}

.action-icon {
  font-size: 16px;
}

.action-text {
  font-size: 13px;
}
</style>