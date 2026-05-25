
<template>
  <div class="register-container">
    <div class="register-card">
      <div class="register-header">
        <div class="logo">📱</div>
        <h1>简易微博</h1>
        <p>创建新账号</p>
      </div>
      
      <form @submit.prevent="handleRegister" class="register-form">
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
            v-model="form.email" 
            type="email" 
            placeholder="邮箱"
            :prefix-icon="Mail"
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
          <el-input 
            v-model="form.confirmPassword" 
            type="password" 
            placeholder="确认密码"
            :prefix-icon="Lock"
            required
          />
        </div>
        
        <div class="form-group">
          <el-checkbox v-model="agree" required>
            我已阅读并同意<a href="#" class="link">服务条款</a>和<a href="#" class="link">隐私政策</a>
          </el-checkbox>
        </div>
        
        <el-button 
          type="primary" 
          class="register-btn"
          :loading="loading"
          @click="handleRegister"
        >
          注册
        </el-button>
      </form>
      
      <div class="register-footer">
        <span>已有账号？</span>
        <a href="/login" class="login-link">立即登录</a>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElInput, ElCheckbox, ElButton, ElMessage } from 'element-plus'
import { User, Lock, Mail } from '@element-plus/icons-vue'
import { userAPI } from '../api'

const form = ref({
  username: '',
  email: '',
  password: '',
  confirmPassword: ''
})

const agree = ref(false)
const loading = ref(false)

const handleRegister = async () => {
  if (!form.value.username || !form.value.email || !form.value.password || !form.value.confirmPassword) {
    ElMessage.warning('请填写所有必填项')
    return
  }
  
  if (!/^[\w.-]+@[\w.-]+\.\w+$/.test(form.value.email)) {
    ElMessage.warning('请输入有效的邮箱地址')
    return
  }
  
  if (form.value.password !== form.value.confirmPassword) {
    ElMessage.warning('两次输入的密码不一致')
    return
  }
  
  if (!agree.value) {
    ElMessage.warning('请同意服务条款和隐私政策')
    return
  }
  
  loading.value = true
  
  try {
    await userAPI.register({
      username: form.value.username,
      email: form.value.email,
      password: form.value.password
    })
    
    ElMessage.success('注册成功，请登录')
    window.location.href = '/login'
  } catch (error) {
    ElMessage.error(error.message || '注册失败')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.register-container {
  min-height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px;
}

.register-card {
  background: white;
  border-radius: 16px;
  padding: 40px;
  width: 100%;
  max-width: 450px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.15);
}

.register-header {
  text-align: center;
  margin-bottom: 32px;
}

.logo {
  font-size: 48px;
  margin-bottom: 12px;
}

.register-header h1 {
  font-size: 24px;
  font-weight: 600;
  color: #333;
  margin-bottom: 8px;
}

.register-header p {
  color: #999;
  font-size: 14px;
}

.register-form {
  margin-bottom: 24px;
}

.form-group {
  margin-bottom: 16px;
}

.link {
  color: #667eea;
  text-decoration: none;
}

.link:hover {
  text-decoration: underline;
}

.register-btn {
  width: 100%;
  height: 44px;
  font-size: 16px;
}

.register-footer {
  text-align: center;
  color: #999;
  font-size: 14px;
}

.login-link {
  color: #667eea;
  text-decoration: none;
  margin-left: 8px;
  font-weight: 500;
}

.login-link:hover {
  text-decoration: underline;
}
</style>