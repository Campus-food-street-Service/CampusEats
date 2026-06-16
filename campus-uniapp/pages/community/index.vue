<template>
  <view class="page">
    <view class="hero">
      <view class="hero-top">
        <text class="title">社区</text>
        <text class="subtitle">发现校园新鲜事 · 一起拼单更划算</text>
      </view>

      <view class="tabs">
        <view
          class="tab"
          :class="activeTab === 'feed' ? 'tab--active' : ''"
          @click="switchTab('feed')"
        >
          <text class="tab-text">动态</text>
        </view>
        <view
          class="tab"
          :class="activeTab === 'group' ? 'tab--active' : ''"
          @click="switchTab('group')"
        >
          <text class="tab-text">拼单</text>
        </view>
      </view>
    </view>

    <!-- Feed Section -->
    <view v-if="activeTab === 'feed'" class="feed-section">
      <view class="sort-bar">
        <text :class="['sort-btn', feedSort === 'latest' && 'sort-btn--active']" @click="switchSort('latest')">最新</text>
        <text :class="['sort-btn', feedSort === 'hot' && 'sort-btn--active']" @click="switchSort('hot')">热门</text>
      </view>
      <view v-if="isLoading" class="skeleton">
        <view v-for="n in 3" :key="n" class="skeleton-card">
          <view class="skeleton-header">
            <view class="skeleton-avatar" />
            <view class="skeleton-lines">
              <view class="skeleton-line skeleton-line--md" />
              <view class="skeleton-line skeleton-line--sm" />
            </view>
          </view>
          <view class="skeleton-line skeleton-line--lg" />
          <view class="skeleton-line" />
          <view class="skeleton-images">
            <view v-for="m in 3" :key="m" class="skeleton-img" />
          </view>
        </view>
      </view>

      <view v-else-if="feeds.length === 0" class="empty">
        <text class="empty-icon">📝</text>
        <text class="empty-title">还没有动态</text>
        <text class="empty-desc">快来发布第一条校园新鲜事吧</text>
      </view>

      <view v-else class="feed-list">
        <view v-for="feed in feeds" :key="feed.id" class="feed-card">
          <view class="feed-header">
            <view class="feed-avatar-wrapper">
              <image
                v-if="feed.authorAvatar"
                :src="feed.authorAvatar"
                class="feed-avatar"
                mode="aspectFill"
              />
              <view v-else class="feed-avatar-placeholder">
                <text class="feed-avatar-char">{{ feed.authorName.charAt(0) }}</text>
              </view>
            </view>
            <view class="feed-author-info">
              <text class="feed-author-name">{{ feed.authorName }}</text>
              <text class="feed-time">{{ feed.timeText }}</text>
            </view>
            <view v-if="feed.isOwner" class="feed-more" @click.stop="deleteFeed(feed.id)">
              <text class="feed-more-text">⋯</text>
            </view>
          </view>

          <text v-if="feed.content" class="feed-content">{{ feed.content }}</text>

          <view v-if="feed.images && feed.images.length" class="feed-images-grid" :class="'grid-' + Math.min(feed.images.length, 9)">
            <view
              v-for="(img, idx) in feed.images.slice(0, 9)"
              :key="idx"
              class="feed-image-wrap"
              @click="previewImages(feed.images, idx)"
            >
              <image :src="img" class="feed-image" mode="aspectFill" />
              <view v-if="feed.images.length > 9 && idx === 8" class="feed-image-overlay">
                <text class="feed-image-more">+{{ feed.images.length - 9 }}</text>
              </view>
            </view>
          </view>

          <view class="feed-tags" v-if="feed.tags && feed.tags.length">
            <view v-for="tag in feed.tags" :key="tag" class="feed-tag">
              <text class="feed-tag-text">#{{ tag }}</text>
            </view>
          </view>

          <view class="feed-actions">
            <view class="feed-action" @click="toggleLike(feed)">
              <view class="feed-action-icon" :class="feed.isLiked ? 'liked' : ''">
                <text class="feed-action-emoji">{{ feed.isLiked ? '❤️' : '🤍' }}</text>
              </view>
              <text class="feed-action-text" :class="feed.isLiked ? 'liked-text' : ''">
                {{ feed.likeCount }}
              </text>
            </view>

            <view class="feed-action" @click="toggleComments(feed)">
              <view class="feed-action-icon">
                <text class="feed-action-emoji">💬</text>
              </view>
              <text class="feed-action-text">{{ feed.commentCount }}</text>
            </view>

            <view class="feed-action" @click="shareFeed(feed)">
              <view class="feed-action-icon">
                <text class="feed-action-emoji">↗️</text>
              </view>
              <text class="feed-action-text">分享</text>
            </view>
          </view>

          <view v-if="feed.showComments" class="feed-comments">
            <view class="comments-divider" />
            <view v-for="(comment, ci) in feed.comments" :key="ci" class="comment-item">
              <text class="comment-author">{{ comment.authorName }}</text>
              <text class="comment-text">{{ comment.content }}</text>
            </view>
            <view v-if="feed.comments.length === 0" class="comment-empty">
              <text class="comment-empty-text">暂无评论，来说点什么吧</text>
            </view>
            <view class="comment-input-row">
              <input
                v-model="feed.commentInput"
                class="comment-input"
                placeholder="写评论..."
                confirm-type="send"
                @confirm="submitComment(feed)"
              />
              <text class="comment-send" @click="submitComment(feed)">发送</text>
            </view>
          </view>
        </view>

        <view v-if="feedTotal > 0" class="bottom">
          <text v-if="loadingMore" class="bottom-text">加载中…</text>
          <text v-else-if="noMoreFeed" class="bottom-text">没有更多了</text>
          <text v-else class="bottom-text">上拉加载更多</text>
        </view>
      </view>
    </view>

    <!-- Group Order Section -->
    <view v-if="activeTab === 'group'" class="group-section">
      <view v-if="isLoading" class="skeleton">
        <view v-for="n in 3" :key="n" class="group-skeleton-card">
          <view class="skeleton-line skeleton-line--lg" />
          <view class="skeleton-line" />
          <view class="skeleton-line skeleton-line--sm" />
          <view class="skeleton-footer">
            <view class="skeleton-avatars">
              <view v-for="m in 3" :key="m" class="skeleton-avatar-sm" />
            </view>
            <view class="skeleton-btn" />
          </view>
        </view>
      </view>

      <view v-else-if="groups.length === 0" class="empty">
        <text class="empty-icon">🤝</text>
        <text class="empty-title">暂无拼单</text>
        <text class="empty-desc">快来发起第一个拼单吧</text>
        <button class="empty-btn" @click="createGroupOrder">发起拼单</button>
      </view>

      <view v-else class="group-list">
        <view
          v-for="group in groups"
          :key="group.id"
          class="group-card"
          :class="group.isExpired ? 'group-card--expired' : ''"
          @click="openGroupDetail(group.id)"
        >
          <view class="gc-top">
            <text class="gc-shop">{{ group.shopName }}</text>
            <view v-if="group.isJoined" class="gc-joined"><text class="gc-joined-text">已加入</text></view>
          </view>
          <text class="gc-title">{{ group.title }}</text>
          <text v-if="group.description" class="gc-desc">{{ group.description }}</text>

          <view class="gc-progress">
            <view class="gc-progress-bar">
              <view class="gc-progress-fill" :style="{ width: Math.min(100, (group.currentCount / group.targetCount) * 100) + '%' }" />
            </view>
            <text class="gc-progress-text">{{ group.currentCount }}/{{ group.targetCount }}人</text>
          </view>

          <view class="gc-footer">
            <text class="gc-deadline">⏰ {{ group.countdownText }}后截止</text>
            <text class="gc-creator">{{ group.creatorName }}</text>
          </view>
        </view>

        <view v-if="groupTotal > 0" class="bottom">
          <text v-if="loadingMore" class="bottom-text">加载中…</text>
          <text v-else-if="noMoreGroup" class="bottom-text">没有更多了</text>
          <text v-else class="bottom-text">上拉加载更多</text>
        </view>
      </view>
    </view>

    <!-- Floating Action Button -->
    <view class="fab" @click="onFabClick">
      <text class="fab-text">{{ activeTab === 'feed' ? '✏️' : '➕' }}</text>
    </view>
  </view>
