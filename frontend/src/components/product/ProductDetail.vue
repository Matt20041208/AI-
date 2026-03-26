<script setup>
import { ref, onMounted, computed, watch } from 'vue'
import { useRoute } from 'vue-router'
import { get, post } from '@/utils/request'

// 获取路由参数
const route = useRoute()
const productId = computed(() => route.params.id)

// 用户信息
const currentUser = ref(null)

// 商品详情数据
const product = ref(null)
const isLoading = ref(false)
const errorMessage = ref('')

// 购买数量
const quantity = ref(1)

// 购物车操作反馈
const cartMessage = ref('')

// 评论相关数据
const comments = ref([])
const isLoadingComments = ref(false)
const commentContent = ref('')
const commentRating = ref(5)
const commentMessage = ref('')
const averageRating = ref(0)

// 当前登录用户ID
const currentUserId = ref(null)

// 获取商品详情
const fetchProductDetails = async () => {
  isLoading.value = true
  errorMessage.value = ''
  try {
    product.value = await get(`/api/product/${productId.value}`)
  } catch (error) {
    console.error('获取商品详情失败:', error)
    errorMessage.value = '获取商品详情失败'
  } finally {
    isLoading.value = false
  }
}

// 获取商品评论
const fetchComments = async () => {
  isLoadingComments.value = true
  try {
    comments.value = await get(`/api/comment/product/${productId.value}`)
    calculateAverageRating()
  } catch (error) {
    console.error('获取评论失败:', error)
  } finally {
    isLoadingComments.value = false
  }
}

// 计算平均评分
const calculateAverageRating = () => {
  if (comments.value.length === 0) {
    averageRating.value = 0
    return
  }
  const total = comments.value.reduce((sum, comment) => sum + comment.rating, 0)
  averageRating.value = (total / comments.value.length).toFixed(1)
}

// 提交评论
const submitComment = async () => {
  if (!commentContent.value.trim()) {
    commentMessage.value = '请填写评论内容'
    return
  }
  
  if (!currentUserId.value) {
    showLoginPrompt()
    return
  }
  
  try {
    await post('/api/comment/add', {
      userId: currentUserId.value,
      productId: product.value.id,
      rating: commentRating.value,
      content: commentContent.value
    })
    
    commentMessage.value = '评论成功'
    commentContent.value = ''
    commentRating.value = 5
    // 重新获取评论列表
    fetchComments()
    // 3秒后清除消息
    setTimeout(() => {
      commentMessage.value = ''
    }, 3000)
  } catch (error) {
    console.error('提交评论失败:', error)
    commentMessage.value = error.message || '评论失败'
    setTimeout(() => {
      commentMessage.value = ''
    }, 3000)
  }
}

// 加入购物车
const addToCart = async () => {
  if (!product.value) return
  
  // 检查用户是否登录
  if (!currentUser.value) {
    // 未登录，显示登录提示
    showLoginPrompt()
    return
  }
  
  try {
    await post('/api/cart/add', {
      productId: product.value.id,
      quantity: quantity.value
    })
    
    cartMessage.value = `已将"${product.value.name}"加入购物车`
    // 3秒后清除消息
    setTimeout(() => {
      cartMessage.value = ''
    }, 3000)
  } catch (error) {
    console.error('加入购物车失败:', error)
    cartMessage.value = '加入购物车失败'
    setTimeout(() => {
      cartMessage.value = ''
    }, 3000)
  }
}

// 收藏相关
const isFavorite = ref(false)
const favoriteMessage = ref('')

// 检查商品是否已收藏
const checkFavoriteStatus = () => {
  if (!currentUser.value || !product.value) {
    isFavorite.value = false
    return
  }
  
  try {
    const favorites = localStorage.getItem('favorites')
    if (favorites) {
      const favoriteList = JSON.parse(favorites)
      isFavorite.value = favoriteList.some(item => item.productId === product.value.id)
    } else {
      isFavorite.value = false
    }
  } catch (error) {
    console.error('检查收藏状态失败:', error)
    isFavorite.value = false
  }
}

