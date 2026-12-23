<template>
	<view class="page page-with-tab safe-top home-page">
		<view class="home-bg"></view>
		<view class="home-content">
			<view class="container">
				<view class="brand-row">
					<view class="flex-1">
						<view class="brand-title-row">
							<text class="brand-title">喵籍</text>
							<text class="brand-paw">🐾</text>
						</view>
						<text class="brand-sub">校园观猫图鉴 · 每一只都有名字</text>
					</view>
					<view class="user-avatar" @click="goMine">{{ avatarChar }}</view>
				</view>

				<view class="search-shell">
					<text class="search-icon" @click="doSearch">⌕</text>
					<input class="search-input" v-model="keyword" confirm-type="search" maxlength="30" placeholder="搜索名字 / 毛色" placeholder-class="placeholder" @confirm="doSearch" />
					<view v-if="keyword" class="search-clear" @click="clearKeyword">×</view>
					<view v-else class="history-toggle" :class="{ on: showHistory }" @click="toggleHistory">⌘</view>
				</view>

				<view v-if="showHistory" class="history-panel card">
					<view class="flex-between history-head">
						<text class="history-title">最近搜索</text>
						<text class="history-hint">仅保存在本机</text>
					</view>
					<view v-if="history.length" class="history-list">
						<view v-for="item in history" :key="item" class="history-chip" @click="useHistory(item)">{{ item }}</view>
					</view>
					<text v-else class="history-empty">还没有搜索记录，试试输入“橘白”或“图书馆”。</text>
				</view>

				<scroll-view class="quick-scroll" scroll-x :show-scrollbar="false">
					<view class="quick-row">
						<view v-for="item in quickFilters" :key="item.key" class="quick-chip" :class="{ active: activeQuick === item.key }" @click="chooseQuick(item.key)">{{ item.label }}</view>
					</view>
				</scroll-view>
			</view>

			<view class="container list-area">
				<view class="result-head">
					<view class="flex result-left">
						<text class="result-title">图鉴</text>
						<text class="result-count">{{ state === 'ready' ? '找到 ' + total + ' 只' : '每一只都值得被记住' }}</text>
					</view>
					<text class="sort-hint">按最近更新 ↓</text>
				</view>

				<view v-if="state === 'loading'" class="state-card card">
					<state-view state="loading" loading-title="正在寻找校园里的猫咪…" loading-text="正在整理大家记录的档案" />
				</view>
				<view v-else-if="state === 'error'" class="state-card card">
					<state-view state="error" :error-text="errorMsg" @retry="refreshList(true)" />
				</view>
				<view v-else-if="cats.length === 0" class="state-card card">
					<state-view state="empty" :empty-title="emptyTitle" :empty-text="emptyText" :action-text="emptyActionText" @action="onEmptyAction" />
				</view>
				<view v-else class="cat-grid">
					<view v-for="cat in cats" :key="cat.id" class="grid-cell rise">
						<cat-card :cat="cat" @select="goDetail" />
					</view>
				</view>

				<view v-if="state === 'ready' && cats.length > 0 && page < pages" class="load-more" :class="{ disabled: loadingMore }" @click="loadMore">
					<text>{{ loadingMore ? '正在翻到下一页…' : '再看下一页 · 还有 ' + (total - cats.length) + ' 只' }}</text>
				</view>

				<view v-if="state === 'ready'" class="prototype-note">
					<text>🐾 原型演示数据 · 同一份档案在详情与我的页面实时同步</text>
				</view>
			</view>
		</view>

		<view class="fab" @click="goCreate"><text class="fab-plus">＋</text></view>
		<app-tabbar active="home" />
	</view>
</template>