</template>

<script setup>
import { computed, ref } from 'vue'
import { onPullDownRefresh, onReachBottom, onShow } from '@dcloudio/uni-app'
import { get, post, del } from '../../utils/request.js'
import { useUserStore } from '../../stores/user.js'
import { appConfig } from '../../config/index.js'

const userStore = useUserStore()

// ─── Tabs ────────────────────────────────────────────────────────────────────
const activeTab = ref('feed')

function switchTab(tab) {
  activeTab.value = tab
  if (tab === 'feed') {
    feedPage.value = 1
    loadFeed()
  } else {
    groupPage.value = 1
    loadGroups()
  }
}

// ─── Shared state ─────────────────────────────────────────────────────────────
const isLoading = ref(true)
const loadingMore = ref(false)
const feedSort = ref('latest')
const feedPage = ref(1)
const groupPage = ref(1)
const feedPageSize = 10
const groupPageSize = 5
const feedTotal = ref(0)

// ─── Feed data & logic ────────────────────────────────────────────────────────

const feeds = ref([])

const noMoreFeed = computed(() => {
  return feeds.value.length >= feedTotal.value && feedTotal.value > 0
})

function formatTimeText(createTime) {
  if (!createTime) return ''
  const now = Date.now()
  const then = new Date(createTime).getTime()
  const diff = now - then
  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return Math.floor(diff / 60000) + '分钟前'
  if (diff < 86400000) return Math.floor(diff / 3600000) + '小时前'
  if (diff < 604800000) return Math.floor(diff / 86400000) + '天前'
  const d = new Date(createTime)
  return `${d.getMonth() + 1}/${d.getDate()}`
}