// 切换收藏状态
const toggleFavorite = () => {
  if (!currentUser.value) {
    showLoginPrompt()
    return
  }
  
  if (!product.value) return
  
  try {
    const favorites = localStorage.getItem('favorites')
    let favoriteList = favorites ? JSON.parse(favorites) : []
    
    if (isFavorite.value) {
      // 取消收藏
      favoriteList = favoriteList.filter(item => item.productId !== product.value.id)
      favoriteMessage.value = '已取消收藏'
    } else {
      // 添加收藏
      favoriteList.push({
        productId: product.value.id,
        productName: product.value.name,
        productImage: product.value.image,
        productPrice: product.value.price,
        addTime: new Date().toISOString()
      })
      favoriteMessage.value = '已添加到收藏'
    }
    
    localStorage.setItem('favorites', JSON.stringify(favoriteList))
    isFavorite.value = !isFavorite.value
    
    // 3秒后清除消息
    setTimeout(() => {
      favoriteMessage.value = ''
    }, 3000)
  } catch (error) {
    console.error('收藏操作失败:', error)
    favoriteMessage.value = '收藏操作失败'
    setTimeout(() => {
      favoriteMessage.value = ''
    }, 3000)
  }
}

// 浏览历史
const addToViewHistory = (product) => {
  try {
    const history = localStorage.getItem('viewHistory')
    let historyList = history ? JSON.parse(history) : []
    
    // 移除已存在的相同商品
    historyList = historyList.filter(item => item.productId !== product.id)
    
    // 添加到历史记录开头
    historyList.unshift({
      productId: product.id,
      productName: product.name,
      productImage: product.image,
      productPrice: product.price,
      viewTime: new Date().toISOString()
    })
    
    // 限制历史记录数量为20条
    if (historyList.length > 20) {
      historyList = historyList.slice(0, 20)
    }
    
    localStorage.setItem('viewHistory', JSON.stringify(historyList))
  } catch (error) {
    console.error('添加浏览历史失败:', error)
  }
}

// 登录提示相关
const showLoginPromptModal = ref(false)

const showLoginPrompt = () => {
  showLoginPromptModal.value = true
}

const closeLoginPrompt = () => {
  showLoginPromptModal.value = false
}

// 组件挂载时获取商品详情和评论
onMounted(() => {
  // 获取用户信息
  const user = localStorage.getItem('user')
  if (user) {
    currentUser.value = JSON.parse(user)
    currentUserId.value = currentUser.value.id
  }
  
  fetchProductDetails()
  fetchComments()
})

// 监听商品数据变化，当商品加载完成后添加到浏览历史并检查收藏状态
watch(() => product.value, (newProduct) => {
  if (newProduct) {
    addToViewHistory(newProduct)
    checkFavoriteStatus()
  }
}, { immediate: false })
</script>

