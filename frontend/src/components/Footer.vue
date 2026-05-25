
<template>
  <footer class="footer">
    <div class="container">
      <div class="footer-content">
        <div class="footer-left">
          <span class="logo">📱 简易微博</span>
          <p class="description">一个简单易用的社交分享平台</p>
        </div>
        <div class="footer-links">
          <a href="#" class="link">关于我们</a>
          <a href="#" class="link">使用帮助</a>
          <a href="#" class="link">隐私政策</a>
          <a href="#" class="link">服务条款</a>
        </div>
        <div class="footer-copyright">
          <p>&copy; 2024 简易微博. All rights reserved.</p>
        </div>
      </div>
    </div>
  </footer>
</template>

<script setup>
</script>

<style scoped>
.footer {
  background: #2c3e50;
  color: #ecf0f1;
  padding: 30px 0;
  margin-top: auto;
}

.footer-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 15px;
}

.footer-left {
  text-align: center;
}

.logo {
  font-size: 20px;
  font-weight: bold;
}

.description {
  font-size: 14px;
  color: #bdc3c7;
  margin-top: 5px;
}

.footer-links {
  display: flex;
  gap: 20px;
}

.link {
  color: #bdc3c7;
  text-decoration: none;
  font-size: 14px;
  transition: color 0.3s;
}

.link:hover {
  color: #ffffff;
}

.footer-copyright {
  font-size: 13px;
  color: #7f8c8d;
  margin-top: 10px;
}
</style>