function resolveUrl(path) {
  if (!path) return ''
  if (path.startsWith('http://') || path.startsWith('https://')) return path
  const baseUrl = appConfig.baseUrl.replace(/\/$/, '')
  return baseUrl + path
}

function parseImages(raw) {
  if (!raw) return []
  if (Array.isArray(raw)) return raw.map(resolveUrl)
  try {
    const parsed = JSON.parse(raw)
    return parsed.map(resolveUrl)
  } catch {
    return []
  }
}

function mapPost(post) {
  return {
    id: post.id,
    authorName: post.userNickname || '匿名用户',
    authorAvatar: resolveUrl(post.userAvatar),
    content: post.content || '',
    images: parseImages(post.images),
    tags: [],
    likeCount: post.likeCount || 0,
    commentCount: post.commentCount || 0,
    isLiked: Boolean(post.liked),
    showComments: false,
    commentInput: '',
    comments: [],
    timeText: formatTimeText(post.createTime),
    isOwner: post.userId === userStore.userId,
    createTime: post.createTime
  }
}

function switchSort(sort) {
  feedSort.value = sort
  feedPage.value = 1
  loadFeed()
}

async function loadFeed(append = false) {
  if (!append) {
    isLoading.value = true
  }

  try {
    const res = await get('/student/community/feed', {
      pageNum: feedPage.value,
      pageSize: feedPageSize,
      sort: feedSort.value
    })

    if (res && res.code === 200) {
      const rows = res.rows || []
      const total = res.total || 0
      feedTotal.value = total

      const mapped = rows.map(mapPost)

      if (append) {
        feeds.value = [...feeds.value, ...mapped]
      } else {
        feeds.value = mapped
      }
    }
  } catch (e) {
    console.warn('Failed to load feed:', e)
  } finally {
    isLoading.value = false
  }
}

async function loadComments(feed) {
  try {
    const res = await get(`/student/community/post/${feed.id}/comments`, {
      pageNum: 1,
      pageSize: 50
    })
    if (res && res.code === 200 && res.data) {
      const pageData = res.data
      const commentList = pageData.list || []
      feed.comments = commentList.map((c) => ({
        id: c.id,
        authorName: c.userNickname || '匿名',
        content: c.content
      }))
      feed.commentCount = pageData.total || commentList.length
    }
  } catch {
    // ignore
  }
}

async function toggleLike(feed) {
  const wasLiked = feed.isLiked
  // Optimistic update
  feed.isLiked = !feed.isLiked
  feed.likeCount += feed.isLiked ? 1 : -1

  try {
    const res = await post(`/student/community/post/${feed.id}/like`)
    if (res && res.code === 200) {
      // Refresh like count from backend
      try {
        const countRes = await get(`/student/community/post/${feed.id}/like/count`)
        if (countRes && countRes.code === 200 && typeof countRes.data === 'number') {
          feed.likeCount = countRes.data
        }
      } catch {
        // keep optimistic count
      }
    } else {
      // Revert on failure
      feed.isLiked = wasLiked
      feed.likeCount += feed.isLiked ? 1 : -1
    }
  } catch {
    // Revert on failure
    feed.isLiked = wasLiked
    feed.likeCount += feed.isLiked ? 1 : -1
    uni.showToast({ title: '操作失败', icon: 'none' })
  }
}