<template>
  <div class="product-detail-container">
    <h2>商品详情</h2>
    
    <!-- 错误提示 -->
    <div v-if="errorMessage" class="error-message">{{ errorMessage }}</div>
    
    <!-- 购物车操作消息 -->
    <div v-if="cartMessage" class="cart-message">{{ cartMessage }}</div>
    
    <!-- 加载状态 -->
    <div v-if="isLoading" class="loading">加载中...</div>
    
    <!-- 商品详情内容 -->
    <div v-else-if="product" class="product-detail">
      <!-- 商品图片区 -->
      <div class="product-images">
        <div class="main-image">
          <img 
            :src="product.image ? (product.image.startsWith('http') ? product.image : `http://localhost:8080${product.image}`) : 'https://via.placeholder.com/600x400?text=No+Image'" 
            :alt="product.name"
          />
        </div>
      </div>
      
      <!-- 商品信息区 -->
      <div class="product-info">
        <h1 class="product-name">{{ product.name }}</h1>
        <div class="product-price">¥{{ product.price }}</div>
        <div class="product-description">{{ product.description }}</div>
        
        <!-- 商品属性 -->
        <div class="product-attributes">
          <div class="attribute-item">
            <span class="attribute-label">分类：</span>
            <span class="attribute-value">{{ product.categoryName || '未分类' }}</span>
          </div>
          <div class="attribute-item">
            <span class="attribute-label">销量：</span>
            <span class="attribute-value">{{ product.sales || 0 }}</span>
          </div>
          <div class="attribute-item">
            <span class="attribute-label">评分：</span>
            <span class="attribute-value">{{ averageRating }}分</span>
          </div>
        </div>
        
        <!-- 购买数量 -->
        <div class="quantity-selector">
          <span class="quantity-label">数量：</span>
          <button @click="quantity > 1 && quantity--" class="quantity-btn">-</button>
          <input type="number" v-model.number="quantity" min="1" class="quantity-input" />
          <button @click="quantity++" class="quantity-btn">+</button>
        </div>
        
        <!-- 操作按钮 -->
        <div class="action-buttons">
          <button @click="addToCart" class="btn btn-primary">加入购物车</button>
          <button @click="toggleFavorite" class="btn btn-secondary">
            {{ isFavorite ? '已收藏' : '收藏' }}
          </button>
        </div>
        
        <!-- 收藏消息 -->
        <div v-if="favoriteMessage" class="favorite-message">{{ favoriteMessage }}</div>
      </div>
    </div>
    
    <!-- 评论区域 -->
    <div v-if="product" class="comments-section">
      <h3>商品评价</h3>
      
      <!-- 评论统计 -->
      <div class="comments-summary">
        <div class="average-rating">
          <div class="rating-number">{{ averageRating }}</div>
          <div class="rating-label">平均评分</div>
        </div>
        <div class="comments-count">
          共 {{ comments.length }} 条评价
        </div>
      </div>
      
      <!-- 提交评论表单 -->
      <div class="comment-form">
        <h4>发表评价</h4>
        <div class="rating-selector">
          <span class="rating-label">评分：</span>
          <div class="star-rating">
            <span 
              v-for="star in 5" 
              :key="star"
              @click="commentRating = star"
              :class="['star', { active: star <= commentRating }]"
            >
              ★
            </span>
          </div>
        </div>
        <textarea 
          v-model="commentContent" 
          placeholder="请输入您的评价内容..."
          class="comment-textarea"
          rows="4"
        ></textarea>
        <button @click="submitComment" class="submit-btn">提交评价</button>
        <div v-if="commentMessage" class="comment-message">{{ commentMessage }}</div>
      </div>
      
      <!-- 评论列表 -->
      <div class="comments-list">
        <div v-if="isLoadingComments" class="loading">加载评论中...</div>
        <div v-else-if="comments.length === 0" class="no-comments">暂无评价</div>
        <div v-else class="comment-item" v-for="comment in comments" :key="comment.id">
          <div class="comment-header">
            <div class="comment-user">用户{{ comment.userId }}</div>
            <div class="comment-rating">
              <span v-for="star in 5" :key="star" :class="['star', { active: star <= comment.rating }]">★</span>
            </div>
            <div class="comment-time">{{ new Date(comment.createTime).toLocaleString() }}</div>
          </div>
          <div class="comment-content">{{ comment.content }}</div>
          <div v-if="comment.reply" class="comment-reply">
            <div class="reply-label">商家回复：</div>
            <div class="reply-content">{{ comment.reply }}</div>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 登录提示弹窗 -->
    <div v-if="showLoginPromptModal" class="login-prompt-overlay">
      <div class="login-prompt-modal">
        <h3>请先登录</h3>
        <p>您需要先登录才能进行此操作</p>
        <div class="prompt-buttons">
          <router-link to="/login" class="btn btn-primary">去登录</router-link>
          <button @click="closeLoginPrompt" class="btn btn-secondary">取消</button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.product-detail-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 2rem;
}

.error-message {
  background-color: #fff2f0;
  border: 1px solid #ffccc7;
  color: #ff4d4f;
  padding: 1rem;
  border-radius: 4px;
  margin-bottom: 1rem;
}

.cart-message {
  background-color: #f6ffed;
  border: 1px solid #b7eb8f;
  color: #52c41a;
  padding: 1rem;
  border-radius: 4px;
  margin-bottom: 1rem;
}

.loading {
  text-align: center;
  padding: 2rem;
  color: #999;
}

.product-detail {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 2rem;
  margin-bottom: 2rem;
}

