
<template>
  <header class="header">
    <div class="container">
      <div class="header-content">
        <div class="logo" @click="goHome">
          <span class="logo-icon">📱</span>
          <span class="logo-text">简易微博</span>
        </div>
        
        <div class="nav">
          <router-link to="/" class="nav-item" :class="{ active: $route.path === '/' }">
            <span class="nav-icon">🏠</span>
            <span>首页</span>
          </router-link>
        </div>
        
        <div class="user-actions">
          <template v-if="isLoggedIn">
            <button class="btn btn-primary" @click="showPostModal = true">
              <span>📝</span>
              <span>发布</span>
            </button>
            <div class="user-info" @click="goProfile">
              <img 
                :src="user?.avatar || 'https://via.placeholder.com/40'" 
                :alt="user?.username" 
                class="avatar"
              />
              <span class="username">{{ user?.username }}</span>
            </div>
            <button class="btn btn-outline" @click="logout">退出</button>
          </template>
          <template v-else>
            <router-link to="/login" class="btn btn-outline">登录</router-link>
            <router-link to="/register" class="btn btn-primary">注册</router-link>
          </template>
        </div>
      </div>
    </div>
    
    <!-- 发布微博弹窗 -->
    <el-dialog 
      title="发布微博" 
      v-model="showPostModal" 
      :close-on-click-modal="false"
      width="500px"
    >
      <div class="post-form">
        <textarea 
          v-model="postContent" 
          placeholder="分享你的想法..." 
          class="post-textarea"
          maxlength="2000"
        ></textarea>
        <div class="post-footer">
          <span class="char-count">{{ postContent.length }}/2000</span>
          <button 
            class="btn btn-primary" 
            @click="submitPost"
            :disabled="!postContent.trim()"
          >
            发布
          </button>
        </div>
      </div>
    </el-dialog>
  </header>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { weiboAPI, userAPI } from '../api'

const router = useRouter()

const isLoggedIn = ref(false)
const user = ref(null)
const showPostModal = ref(false)
const postContent = ref('')

const getUserInfo = () => {
  const sessionId = localStorage.getItem('sessionId')
  const userData = localStorage.getItem('user')
  
  if (sessionId && userData) {
    isLoggedIn.value = true
    user.value = JSON.parse(userData)
  } else {
    isLoggedIn.value = false
    user.value = null
  }
}

const goHome = () => {
  router.push('/')
}

const goProfile = () => {
  if (user.value) {
    router.push(`/profile/${user.value.id}`)
  }
}

const logout = async () => {
  try {
    await userAPI.logout()
    localStorage.removeItem('sessionId')
    localStorage.removeItem('user')
    isLoggedIn.value = false
    user.value = null
    ElMessage.success('退出成功')
    router.push('/')
  } catch (error) {
    console.error('Logout failed:', error)
    localStorage.removeItem('sessionId')
    localStorage.removeItem('user')
    isLoggedIn.value = false
    user.value = null
    router.push('/')
  }
}

const submitPost = async () => {
  if (!postContent.value.trim()) return
  
  try {
    await weiboAPI.create({ content: postContent.value.trim() })
    ElMessage.success('发布成功')
    showPostModal.value = false
    postContent.value = ''
    
    // 刷新页面
    router.go(0)
  } catch (error) {
    ElMessage.error(error.message || '发布失败')
  }
}

onMounted(() => {
  getUserInfo()
})
</script>

<style scoped>
.header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 12px 0;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.logo {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  font-size: 24px;
  font-weight: bold;
}

.logo-icon {
  font-size: 28px;
}

.nav {
  display: flex;
  gap: 20px;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 6px;
  color: rgba(255, 255, 255, 0.9);
  text-decoration: none;
  padding: 8px 16px;
  border-radius: 20px;
  transition: all 0.3s;
}

.nav-item:hover {
  background: rgba(255, 255, 255, 0.2);
}

.nav-item.active {
  background: rgba(255, 255, 255, 0.25);
}

.user-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 6px 12px;
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.15);
  transition: background 0.3s;
}

.user-info:hover {
  background: rgba(255, 255, 255, 0.25);
}

.avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  object-fit: cover;
}

.username {
  font-size: 14px;
  font-weight: 500;
}

.btn {
  padding: 8px 16px;
  border-radius: 20px;
  border: none;
  cursor: pointer;
  font-size: 14px;
  font-weight: 500;
  transition: all 0.3s;
  display: flex;
  align-items: center;
  gap: 6px;
}

.btn-primary {
  background: white;
  color: #667eea;
}

.btn-primary:hover {
  background: rgba(255, 255, 255, 0.9);
}

.btn-primary:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.btn-outline {
  background: transparent;
  color: white;
  border: 1px solid rgba(255, 255, 255, 0.5);
}

.btn-outline:hover {
  background: rgba(255, 255, 255, 0.1);
}

.post-form {
  padding: 20px 0;
}

.post-textarea {
  width: 100%;
  height: 120px;
  padding: 12px;
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  resize: none;
  font-size: 14px;
  line-height: 1.5;
}

.post-textarea:focus {
  outline: none;
  border-color: #667eea;
}

.post-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 12px;
}

.char-count {
  font-size: 13px;
  color: #999;
}
</style>