<script>
	import { listCats, localSearch } from '../../api/cats.js'
	import { getStoredUser, getToken } from '../../utils/request.js'

	export default {
		data: function() {
			return {
				user: {},
				keyword: '',
				activeKeyword: '',
				activeQuick: 'all',
				quickFilters: [
					{ key: 'all', label: '全部', params: {} },
					{ key: 'in', label: '在校', params: { lifeStatus: '在校' } },
					{ key: 'friendly', label: '亲人', params: { friendliness: '亲人' } },
					{ key: 'unsterilized', label: '未绝育', params: { sterilized: 0 } },
					{ key: 'observe', label: '需留意', params: { healthStatus: '需观察' } }
				],
				history: [],
				showHistory: false,
				state: 'loading',
				errorMsg: '',
				cats: [],
				page: 1,
				size: 4,
				total: 0,
				pages: 0,
				loadingMore: false
			}
		},
		computed: {
			avatarChar: function() {
				const nickname = (this.user && this.user.nickname) || '同'
				return nickname.charAt(0)
			},
			hasFilter: function() { return this.activeQuick !== 'all' || !!this.activeKeyword },
			emptyTitle: function() {
				if (this.activeKeyword) return '没有找到“' + this.activeKeyword + '”相关的猫咪'
				return '这个筛选下还没有猫咪档案'
			},
			emptyText: function() {
				return this.hasFilter ? '换个关键词或筛选条件，也可以记录新遇见的猫。' : '成为第一个记录者，给遇见的猫咪建一份档案吧。'
			},
			emptyActionText: function() { return this.hasFilter ? '清空筛选，看看全部' : '＋ 新建猫咪档案' }
		},
		onShow: function() {
			if (!getToken()) {
				uni.reLaunch({ url: '/pages/login/login' })
				return
			}
			this.user = getStoredUser() || { nickname: '同学' }
			this.history = localSearch.all()
			this.refreshList(true)
		},
		methods: {
			currentParams: function(extra) {
				const quick = this.quickFilters.find((item) => item.key === this.activeQuick) || { params: {} }
				const params = Object.assign({ keyword: this.activeKeyword || undefined }, quick.params, extra || {})
				return params
			},
			refreshList: function(showLoading) {
				if (showLoading) this.state = 'loading'
				this.errorMsg = ''
				this.showHistory = false
				const params = this.currentParams({ page: 1, size: this.size })
				listCats(params).then((result) => {
					this.cats = result.list || []
					this.total = result.total || 0
					this.page = result.page || 1
					this.pages = result.pages || 0
					this.state = 'ready'
				}).catch((err) => {
					this.state = 'error'
					this.errorMsg = (err && err.message) || '加载图鉴失败，请稍后再试'
				})
			},
			loadMore: function() {
				if (this.loadingMore || this.page >= this.pages) return
				this.loadingMore = true
				const nextPage = this.page + 1
				const params = this.currentParams({ page: nextPage, size: this.size })
				listCats(params).then((result) => {
					const existing = {}
					this.cats.forEach((cat) => { existing[cat.id] = true })
					this.cats = this.cats.concat((result.list || []).filter((cat) => !existing[cat.id]))
					this.page = result.page || nextPage
					this.pages = result.pages || 0
					this.total = result.total || this.total
				}).catch((err) => {
					uni.showToast({ title: (err && err.message) || '暂时没有更多了', icon: 'none' })
				}).then(() => { this.loadingMore = false })
			},
			doSearch: function() {
				const text = String(this.keyword || '').trim()
				this.activeKeyword = text
				this.keyword = text
				if (text) this.history = localSearch.push(text)
				this.refreshList(true)
			},
			clearKeyword: function() {
				this.keyword = ''
				this.activeKeyword = ''
				this.refreshList(true)
			},
			chooseQuick: function(key) {
				if (this.activeQuick === key) return
				this.activeQuick = key
				this.refreshList(true)
			},
			toggleHistory: function() {
				this.showHistory = !this.showHistory
				if (this.showHistory) this.history = localSearch.all()
			},
			useHistory: function(text) {
				this.keyword = text
				this.doSearch()
			},
			clearFilters: function() {
				this.keyword = ''
				this.activeKeyword = ''
				this.activeQuick = 'all'
				this.refreshList(true)
			},
			onEmptyAction: function() {
				if (this.hasFilter) this.clearFilters()
				else this.goCreate()
			},
			goDetail: function(id) {
				uni.navigateTo({ url: '/pages/cat/detail?id=' + id })
			},
			goCreate: function() {
				uni.navigateTo({ url: '/pages/cat/edit' })
			},
			goMine: function() {
				uni.reLaunch({ url: '/pages/mine/mine' })
			}
		}
	}
</script>