async function toggleComments(feed) {
  feed.showComments = !feed.showComments
  if (feed.showComments && feed.comments.length === 0) {
    await loadComments(feed)
  }
}

async function submitComment(feed) {
  const text = (feed.commentInput || '').trim()
  if (!text) return

  try {
    const res = await post(`/student/community/post/${feed.id}/comment`, {
      content: text
    })
    if (res && res.code === 200) {
      feed.commentInput = ''
      feed.commentCount += 1
      // Reload comments to get the new one with user info
      await loadComments(feed)
    } else {
      uni.showToast({ title: res.msg || '评论失败', icon: 'none' })
    }
  } catch {
    uni.showToast({ title: '评论失败', icon: 'none' })
  }
}

function shareFeed(feed) {
  uni.showToast({ title: '分享功能开发中', icon: 'none' })
}

async function deleteFeed(feedId) {
  uni.showModal({
    title: '删除动态',
    content: '确定要删除这条动态吗？',
    async success(res) {
      if (res.confirm) {
        try {
          const delRes = await del(`/student/community/post/${feedId}`)
          if (delRes && delRes.code === 200) {
            const idx = feeds.value.findIndex((f) => f.id === feedId)
            if (idx !== -1) {
              feeds.value.splice(idx, 1)
              feedTotal.value = Math.max(0, feedTotal.value - 1)
            }
            uni.showToast({ title: '已删除', icon: 'success' })
          } else {
            uni.showToast({ title: delRes?.msg || '删除失败', icon: 'none' })
          }
        } catch {
          uni.showToast({ title: '删除失败', icon: 'none' })
        }
      }
    }
  })
}

function previewImages(images, current) {
  uni.previewImage({
    urls: images,
    current: current
  })
}

// ─── Group order data & logic ─────────────────────────────────────────────────

const groups = ref([])
const groupTotal = ref(0)

const visibleGroups = computed(() => {
  return groups.value.slice(0, groupPage.value * groupPageSize)
})

const noMoreGroup = computed(() => visibleGroups.value.length >= groupTotal.value)

function mapGroup(row) {
  const members = row.members || []
  const deadline = row.deadlineTime ? new Date(row.deadlineTime).getTime() : 0
  const now = Date.now()
  const diff = deadline - now
  let countdownStr = ''
  if (diff <= 0) {
    countdownStr = '已截止'
  } else {
    const hours = Math.floor(diff / 3600000)
    const minutes = Math.floor((diff % 3600000) / 60000)
    if (hours >= 24) countdownStr = `${Math.floor(hours / 24)}天${hours % 24}小时`
    else if (hours > 0) countdownStr = `${hours}小时${minutes}分`
    else countdownStr = `${minutes}分钟`
  }

  return {
    id: row.groupOrderId,
    shopName: row.shopName || '店铺',
    title: row.title || '拼单',
    description: row.description || '',
    destination: row.destination || '',
    creatorName: row.creatorName || '同学',
    targetCount: row.targetCount || 2,
    currentCount: row.currentCount || members.length || 1,
    isJoined: members.some(member => Number(member.userId) === Number(row.currentUserId || userStore.userId)),
    isFull: Number(row.currentCount || 0) >= Number(row.targetCount || 0),
    isExpired: row.status !== '0' || diff <= 0,
    countdownText: countdownStr
  }
}

async function loadGroups(append = false) {
  if (!append) isLoading.value = true
  try {
    const res = await get('/api/groupOrder/active/list', {
      pageNum: groupPage.value,
      pageSize: groupPageSize
    })
    const rows = (res.rows || []).map(mapGroup)
    groupTotal.value = res.total || rows.length
    groups.value = append ? [...groups.value, ...rows] : rows
  } catch (e) {
    console.warn('Failed to load group orders:', e)
    if (!append) groups.value = []
  } finally {
    isLoading.value = false
  }
}

function createGroupOrder() {
  uni.navigateTo({ url: '/pages/community/group-order' })
}

function openGroupDetail(groupId) {
  uni.navigateTo({
    url: `/pages/community/group-order?id=${encodeURIComponent(String(groupId))}`
  })
}

// ─── Floating Action Button ──────────────────────────────────────────────────

function onFabClick() {
  if (activeTab.value === 'feed') {
    uni.navigateTo({ url: '/pages/community/post' })
  } else {
    uni.navigateTo({ url: '/pages/community/group-order' })
  }
}