.product-images {
  background-color: white;
  padding: 1rem;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.main-image img {
  width: 100%;
  height: auto;
  border-radius: 4px;
}

.product-info {
  background-color: white;
  padding: 2rem;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.product-name {
  font-size: 2rem;
  margin-bottom: 1rem;
  color: #333;
}

.product-price {
  font-size: 2.5rem;
  color: #ff4d4f;
  margin-bottom: 1rem;
  font-weight: bold;
}

.product-description {
  color: #666;
  line-height: 1.6;
  margin-bottom: 1.5rem;
}

.product-attributes {
  margin-bottom: 1.5rem;
}

.attribute-item {
  display: flex;
  margin-bottom: 0.5rem;
}

.attribute-label {
  font-weight: 500;
  color: #333;
  min-width: 80px;
}

.attribute-value {
  color: #666;
}

.quantity-selector {
  display: flex;
  align-items: center;
  margin-bottom: 1.5rem;
}

.quantity-label {
  margin-right: 1rem;
  font-weight: 500;
}

.quantity-btn {
  width: 36px;
  height: 36px;
  border: 1px solid #ddd;
  background-color: white;
  cursor: pointer;
  font-size: 1.2rem;
  transition: all 0.3s;
}

.quantity-btn:hover {
  background-color: #f0f0f0;
}

.quantity-input {
  width: 60px;
  height: 36px;
  border: 1px solid #ddd;
  text-align: center;
  margin: 0 0.5rem;
  font-size: 1rem;
}

.action-buttons {
  display: flex;
  gap: 1rem;
}

.btn {
  padding: 0.75rem 2rem;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 1rem;
  font-weight: 500;
  transition: all 0.3s;
}

.btn-primary {
  background-color: #1890ff;
  color: white;
}

.btn-primary:hover {
  background-color: #40a9ff;
}

.btn-secondary {
  background-color: #f0f0f0;
  color: #333;
}

.btn-secondary:hover {
  background-color: #e0e0e0;
}

.favorite-message {
  margin-top: 1rem;
  padding: 0.5rem 1rem;
  border-radius: 4px;
  background-color: #f6ffed;
  color: #52c41a;
}

.comments-section {
  background-color: white;
  padding: 2rem;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.comments-section h3 {
  margin-bottom: 1.5rem;
  color: #333;
}

.comments-summary {
  display: flex;
  gap: 2rem;
  margin-bottom: 2rem;
  padding: 1rem;
  background-color: #f9f9f9;
  border-radius: 4px;
}

.average-rating {
  text-align: center;
}

.rating-number {
  font-size: 2.5rem;
  font-weight: bold;
  color: #ff4d4f;
}

.rating-label {
  color: #666;
  font-size: 0.9rem;
}

.comments-count {
  display: flex;
  align-items: center;
  color: #666;
}

.comment-form {
  margin-bottom: 2rem;
  padding: 1.5rem;
  background-color: #f9f9f9;
  border-radius: 4px;
}

.comment-form h4 {
  margin-bottom: 1rem;
  color: #333;
}

.rating-selector {
  display: flex;
  align-items: center;
  margin-bottom: 1rem;
}

.rating-label {
  margin-right: 0.5rem;
  font-weight: 500;
}

.star-rating {
  display: flex;
  gap: 0.25rem;
}

.star {
  font-size: 1.5rem;
  color: #ddd;
  cursor: pointer;
  transition: color 0.3s;
}

.star.active {
  color: #ff4d4f;
}

.comment-textarea {
  width: 100%;
  padding: 0.75rem;
  border: 1px solid #ddd;
  border-radius: 4px;
  resize: vertical;
  font-family: inherit;
  margin-bottom: 1rem;
}

.comment-textarea:focus {
  outline: none;
  border-color: #1890ff;
}

.submit-btn {
  background-color: #1890ff;
  color: white;
  border: none;
  padding: 0.75rem 2rem;
  border-radius: 4px;
  cursor: pointer;
  font-size: 1rem;
  font-weight: 500;
  transition: background-color 0.3s;
}

.submit-btn:hover {
  background-color: #40a9ff;
}

.comment-message {
  margin-top: 0.5rem;
  padding: 0.5rem 1rem;
  border-radius: 4px;
  font-size: 0.9rem;
}

.comments-list {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.no-comments {
  text-align: center;
  color: #999;
  padding: 2rem;
}

.comment-item {
  padding: 1.5rem;
  border: 1px solid #eee;
  border-radius: 4px;
}

.comment-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 0.75rem;
}

.comment-user {
  font-weight: 500;
  color: #333;
}

.comment-rating {
  display: flex;
  gap: 0.25rem;
}

.comment-rating .star {
  font-size: 1rem;
  cursor: default;
}

.comment-time {
  color: #999;
  font-size: 0.85rem;
}

.comment-content {
  color: #666;
  line-height: 1.6;
  margin-bottom: 0.75rem;
}

.comment-reply {
  background-color: #f9f9f9;
  padding: 0.75rem;
  border-radius: 4px;
  margin-top: 0.5rem;
}

.reply-label {
  font-weight: 500;
  color: #333;
  margin-bottom: 0.25rem;
}

.reply-content {
  color: #666;
  font-size: 0.9rem;
}

.login-prompt-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.login-prompt-modal {
  background-color: white;
  padding: 2rem;
  border-radius: 8px;
  text-align: center;
  max-width: 400px;
  width: 90%;
}

.login-prompt-modal h3 {
  margin-bottom: 1rem;
  color: #333;
}

.login-prompt-modal p {
  color: #666;
  margin-bottom: 1.5rem;
}

.prompt-buttons {
  display: flex;
  gap: 1rem;
  justify-content: center;
}

.prompt-buttons .btn {
  text-decoration: none;
  display: inline-block;
}

@media (max-width: 768px) {
  .product-detail {
    grid-template-columns: 1fr;
  }
  
  .product-detail-container {
    padding: 1rem;
  }
}
</style>