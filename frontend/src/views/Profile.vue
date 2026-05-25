
<template>
  <div class="profile-container">
    <div class="profile-header">
      <div class="cover-photo"></div>
      <div class="avatar-section">
        <img 
          :src="user.avatar || 'https://via.placeholder.com/150'" 
          :alt="user.username" 
          class="avatar"
        />
        <div class="user-info">
          <h1 class="username">{{ user.username }}</h1>
          <p class="email">{{ user.email }}</p>
        </div>
        <button 
          v-if="isCurrentUser" 
          class="edit-btn"
          @click="editProfile"
        >
          编辑资料
        </button>
      </div>
    </div>
    
    <div class="stats-bar">
      <div class="stat-item">
        <span class="stat-value">{{ stats.weibos }}</span>
        <span class="stat-label">微博</span>
      </div>
      <div class="stat-item">
        <span class="stat-value">{{ stats.following }}</span>
        <span class="stat-label">关注</span>
      </div>
      <div class="stat-item">
        <span class="stat-value">{{ stats.followers }}</span>
        <span class="stat-label">粉丝</span>
      </div>
    </div>
    
    <div class="content-wrapper">
      <div class="main-content">
        <div class="tabs">
          <button 
            class="tab-btn" 
            :class="{ active: activeTab === 'weibos' }"
            @click="activeTab = 'weibos'"
          >
            我的微博
          </button>
          <button 
            class="tab-btn" 
            :class="{ active: activeTab === 'likes' }"
            @click="activeTab = 'likes'"
          >
            我的点赞
          </button>
        </div>
        
        <div v-if="loading" class="loading">
          <el-spinner />
        </div>
        
        <div v-else-if="currentWeibos.length === 0" class="empty-state">
          <div class="empty-icon">📭</div>
          <p>{{ activeTab === 'weibos' ? '暂无微博内容' : '暂无点赞内容' }}</p>
        </div>
        
        <div v-else>
          <WeiboCard 
            v-for="weibo in currentWeibos" 
            :key="weibo.id" 
            :weibo="weibo"
            @liked="handleLiked"
          />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElSpinner } from 'element-plus'
import WeiboCard from '../components/WeiboCard.vue'
import { userAPI, weiboAPI } from '../api'

const user = ref({
  username: '',
  email: '',
  avatar: ''
})

const stats = ref({
  weibos: 0,
  following: 0,
  followers: 0
})

const activeTab = ref('weibos')
const weibos = ref([])
const likedWeibos = ref([])
const loading = ref(true)

const userId = computed(() => {
  return localStorage.getItem('userId')
})

const isCurrentUser = computed(() => {
  const currentUserId = localStorage.getItem('userId')
  return currentUserId === userId.value
})

const currentWeibos = computed(() => {
  return activeTab.value === 'weibos' ? weibos.value : likedWeibos.value
})

const loadUserInfo = async () => {
  try {
    const result = await userAPI.info(userId.value)
    user.value = result.data
  } catch (error) {
    console.error('加载用户信息失败:', error)
  }
}

const loadStats = async () => {
  try {
    const result = await userAPI.stats(userId.value)
    stats.value = result.data
  } catch (error) {
    console.error('加载用户统计失败:', error)
  }
}

const loadUserWeibos = async () => {
  try {
    const result = await weiboAPI.userList(userId.value, 0, 20)
    weibos.value = result.data
  } catch (error) {
    console.error('加载用户微博失败:', error)
  }
}

const loadLikedWeibos = async () => {
  try {
    const result = await weiboAPI.likedList(userId.value, 0, 20)
    likedWeibos.value = result.data
  } catch (error) {
    console.error('加载点赞微博失败:', error)
  }
}

const handleLiked = (data) => {
  const index = weibos.value.findIndex(w => w.id === data.id)
  if (index !== -1) {
    weibos.value[index].liked = data.liked
    weibos.value[index].likes = data.likes
  }
  
  const likedIndex = likedWeibos.value.findIndex(w => w.id === data.id)
  if (likedIndex !== -1) {
    likedWeibos.value[likedIndex].liked = data.liked
    likedWeibos.value[likedIndex].likes = data.likes
    if (!data.liked) {
      likedWeibos.value.splice(likedIndex, 1)
    }
  }
}

const editProfile = () => {
  alert('编辑资料功能开发中...')
}

onMounted(() => {
  loadUserInfo()
  loadStats()
  loadUserWeibos()
  loadLikedWeibos().finally(() => {
    loading.value = false
  })
})
</script>

<style scoped>
.profile-container {
  min-height: 100vh;
  background: #f5f7fa;
}

.profile-header {
  position: relative;
}

.cover-photo {
  height: 200px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.avatar-section {
  display: flex;
  align-items: flex-end;
  padding: 0 20px;
  margin-top: -80px;
  gap: 20px;
}

.avatar {
  width: 150px;
  height: 150px;
  border-radius: 50%;
  border: 4px solid white;
  object-fit: cover;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.user-info {
  flex: 1;
}

.username {
  font-size: 24px;
  font-weight: 600;
  color: #333;
  margin-bottom: 4px;
}

.email {
  font-size: 14px;
  color: #999;
}

.edit-btn {
  padding: 8px 24px;
  background: #667eea;
  color: white;
  border: none;
  border-radius: 20px;
  font-size: 14px;
  cursor: pointer;
  transition: background 0.3s;
  margin-bottom: 20px;
}

.edit-btn:hover {
  background: #5a6fd6;
}

.stats-bar {
  display: flex;
  justify-content: center;
  gap: 60px;
  padding: 24px;
  border-bottom: 1px solid #e8e8e8;
  background: white;
}

.stat-item {
  text-align: center;
}

.stat-value {
  display: block;
  font-size: 24px;
  font-weight: bold;
  color: #333;
}

.stat-label {
  font-size: 14px;
  color: #999;
}

.content-wrapper {
  max-width: 650px;
  margin: 0 auto;
  padding: 20px;
}

.tabs {
  display: flex;
  gap: 20px;
  margin-bottom: 20px;
  background: white;
  padding: 16px;
  border-radius: 8px;
}

.tab-btn {
  padding: 8px 24px;
  border: none;
  background: transparent;
  font-size: 15px;
  color: #666;
  cursor: pointer;
  border-radius: 20px;
  transition: all 0.3s;
}

.tab-btn:hover {
  background: #f5f5f5;
}

.tab-btn.active {
  background: #667eea;
  color: white;
}

.loading {
  display: flex;
  justify-content: center;
  padding: 40px;
}

.empty-state {
  text-align: center;
  padding: 60px 20px;
  background: white;
  border-radius: 12px;
}

.empty-icon {
  font-size: 64px;
  margin-bottom: 16px;
}

.empty-state p {
  color: #999;
  font-size: 16px;
}
</style>