// ─── Pagination ───────────────────────────────────────────────────────────────

async function loadMore() {
  if (loadingMore.value) return
  if (activeTab.value === 'feed') {
    if (noMoreFeed.value) return
    loadingMore.value = true
    feedPage.value += 1
    try {
      await loadFeed(true)
    } catch {
      feedPage.value -= 1
    }
    loadingMore.value = false
  } else {
    if (noMoreGroup.value) return
    loadingMore.value = true
    groupPage.value += 1
    try {
      await loadGroups(true)
    } catch {
      groupPage.value -= 1
    }
    loadingMore.value = false
  }
}

// ─── Lifecycle ────────────────────────────────────────────────────────────────

onShow(() => {
  if (activeTab.value === 'feed') {
    loadFeed()
  } else {
    loadGroups()
  }
})

onPullDownRefresh(async () => {
  if (activeTab.value === 'feed') {
    feedPage.value = 1
    await loadFeed()
  } else {
    groupPage.value = 1
    await loadGroups()
  }
  uni.stopPullDownRefresh()
})

onReachBottom(() => {
  loadMore()
})
</script>

<style scoped>
/* ─── Page ──────────────────────────────────────────────────────────────────── */
.page {
  padding-bottom: 120rpx;
  background: #f7f7f7;
  min-height: 100vh;
}

/* ─── Hero / Tabs ──────────────────────────────────────────────────────────── */
.hero {
  padding: 32rpx 24rpx 0;
  background: linear-gradient(135deg, #ff8f3d, #ff6b35);
  color: #fff;
}

.hero-top {
  display: flex;
  flex-direction: column;
  gap: 6rpx;
  margin-bottom: 20rpx;
}

.title {
  font-size: 44rpx;
  font-weight: 900;
}

.subtitle {
  font-size: 24rpx;
  opacity: 0.9;
}

.tabs {
  display: flex;
  gap: 0;
  margin-top: 4rpx;
}

.tab {
  flex: 1;
  padding: 22rpx 0 18rpx;
  text-align: center;
  position: relative;
  transition: all 0.2s;
}

.tab::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 20%;
  right: 20%;
  height: 4rpx;
  border-radius: 2rpx;
  background: transparent;
  transition: background 0.25s;
}

.tab--active::after {
  background: #fff;
}

.tab-text {
  font-size: 30rpx;
  font-weight: 700;
  opacity: 0.7;
  transition: opacity 0.25s;
}

.tab--active .tab-text {
  opacity: 1;
}

/* ─── Skeleton ──────────────────────────────────────────────────────────────── */
.skeleton {
  padding: 24rpx;
}

.skeleton-card,
.group-skeleton-card {
  background: #fff;
  border-radius: 20rpx;
  padding: 28rpx;
  margin-bottom: 20rpx;
}

.skeleton-header {
  display: flex;
  align-items: center;
  gap: 16rpx;
  margin-bottom: 20rpx;
}

