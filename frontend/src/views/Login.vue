
<template>
  <div class="login-container">
    <div class="login-card">
      <div class="login-header">
        <div class="logo">📱</div>
        <h1>简易微博</h1>
        <p>登录您的账号</p>
      </div>
      
      <form @submit.prevent="handleLogin" class="login-form">
        <div class="form-group">
          <el-input 
            v-model="form.username" 
            placeholder="用户名"
            :prefix-icon="User"
            required
          />
        </div>
        
        <div class="form-group">
          <el-input 
            v-model="form.password" 
            type="password" 
            placeholder="密码"
            :prefix-icon="Lock"
            required
          />
        </div>
        
        <div class="form-group">
          <el-checkbox v-model="rememberMe">记住我</el-checkbox>
        </div>
        
        <el-button 
          type="primary" 
          class="login-btn"
          :loading="loading"
          @click="handleLogin"
        >
          登录
        </el-button>
      </form>
      
      <div class="login-footer">
        <span>还没有账号？</span>
        <a href="/register" class="register-link">立即注册</a>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElInput, ElCheckbox, ElButton, ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { userAPI } from '../api'

const form = ref({
  username: '',
  password: ''
})

const rememberMe = ref(false)
const loading = ref(false)

const handleLogin = async () => {
  if (!form.value.username || !form.value.password) {
    ElMessage.warning('请输入用户名和密码')
    return
  }
  
  loading.value = true
  
  try {
    const result = await userAPI.login(form.value)
    localStorage.setItem('sessionId', result.data.sessionId)
    localStorage.setItem('userId', result.data.userId)
    localStorage.setItem('username', result.data.username)
    
    if (rememberMe.value) {
      localStorage.setItem('rememberUser', form.value.username)
    } else {
      localStorage.removeItem('rememberUser')
    }
    
    ElMessage.success('登录成功')
    window.location.href = '/'
  } catch (error) {
    ElMessage.error(error.message || '登录失败')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px;
}

.login-card {
  background: white;
  border-radius: 16px;
  padding: 40px;
  width: 100%;
  max-width: 400px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.15);
}

.login-header {
  text-align: center;
  margin-bottom: 32px;
}

.logo {
  font-size: 48px;
  margin-bottom: 12px;
}

.login-header h1 {
  font-size: 24px;
  font-weight: 600;
  color: #333;
  margin-bottom: 8px;
}

.login-header p {
  color: #999;
  font-size: 14px;
}

.login-form {
  margin-bottom: 24px;
}

.form-group {
  margin-bottom: 20px;
}

.login-btn {
  width: 100%;
  height: 44px;
  font-size: 16px;
}

.login-footer {
  text-align: center;
  color: #999;
  font-size: 14px;
}

.register-link {
  color: #667eea;
  text-decoration: none;
  margin-left: 8px;
  font-weight: 500;
}

.register-link:hover {
  text-decoration: underline;
}
</style>