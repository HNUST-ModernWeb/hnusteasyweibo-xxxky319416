
<template>
  <div class="home-container">
    <div class="content-wrapper">
      <div class="main-content">
        <div v-if="loading" class="loading">
          <el-spinner />
        </div>
        <div v-else-if="weibos.length === 0" class="empty-state">
          <div class="empty-icon">📭</div>
          <p>暂无微博内容</p>
          <p class="empty-hint">快去发布第一条微博吧！</p>
        </div>
        <div v-else>
          <WeiboCard 
            v-for="weibo in weibos" 
            :key="weibo.id" 
            :weibo="weibo"
            @liked="handleLiked"
          />
        </div>
        
        <div v-if="weibos.length > 0 && !loading" class="load-more">
          <el-button 
            v-if="hasMore"
            type="primary" 
            plain 
            @click="loadMore"
            :loading="loadingMore"
          >
            加载更多
          </el-button>
          <div v-else class="no-more">
            没有更多内容了
          </div>
        </div>
      </div>
      
      <div class="sidebar">
        <div class="side-card">
          <h3 class="side-title">📊 统计信息</h3>
          <div class="stats">
            <div class="stat-item">
              <span class="stat-value">{{ stats.users }}</span>
              <span class="stat-label">用户数</span>
            </div>
            <div class="stat-item">
              <span class="stat-value">{{ stats.weibos }}</span>
              <span class="stat-label">微博数</span>
            </div>
            <div class="stat-item">
              <span class="stat-value">{{ stats.comments }}</span>
              <span class="stat-label">评论数</span>
            </div>
            <div class="stat-item">
              <span class="stat-value">{{ stats.likes }}</span>
              <span class="stat-label">点赞数</span>
            </div>
          </div>
        </div>
        
        <div class="side-card">
          <h3 class="side-title">🔥 热门话题</h3>
          <div class="topics">
            <div v-for="topic in hotTopics" :key="topic" class="topic-item">
              <span class="topic-tag">#{{ topic }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElSpinner, ElButton } from 'element-plus'
import WeiboCard from '../components/WeiboCard.vue'
import { weiboAPI } from '../api'

const weibos = ref([])
const loading = ref(true)
const loadingMore = ref(false)
const page = ref(0)
const size = ref(10)
const hasMore = ref(true)

const stats = ref({
  users: 0,
  weibos: 0,
  comments: 0,
  likes: 0
})

const hotTopics = ref([
  '今日热门',
  '科技资讯',
  '生活分享',
  '美食推荐',
  '旅行日记'
])

const loadWeibos = async (isLoadMore = false) => {
  if (isLoadMore) {
    loadingMore.value = true
  } else {
    loading.value = true
  }
  
  try {
    const result = await weiboAPI.list(page.value, size.value)
    if (isLoadMore) {
      if (result.data.length === 0) {
        hasMore.value = false
      } else {
        weibos.value = [...weibos.value, ...result.data]
        page.value++
      }
    } else {
      weibos.value = result.data
      page.value = 1
      hasMore.value = result.data.length === size.value
    }
  } catch (error) {
    console.error('加载微博失败:', error)
  } finally {
    loading.value = false
    loadingMore.value = false
  }
}

const loadStats = async () => {
  try {
    const result = await weiboAPI.stats()
    stats.value = result.data
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

const handleLiked = (data) => {
  const index = weibos.value.findIndex(w => w.id === data.id)
  if (index !== -1) {
    weibos.value[index].liked = data.liked
    weibos.value[index].likes = data.likes
  }
}

const loadMore = () => {
  loadWeibos(true)
}

onMounted(() => {
  loadWeibos()
  loadStats()
})
</script>

<style scoped>
.home-container {
  min-height: 100vh;
  background: #f5f7fa;
}

.content-wrapper {
  display: flex;
  gap: 24px;
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.main-content {
  flex: 1;
  max-width: 650px;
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
  color: #666;
  font-size: 16px;
}

.empty-hint {
  color: #999 !important;
  font-size: 14px !important;
  margin-top: 8px !important;
}

.load-more {
  text-align: center;
  padding: 20px;
}

.no-more {
  color: #999;
  font-size: 14px;
}

.sidebar {
  width: 300px;
  flex-shrink: 0;
}

.side-card {
  background: white;
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.side-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid #f0f0f0;
}

.stats {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.stat-item {
  text-align: center;
}

.stat-value {
  display: block;
  font-size: 24px;
  font-weight: bold;
  color: #667eea;
}

.stat-label {
  font-size: 13px;
  color: #999;
}

.topics {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.topic-item {
  padding: 6px 12px;
  background: #f5f7fa;
  border-radius: 20px;
}

.topic-tag {
  font-size: 13px;
  color: #667eea;
}

@media (max-width: 900px) {
  .sidebar {
    display: none;
  }
  
  .main-content {
    max-width: 100%;
  }
}
</style>