.skeleton-avatar {
  width: 72rpx;
  height: 72rpx;
  border-radius: 50%;
  background: linear-gradient(90deg, #f0f0f0 25%, #e8e8e8 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s infinite;
}

.skeleton-avatar-sm {
  width: 48rpx;
  height: 48rpx;
  border-radius: 50%;
  background: linear-gradient(90deg, #f0f0f0 25%, #e8e8e8 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s infinite;
}

.skeleton-lines {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 10rpx;
}

.skeleton-line {
  height: 18rpx;
  border-radius: 6rpx;
  background: linear-gradient(90deg, #f0f0f0 25%, #e8e8e8 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s infinite;
}

.skeleton-line--sm {
  width: 40%;
}

.skeleton-line--md {
  width: 55%;
}

.skeleton-line--lg {
  width: 85%;
}

.skeleton-images {
  display: flex;
  gap: 8rpx;
  margin-top: 16rpx;
}

.skeleton-img {
  width: 200rpx;
  height: 200rpx;
  border-radius: 12rpx;
  background: linear-gradient(90deg, #f0f0f0 25%, #e8e8e8 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s infinite;
}

.skeleton-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 20rpx;
}

.skeleton-avatars {
  display: flex;
}

.skeleton-btn {
  width: 140rpx;
  height: 52rpx;
  border-radius: 26rpx;
  background: linear-gradient(90deg, #f0f0f0 25%, #e8e8e8 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s infinite;
}

@keyframes shimmer {
  0% { background-position: 200% 0; }
  100% { background-position: -200% 0; }
}

/* ─── Empty ─────────────────────────────────────────────────────────────────── */
.empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 120rpx 48rpx;
}

.empty-icon {
  font-size: 80rpx;
  margin-bottom: 20rpx;
}

.empty-title {
  font-size: 32rpx;
  font-weight: 700;
  color: #333;
  margin-bottom: 8rpx;
}

.empty-desc {
  font-size: 26rpx;
  color: #999;
}

/* ─── Feed Cards ───────────────────────────────────────────────────────────── */
.sort-bar { display: flex; gap: 24rpx; padding: 16rpx 28rpx; }
.sort-btn { font-size: 26rpx; color: #999; padding: 8rpx 20rpx; border-radius: 20rpx; }
.sort-btn--active { color: #ff6b35; font-weight: 700; background: rgba(255,107,53,0.1); }

.feed-section,
.group-section {
  padding: 20rpx 24rpx;
}

.feed-list,
.group-list {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.feed-card {
  background: #fff;
  border-radius: 20rpx;
  padding: 28rpx;
}

/* Feed Header */
.feed-header {
  display: flex;
  align-items: center;
  gap: 16rpx;
  margin-bottom: 16rpx;
}

.feed-avatar-wrapper {
  width: 72rpx;
  height: 72rpx;
  border-radius: 50%;
  overflow: hidden;
  flex-shrink: 0;
}

.feed-avatar {
  width: 100%;
  height: 100%;
}

.feed-avatar-placeholder {
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #ff8f3d, #ff6b35);
  display: flex;
  align-items: center;
  justify-content: center;
}

.feed-avatar-char {
  color: #fff;
  font-size: 30rpx;
  font-weight: 700;
}

.feed-author-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 4rpx;
}

.feed-author-name {
  font-size: 28rpx;
  font-weight: 700;
  color: #222;
}

.feed-time {
  font-size: 22rpx;
  color: #999;
}

.feed-more {
  width: 48rpx;
  height: 48rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.feed-more-text {
  font-size: 36rpx;
  color: #999;
  font-weight: 700;
}

/* Feed Content */
.feed-content {
  font-size: 28rpx;
  color: #333;
  line-height: 1.7;
  white-space: pre-wrap;
  margin-bottom: 16rpx;
}

/* Feed Images Grid */
.feed-images-grid {
  display: grid;
  gap: 6rpx;
  margin-bottom: 16rpx;
  border-radius: 12rpx;
  overflow: hidden;
}

.grid-1 {
  grid-template-columns: 1fr;
}

.grid-1 .feed-image {
  height: 380rpx;
}

.grid-2 {
  grid-template-columns: 1fr 1fr;
}

.grid-2 .feed-image {
  height: 260rpx;
}

.grid-3 {
  grid-template-columns: 1fr 1fr 1fr;
}

.grid-3 .feed-image {
  height: 200rpx;
}

.grid-4 {
  grid-template-columns: 1fr 1fr;
}

.grid-4 .feed-image {
  height: 200rpx;
}

.grid-5,
.grid-6 {
  grid-template-columns: 1fr 1fr 1fr;
}

.grid-5 .feed-image,
.grid-6 .feed-image {
  height: 200rpx;
}

.grid-7,
.grid-8,
.grid-9 {
  grid-template-columns: 1fr 1fr 1fr;
}

.grid-7 .feed-image,
.grid-8 .feed-image,
.grid-9 .feed-image {
  height: 200rpx;
}

.feed-image-wrap {
  position: relative;
  overflow: hidden;
}

.feed-image {
  width: 100%;
  height: 100%;
  display: block;
  object-fit: cover;
}

.feed-image-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.45);
  display: flex;
  align-items: center;
  justify-content: center;
}

.feed-image-more {
  color: #fff;
  font-size: 32rpx;
  font-weight: 700;
}

/* Feed Tags */
.feed-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 10rpx;
  margin-bottom: 16rpx;
}

.feed-tag {
  padding: 6rpx 14rpx;
  border-radius: 8rpx;
  background: #fff4ed;
}

.feed-tag-text {
  font-size: 22rpx;
  color: #ff6b35;
  font-weight: 600;
}

/* Feed Actions */
.feed-actions {
  display: flex;
  gap: 32rpx;
  padding-top: 18rpx;
  border-top: 1rpx solid #f0f0f0;
}

.feed-action {
  display: flex;
  align-items: center;
  gap: 8rpx;
  padding: 8rpx 0;
}

.feed-action-icon {
  transition: transform 0.15s;
}

.feed-action-icon.liked {
  animation: likePop 0.35s ease;
}

@keyframes likePop {
  0% { transform: scale(1); }
  30% { transform: scale(1.35); }
  60% { transform: scale(0.9); }
  100% { transform: scale(1); }
}

.feed-action-emoji {
  font-size: 32rpx;
}

.feed-action-text {
  font-size: 24rpx;
  color: #999;
}

.feed-action-text.liked-text {
  color: #ff6b35;
}

/* Feed Comments */
.feed-comments {
  margin-top: 16rpx;
}

.comments-divider {
  height: 1rpx;
  background: #f0f0f0;
  margin-bottom: 14rpx;
}

.comment-item {
  display: flex;
  gap: 8rpx;
  margin-bottom: 10rpx;
  flex-wrap: wrap;
}

.comment-author {
  font-size: 24rpx;
  color: #ff6b35;
  font-weight: 600;
}

.comment-text {
  font-size: 24rpx;
  color: #555;
  flex: 1;
}

.comment-empty {
  padding: 16rpx 0;
}

.comment-empty-text {
  font-size: 24rpx;
  color: #ccc;
}

.comment-input-row {
  display: flex;
  align-items: center;
  gap: 12rpx;
  margin-top: 16rpx;
  padding: 10rpx 16rpx;
  background: #f8f8f8;
  border-radius: 12rpx;
}

.comment-input {
  flex: 1;
  font-size: 24rpx;
  height: 52rpx;
  line-height: 52rpx;
}

.comment-send {
  font-size: 24rpx;
  color: #ff6b35;
  font-weight: 700;
  padding: 6rpx 12rpx;
}

/* ─── Group Order Cards ────────────────────────────────────────────────────── */
.group-card {
  background: #fff;
  border-radius: 20rpx;
  padding: 24rpx;
}

.group-card--expired {
  opacity: 0.5;
}

.gc-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 8rpx;
}

.gc-shop {
  font-size: 24rpx;
  color: #ff6b35;
  font-weight: 700;
}

.gc-joined {
  padding: 4rpx 14rpx;
  border-radius: 999rpx;
  background: #e8f5e9;
}

.gc-joined-text {
  font-size: 20rpx;
  color: #2e7d32;
  font-weight: 700;
}

.gc-title {
  display: block;
  font-size: 32rpx;
  font-weight: 700;
  color: #222;
  margin-bottom: 6rpx;
}

.gc-desc {
  display: block;
  font-size: 24rpx;
  color: #999;
  margin-bottom: 16rpx;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.gc-progress {
  display: flex;
  align-items: center;
  gap: 14rpx;
  margin-bottom: 16rpx;
}

.gc-progress-bar {
  flex: 1;
  height: 10rpx;
  border-radius: 999rpx;
  background: #f0f0f0;
  overflow: hidden;
}

.gc-progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #ff8f3d, #ff6b35);
  border-radius: 999rpx;
}

.gc-progress-text {
  font-size: 24rpx;
  color: #666;
  font-weight: 700;
  flex-shrink: 0;
}

.gc-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-top: 14rpx;
  border-top: 1rpx solid #f5f5f5;
}

.gc-deadline {
  font-size: 24rpx;
  color: #ff6b35;
  font-weight: 600;
}

.gc-creator {
  font-size: 22rpx;
  color: #999;
}

/* ─── Bottom ────────────────────────────────────────────────────────────────── */
.bottom {
  display: flex;
  justify-content: center;
  padding: 28rpx 0;
}

.bottom-text {
  font-size: 24rpx;
  color: #bbb;
}

/* ─── FAB ──────────────────────────────────────────────────────────────────── */
.fab {
  position: fixed;
  bottom: 120rpx;
  right: 32rpx;
  width: 96rpx;
  height: 96rpx;
  border-radius: 50%;
  background: linear-gradient(135deg, #ff8f3d, #ff6b35);
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 8rpx 24rpx rgba(255, 107, 53, 0.35);
  z-index: 100;
}

.fab:active {
  transform: scale(0.92);
  transition: transform 0.1s;
}

.fab-text {
  font-size: 40rpx;
}
</style>
