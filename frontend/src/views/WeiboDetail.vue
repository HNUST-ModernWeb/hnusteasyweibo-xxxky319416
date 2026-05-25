
<template>
  <div class="detail-container">
    <div v-if="loading" class="loading">
      <el-spinner />
    </div>
    
    <div v-else class="content-wrapper">
      <div class="main-content">
        <div class="weibo-detail-card">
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
              @click="handleLike"
            >
              <span class="action-icon">❤️</span>
              <span class="action-text">{{ weibo.likes }}</span>
            </button>
            <button class="action-btn">
              <span class="action-icon">💬</span>
              <span class="action-text">{{ comments.length }}</span>
            </button>
            <button class="action-btn">
              <span class="action-icon">🔄</span>
              <span class="action-text">转发</span>
            </button>
          </div>
        </div>
        
        <div class="comment-section">
          <h3 class="section-title">评论 ({{ comments.length }})</h3>
          
          <div v-if="comments.length === 0" class="empty-comments">
            <p>暂无评论，快来发表第一条评论吧！</p>
          </div>
          
          <div v-else class="comment-list">
            <div 
              v-for="comment in comments" 
              :key="comment.id" 
              class="comment-item"
            >
              <img 
                :src="comment.user.avatar || 'https://via.placeholder.com/40'" 
                :alt="comment.user.username" 
                class="comment-avatar"
              />
              <div class="comment-content">
                <div class="comment-header">
                  <span class="comment-username">{{ comment.user.username }}</span>
                  <span class="comment-time">{{ formatTime(comment.createdAt) }}</span>
                </div>
                <p class="comment-text">{{ comment.content }}</p>
              </div>
            </div>
          </div>
          
          <div class="comment-input-section">
            <el-input 
              v-model="newComment" 
              placeholder="发表评论..."
              :disabled="!isLoggedIn"
              @keyup.enter="submitComment"
            />
            <el-button 
              type="primary" 
              @click="submitComment"
              :disabled="!isLoggedIn || !newComment.trim()"
            >
              发送
            </el-button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElSpinner, ElInput, ElButton, ElMessage } from 'element-plus'
import { weiboAPI, commentAPI } from '../api'

const weibo = ref({})
const comments = ref([])
const loading = ref(true)
const newComment = ref('')

const isLoggedIn = computed(() => {
  return localStorage.getItem('sessionId') !== null
})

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

const getWeiboId = () => {
  const path = window.location.pathname
  return path.split('/')[2]
}

const loadWeibo = async () => {
  try {
    const result = await weiboAPI.get(getWeiboId())
    weibo.value = result.data
  } catch (error) {
    console.error('加载微博失败:', error)
  }
}

const loadComments = async () => {
  try {
    const result = await commentAPI.list(getWeiboId(), 0, 50)
    comments.value = result.data
  } catch (error) {
    console.error('加载评论失败:', error)
  }
}

const handleLike = async () => {
  if (!isLoggedIn.value) {
    ElMessage.warning('请先登录')
    return
  }
  
  try {
    const result = await weiboAPI.like(getWeiboId())
    weibo.value.liked = result.data.liked
    weibo.value.likes = result.data.likes
  } catch (error) {
    ElMessage.error(error.message || '操作失败')
  }
}

const submitComment = async () => {
  if (!newComment.value.trim()) return
  
  try {
    const result = await commentAPI.create({
      weiboId: getWeiboId(),
      content: newComment.value.trim()
    })
    
    comments.value.unshift(result.data)
    newComment.value = ''
    ElMessage.success('评论成功')
  } catch (error) {
    ElMessage.error(error.message || '评论失败')
  }
}

onMounted(() => {
  loadWeibo()
  loadComments().finally(() => {
    loading.value = false
  })
})
</script>

<style scoped>
.detail-container {
  min-height: 100vh;
  background: #f5f7fa;
}

.loading {
  display: flex;
  justify-content: center;
  padding: 100px;
}

.content-wrapper {
  max-width: 650px;
  margin: 0 auto;
  padding: 20px;
}

.weibo-detail-card {
  background: white;
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.card-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}

.user-avatar {
  width: 56px;
  height: 56px;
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
  font-size: 16px;
}

.time {
  font-size: 13px;
  color: #999;
  margin-top: 2px;
}

.card-content {
  margin-bottom: 16px;
}

.content {
  font-size: 16px;
  line-height: 1.8;
  color: #333;
  white-space: pre-wrap;
  word-break: break-all;
}

.image-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 8px;
  margin-top: 16px;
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
  padding-top: 16px;
  border-top: 1px solid #f0f0f0;
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  border: none;
  background: transparent;
  cursor: pointer;
  color: #666;
  font-size: 15px;
  border-radius: 25px;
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
  font-size: 18px;
}

.action-text {
  font-size: 14px;
}

.comment-section {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid #f0f0f0;
}

.empty-comments {
  text-align: center;
  padding: 40px;
  color: #999;
}

.comment-list {
  margin-bottom: 20px;
}

.comment-item {
  display: flex;
  gap: 12px;
  padding: 16px 0;
  border-bottom: 1px solid #f5f5f5;
}

.comment-item:last-child {
  border-bottom: none;
}

.comment-avatar {
  width: 44px;
  height: 44px;
  border-radius: 50%;
  object-fit: cover;
  flex-shrink: 0;
}

.comment-content {
  flex: 1;
}

.comment-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.comment-username {
  font-weight: 500;
  color: #333;
  font-size: 14px;
}

.comment-time {
  font-size: 12px;
  color: #999;
}

.comment-text {
  font-size: 15px;
  color: #333;
  line-height: 1.6;
}

.comment-input-section {
  display: flex;
  gap: 12px;
  padding-top: 16px;
  border-top: 1px solid #f0f0f0;
}

.comment-input-section :deep(.el-input) {
  flex: 1;
}

.comment-input-section :deep(.el-button) {
  flex-shrink: 0;
}
</style>