<style scoped>
	.home-page { background: #fbf7f1; }
	.home-bg { position: absolute; left: 0; right: 0; top: 0; height: 520rpx; background: linear-gradient(180deg, #fff0e2 0%, rgba(251, 247, 241, 0) 100%); pointer-events: none; }
	.home-content { position: relative; z-index: 1; }
	.brand-row { display: flex; align-items: center; padding-top: 26rpx; }
	.brand-title-row { display: flex; align-items: center; }
	.brand-title { font-size: 54rpx; line-height: 1.25; font-weight: 900; letter-spacing: 3rpx; color: #2b2622; font-family: "STSong", "Songti SC", "SimSun", serif; }
	.brand-paw { margin-left: 10rpx; font-size: 28rpx; transform: rotate(16deg); }
	.brand-sub { display: block; margin-top: 2rpx; font-size: 24rpx; color: #8f8275; letter-spacing: 1rpx; }
	.user-avatar { width: 76rpx; height: 76rpx; border-radius: 50%; background: linear-gradient(145deg, #f58b65, #e96042); color: #fffaf5; font-size: 31rpx; font-weight: 800; display: flex; align-items: center; justify-content: center; box-shadow: 0 8rpx 18rpx rgba(226, 101, 68, 0.23); border: 4rpx solid rgba(255, 248, 241, 0.8); }
	.search-shell { margin-top: 28rpx; height: 88rpx; display: flex; align-items: center; padding: 0 22rpx; background: #fffdf9; border: 2rpx solid #efe3d5; border-radius: 26rpx; box-shadow: 0 8rpx 24rpx rgba(109, 76, 43, 0.055); }
	.search-icon { font-size: 42rpx; line-height: 1; color: #b28972; margin-right: 12rpx; transform: rotate(-18deg); }
	.search-input { flex: 1; height: 84rpx; line-height: 84rpx; font-size: 27rpx; color: #2c2723; }
	.search-clear, .history-toggle { width: 52rpx; height: 52rpx; border-radius: 50%; display: flex; align-items: center; justify-content: center; background: #f7eee3; color: #9e806c; font-size: 30rpx; line-height: 1; }
	.history-toggle.on { background: #fff0e9; color: #e06446; }
	.history-panel { margin-top: 16rpx; padding: 22rpx 24rpx; border-radius: 26rpx; }
	.history-head { margin-bottom: 14rpx; }
	.history-title { font-size: 25rpx; font-weight: 800; color: #4c4139; }
	.history-hint { font-size: 21rpx; color: #9e9185; }
	.history-list { display: flex; flex-wrap: wrap; gap: 12rpx; }
	.history-chip { padding: 8rpx 20rpx; border-radius: 999rpx; background: #fff4ea; color: #995d3e; font-size: 23rpx; }
	.history-empty { font-size: 23rpx; color: #938679; line-height: 1.65; }
	.quick-scroll { margin-top: 24rpx; width: 100%; white-space: nowrap; }
	.quick-row { display: inline-flex; gap: 14rpx; padding-right: 20rpx; }
	.quick-chip { display: inline-flex; align-items: center; justify-content: center; height: 58rpx; padding: 0 28rpx; border-radius: 999rpx; border: 2rpx solid #eadccb; background: rgba(255, 253, 249, 0.72); color: #73665b; font-size: 24rpx; font-weight: 600; }
	.quick-chip.active { border-color: #342d28; background: #342d28; color: #fffaf5; font-weight: 700; }
	.list-area { padding-bottom: 30rpx; }
	.result-head { display: flex; align-items: flex-end; justify-content: space-between; margin: 30rpx 0 20rpx; }
	.result-left { align-items: baseline; gap: 14rpx; }
	.result-title { font-size: 35rpx; font-weight: 800; color: #2c2723; letter-spacing: 1rpx; }
	.result-count { font-size: 23rpx; color: #a18f7f; }
	.sort-hint { font-size: 23rpx; color: #d06648; font-weight: 600; }
	.state-card { border-radius: 34rpx; overflow: hidden; }
	.cat-grid { display: flex; flex-wrap: wrap; justify-content: space-between; align-items: flex-start; }
	.grid-cell { width: calc(50% - 11rpx); margin-bottom: 24rpx; }
	.load-more { height: 82rpx; margin: 6rpx 40rpx 0; border-radius: 999rpx; background: #fffdf9; border: 2rpx solid #eadccc; display: flex; align-items: center; justify-content: center; color: #b46043; font-size: 25rpx; font-weight: 700; }
	.load-more.disabled { opacity: 0.55; }
	.prototype-note { margin-top: 28rpx; text-align: center; color: #a99c90; font-size: 21rpx; line-height: 1.7; }
	.fab { position: fixed; right: 34rpx; bottom: calc(156rpx + env(safe-area-inset-bottom)); z-index: 45; width: 106rpx; height: 106rpx; border-radius: 50%; background: linear-gradient(145deg, #f6925f, #e96143); display: flex; align-items: center; justify-content: center; box-shadow: 0 16rpx 32rpx rgba(224, 99, 66, 0.33); border: 4rpx solid rgba(255, 248, 241, 0.64); }
	.fab:active { transform: scale(0.96); }
	.fab-plus { color: #fffaf5; font-size: 65rpx; font-weight: 300; line-height: 1; margin-top: -4rpx; }
</style>
