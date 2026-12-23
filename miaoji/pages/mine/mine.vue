<template>
	<view class="page page-with-tab mine-page">
		<view class="mine-header">
			<view class="flex-1">
				<text class="mine-title">我的</text>
				<text class="mine-sub">记录遇见的每一只猫</text>
			</view>
			<view class="setting-btn" @click="showTools = !showTools"><text>⚙</text></view>
		</view>

		<view v-if="showTools" class="tools-note">
			<text>演示设置 · 当前为本地原型模式。账号、档案与投喂记录只保存在这台设备，不会发送到真实服务器。</text>
		</view>

		<view class="mine-content">
			<view class="profile-row">
				<view class="profile-avatar"><text>{{ avatarChar }}</text></view>
				<view class="flex-1 profile-info">
					<text class="profile-name">{{ user.nickname || '齐同学' }}</text>
					<text class="profile-account">@{{ user.username || 'qiqi' }} · 已登录演示账号</text>
				</view>
				<text class="recorder-badge">在校记录人</text>
			</view>

			<view v-if="state === 'loading'" class="mine-state card">
				<state-view state="loading" loading-title="正在整理你的记录…" loading-text="档案、投喂小记和本地收藏马上就好" />
			</view>
			<view v-else-if="state === 'error'" class="mine-state card">
				<state-view state="error" :error-text="errorMsg" @retry="loadMine" />
			</view>

			<block v-else>
				<view class="stats-row">
					<view class="stat-card card"><text class="stat-num orange">{{ counts.cats }}</text><text class="stat-label">我的档案</text></view>
					<view class="stat-card card"><text class="stat-num teal">{{ counts.feedings }}</text><text class="stat-label">我的投喂</text></view>
					<view class="stat-card card"><text class="stat-num orange">{{ counts.favorites }}</text><text class="stat-label">本地收藏</text></view>
				</view>

				<view class="mine-actions">
					<view class="btn btn-primary new-cat-btn" @click="goCreate"><text>＋ 新建猫咪档案</text></view>
					<view class="btn btn-ghost map-btn" @click="goMap"><text>🗺 去地图看看</text></view>
				</view>

				<!-- 我创建的档案 -->
				<view class="section-head mine-section-head">
					<text class="section-title">我创建的档案</text>
					<text class="section-link" @click="showAllCats = !showAllCats">{{ showAllCats ? '收起' : '全部 ' + myCats.length + ' 只 →' }}</text>
				</view>
				<view v-if="myCats.length === 0" class="empty-card card">
					<text class="empty-emoji">🐾</text>
					<text class="empty-title">还没有属于你的猫咪档案</text>
					<text class="empty-text">遇见一只猫，从一张封面和它的故事开始。</text>
					<view class="btn btn-primary empty-btn" @click="goCreate"><text>写第一份档案</text></view>
				</view>
				<view v-else class="cat-list">
					<view v-for="cat in visibleCats" :key="cat.id" class="mine-cat card" @click="goDetail(cat.id)">
						<view class="cat-ava" :class="'tone-' + visualOf(cat).tone"><text>{{ visualOf(cat).emoji }}</text></view>
						<view class="flex-1 cat-main">
							<view class="cat-title-line">
								<text class="cat-name">{{ cat.name }}</text>
								<text class="cat-sex">{{ sexOf(cat) }}</text>
								<text class="pill life-pill">{{ cat.lifeStatus }}</text>
							</view>
							<text class="cat-meta ellipsis">{{ cat.coatColor }} · {{ cat.healthStatus }} · {{ cat.spotName || '不在地图展示' }}</text>
							<text class="cat-time">更新于 {{ formatDateTime(cat.updatedAt) }}</text>
						</view>
						<text class="row-arrow">›</text>
					</view>
				</view>

				<!-- 我的投喂 -->
				<view class="section-head mine-section-head feed-section-head">
					<text class="section-title">我的投喂小记</text>
					<text class="section-link" @click="showAllFeeds = !showAllFeeds">{{ showAllFeeds ? '收起' : '全部 ' + myFeeds.length + ' 条 →' }}</text>
				</view>
				<view v-if="myFeeds.length === 0" class="empty-card card compact">
					<text class="empty-title">还没有投喂记录</text>
					<text class="empty-text">在在校猫咪的详情页底部，可以记下一笔温暖的小观察。</text>
				</view>
				<view v-else class="feed-list card">
					<view v-for="(log, index) in visibleFeeds" :key="log.id" class="feed-row" :class="{ last: index === visibleFeeds.length - 1 }" @click="goDetail(log.catId)">
						<view class="feed-ico"><text>{{ foodIcon(log.foodType) }}</text></view>
						<view class="flex-1 feed-main">
							<text class="feed-name">{{ log.catName }} · {{ log.foodType }}</text>
							<text class="feed-note">{{ log.note || '这次没有填写备注。' }}</text>
						</view>
						<text class="feed-date">{{ feedTime(log.fedAt) }}</text>
					</view>
				</view>

				<!-- 本地收藏 -->
				<view class="favorite-card card">
					<view class="favorite-head">
						<text class="fav-title">📌 本地收藏</text>
						<text class="fav-local">仅保存在这台设备</text>
					</view>
					<view v-if="favoriteCats.length" class="fav-chips">
						<view v-for="cat in favoriteCats" :key="cat.id" class="fav-chip" @click="goDetail(cat.id)">
							<text class="fav-emoji">{{ visualOf(cat).emoji }}</text><text>{{ cat.name }}</text>
						</view>
					</view>
					<text v-else class="fav-empty">还没有本地收藏，在猫咪详情页点一下封面右上角的 ♡ 试试。</text>
					<text class="fav-history">最近搜索：{{ searchHistoryText }}</text>
					<view class="fav-footer">
						<text class="fav-explain">清除本地收藏与搜索历史不会删除云端档案和投喂记录。</text>
						<view class="clear-local" @click="clearLocal"><text>清除本地收藏与搜索</text></view>
					</view>
				</view>

				<view class="logout-row" @click="doLogout"><text>↩ 退出登录，返回登录页</text></view>
				<view class="prototype-foot"><text>F09 · 我的 Tab｜点档案 → 详情；新建 → 编辑页；点地图 → 观猫地图；退出 → 登录页</text></view>
				<view class="prototype-foot soft"><text>🐾 前端原型骨架 · 当前列表来自本地演示数据，真实模式下由后端同一组接口返回。</text></view>
			</block>
		</view>

		<app-tabbar active="mine" />
	</view>
</template>

<script>
	import { listMyCats, getCat, localFavorites, localSearch } from '../../api/cats.js'
	import { listMyFeedings } from '../../api/feeding.js'
	import { logout } from '../../api/auth.js'
	import { getToken, getStoredUser, clearSession } from '../../utils/request.js'
	import { catVisual, formatDateTime, formatFeedTime } from '../../utils/format.js'

	export default {
		data: function() {
			return {
				user: {},
				state: 'loading',
				errorMsg: '',
				myCats: [],
				myFeeds: [],
				favoriteCats: [],
				counts: { cats: 0, feedings: 0, favorites: 0 },
				showAllCats: false,
				showAllFeeds: false,
				showTools: false,
				loggingOut: false
			}
		},
		computed: {
			avatarChar: function() {
				const name = this.user.nickname || '齐'
				return String(name).slice(0, 1)
			},
			visibleCats: function() { return this.showAllCats ? this.myCats.slice(0, 50) : this.myCats.slice(0, 3) },
			visibleFeeds: function() { return this.showAllFeeds ? this.myFeeds.slice(0, 50) : this.myFeeds.slice(0, 3) },
			searchHistoryText: function() {
				const list = localSearch.all()
				return list && list.length ? list.join('、') : '暂无搜索历史'
			}
		},
		onLoad: function() {
			if (!getToken()) { uni.reLaunch({ url: '/pages/login/login' }); return }
			this.user = getStoredUser() || {}
		},
		onShow: function() {
			if (!getToken()) { uni.reLaunch({ url: '/pages/login/login' }); return }
			this.user = getStoredUser() || {}
			this.loadMine()
		},
		methods: {
			visualOf: function(cat) { return catVisual(cat) },
			sexOf: function(cat) { return cat.gender === '公' ? '♂' : cat.gender === '母' ? '♀' : '性别未知' },
			formatDateTime: function(value) { return formatDateTime(value) },
			feedTime: function(value) { return formatFeedTime(value) },
			foodIcon: function(food) {
				const text = food || ''
				if (text.indexOf('罐') >= 0 || text.indexOf('湿粮') >= 0) return '🥫'
				if (text.indexOf('鸡') >= 0 || text.indexOf('肉') >= 0) return '🍗'
				if (text.indexOf('条') >= 0) return '🐟'
				if (text.indexOf('冻干') >= 0 || text.indexOf('零食') >= 0) return '🍪'
				return '🥣'
			},
			loadMine: function() {
				this.state = 'loading'
				this.errorMsg = ''
				const favoriteIds = localFavorites.all().slice()
				const loaders = [
					listMyCats({ page: 1, size: 50 }),
					listMyFeedings({ page: 1, size: 50 })
				]
				const favoritesLoad = favoriteIds.length
					? Promise.all(favoriteIds.map((id) => getCat(id).catch(() => null)))
					: Promise.resolve([])
				Promise.all(loaders.concat([favoritesLoad])).then((result) => {
					const catsPage = result[0] || {}
					const feedsPage = result[1] || {}
					this.myCats = catsPage.list || []
					this.myFeeds = feedsPage.list || []
					this.favoriteCats = (result[2] || []).filter(Boolean)
					this.counts = {
						cats: Number(catsPage.total) || this.myCats.length,
						feedings: Number(feedsPage.total) || this.myFeeds.length,
						favorites: this.favoriteCats.length
					}
					this.state = 'ready'
				}).catch((err) => {
					this.errorMsg = (err && err.message) || '读取我的记录失败，请稍后重试'
					this.state = 'error'
				})
			},
			goCreate: function() { uni.navigateTo({ url: '/pages/cat/edit' }) },
			goMap: function() { uni.reLaunch({ url: '/pages/map/map' }) },
			goDetail: function(id) {
				if (!id) return
				uni.navigateTo({ url: '/pages/cat/detail?id=' + id })
			},
			clearLocal: function() {
				uni.showModal({
					title: '清除本地收藏与搜索？',
					content: '只会清理这台设备上的收藏和搜索历史，不会影响你创建的猫咪档案、投喂记录和登录状态。',
					confirmText: '确认清除',
					confirmColor: '#d85745',
					cancelText: '取消',
					success: (res) => {
						if (!res.confirm) return
						localFavorites.clear()
						this.favoriteCats = []
						this.counts = Object.assign({}, this.counts, { favorites: 0 })
						uni.showToast({ title: '本地收藏与搜索历史已清除', icon: 'none' })
					}
				})
			},
			doLogout: function() {
				if (this.loggingOut) return
				this.loggingOut = true
				uni.showModal({
					title: '退出登录？',
					content: '退出后会回到登录页。本地原型模式下，已保存的演示数据仍保留在本机。',
					confirmText: '退出登录',
					confirmColor: '#d85745',
					cancelText: '再待一会',
					success: (res) => {
						if (!res.confirm) { this.loggingOut = false; return }
						logout().catch(() => null).then(() => {
							clearSession()
							uni.reLaunch({ url: '/pages/login/login' })
						}).finally(() => { this.loggingOut = false })
					}
				})
			}
		}
	}
</script>

<style scoped>
	.mine-page { background: linear-gradient(180deg, #fffaf4 0%, #fbf7f1 320rpx); }
	.mine-header { display: flex; align-items: center; padding: 28rpx 38rpx 22rpx; }
	.mine-title { display: block; font-size: 46rpx; font-weight: 900; color: #2b2622; line-height: 1.35; }
	.mine-sub { display: block; margin-top: 4rpx; color: #8e8073; font-size: 23rpx; }
	.setting-btn { width: 68rpx; height: 68rpx; border-radius: 50%; background: #fff1e3; display: flex; align-items: center; justify-content: center; font-size: 38rpx; color: #8e7d6c; }
	.tools-note { margin: -3rpx 36rpx 21rpx; padding: 16rpx 20rpx; border-radius: 20rpx; background: #fff1db; color: #8c6c48; font-size: 22rpx; line-height: 1.65; }
	.mine-content { padding: 0 36rpx; }
	.profile-row { display: flex; align-items: center; }
	.profile-avatar { width: 112rpx; height: 112rpx; border-radius: 50%; background: linear-gradient(145deg, #f6ad7e, #e76b4d); display: flex; align-items: center; justify-content: center; color: #fff; font-size: 52rpx; font-weight: 900; margin-right: 20rpx; flex-shrink: 0; box-shadow: 0 9rpx 20rpx rgba(197, 104, 70, 0.2); }
	.profile-info { min-width: 0; }
	.profile-name { display: block; font-size: 43rpx; font-weight: 900; color: #2c2723; line-height: 1.45; }
	.profile-account { display: block; margin-top: 2rpx; color: #948577; font-size: 22rpx; }
	.recorder-badge { padding: 7rpx 17rpx; border-radius: 999rpx; background: #e2f3ed; color: #3d8a79; font-size: 21rpx; font-weight: 700; margin-left: 10rpx; flex-shrink: 0; }
	.mine-state { min-height: 400rpx; margin-top: 24rpx; border-radius: 32rpx; overflow: hidden; }
	.stats-row { display: flex; gap: 15rpx; margin-top: 27rpx; }
	.stat-card { flex: 1; min-width: 0; padding: 21rpx 10rpx 20rpx; border-radius: 27rpx; display: flex; flex-direction: column; align-items: center; box-shadow: 0 6rpx 18rpx rgba(107, 76, 49, 0.05); }
	.stat-num { font-size: 47rpx; font-weight: 900; line-height: 1.25; }
	.stat-num.orange { color: #df6a46; }
	.stat-num.teal { color: #398f82; }
	.stat-label { margin-top: 3rpx; font-size: 22rpx; color: #86786b; }
	.mine-actions { display: flex; align-items: center; gap: 18rpx; margin-top: 22rpx; }
	.new-cat-btn { flex: 1; min-height: 86rpx; font-size: 27rpx; border-radius: 29rpx; }
	.map-btn { flex: 1; min-height: 86rpx; font-size: 27rpx; border-radius: 29rpx; }
	.mine-section-head { margin-top: 32rpx; margin-bottom: 15rpx; }
	.feed-section-head { margin-top: 30rpx; }
	.section-link { color: #dd684a; font-size: 22rpx; font-weight: 700; padding: 8rpx 0; }
	.empty-card { padding: 36rpx 25rpx; border-radius: 30rpx; display: flex; flex-direction: column; align-items: center; text-align: center; }
	.empty-card.compact { padding: 27rpx 24rpx; }
	.empty-emoji { font-size: 68rpx; line-height: 1.3; }
	.empty-title { display: block; color: #58483c; font-size: 27rpx; font-weight: 800; line-height: 1.6; }
	.empty-text { display: block; margin-top: 5rpx; color: #998a7c; font-size: 23rpx; line-height: 1.7; }
	.empty-btn { margin-top: 19rpx; min-height: 72rpx; padding: 0 33rpx; font-size: 24rpx; border-radius: 24rpx; }
	.cat-list { display: flex; flex-direction: column; gap: 15rpx; }
	.mine-cat { display: flex; align-items: center; padding: 19rpx 19rpx; border-radius: 30rpx; box-shadow: 0 6rpx 18rpx rgba(107, 76, 49, 0.05); }
	.cat-ava { width: 104rpx; height: 104rpx; border-radius: 25rpx; display: flex; align-items: center; justify-content: center; font-size: 64rpx; margin-right: 17rpx; flex-shrink: 0; }
	.cat-main { min-width: 0; }
	.cat-title-line { display: flex; align-items: center; gap: 9rpx; }
	.cat-name { font-size: 30rpx; font-weight: 800; color: #332b26; }
	.cat-sex { color: #7f9ba6; font-size: 24rpx; font-weight: 700; }
	.life-pill { padding: 5rpx 13rpx; background: #e5f3ed; color: #3c8c78; font-size: 19rpx; }
	.cat-meta { display: block; margin-top: 5rpx; color: #7f7164; font-size: 23rpx; }
	.cat-time { display: block; margin-top: 4rpx; color: #a59789; font-size: 20rpx; }
	.row-arrow { color: #c4b4a5; font-size: 44rpx; margin-left: 8rpx; line-height: 1; }
	.feed-list { padding: 5rpx 24rpx; border-radius: 28rpx; box-shadow: 0 6rpx 18rpx rgba(107, 76, 49, 0.05); }
	.feed-row { display: flex; align-items: flex-start; padding: 21rpx 0; border-bottom: 2rpx solid #f3eae0; }
	.feed-row.last { border-bottom: none; }
	.feed-ico { width: 55rpx; height: 55rpx; border-radius: 18rpx; background: #fff0e5; display: flex; align-items: center; justify-content: center; font-size: 30rpx; margin-right: 14rpx; flex-shrink: 0; }
	.feed-main { min-width: 0; }
	.feed-name { display: block; font-size: 26rpx; font-weight: 800; color: #40352e; line-height: 1.55; }
	.feed-note { display: block; margin-top: 2rpx; font-size: 23rpx; color: #8a7c6e; line-height: 1.6; }
	.feed-date { flex-shrink: 0; margin-left: 12rpx; font-size: 20rpx; color: #a49789; padding-top: 3rpx; }
	.favorite-card { margin-top: 27rpx; padding: 25rpx 25rpx 22rpx; border-radius: 30rpx; background: linear-gradient(160deg, #fffdf9, #fff8ef); box-shadow: 0 7rpx 20rpx rgba(107, 76, 49, 0.045); }
	.favorite-head { display: flex; align-items: center; justify-content: space-between; }
	.fav-title { color: #493c32; font-size: 27rpx; font-weight: 800; }
	.fav-local { color: #a29484; font-size: 21rpx; }
	.fav-chips { display: flex; flex-wrap: wrap; gap: 12rpx; margin-top: 17rpx; }
	.fav-chip { display: flex; align-items: center; gap: 7rpx; padding: 8rpx 17rpx 8rpx 10rpx; border-radius: 999rpx; background: #fff0e4; color: #8c5c41; font-size: 23rpx; font-weight: 600; }
	.fav-emoji { font-size: 27rpx; }
	.fav-empty { display: block; margin-top: 15rpx; color: #948576; font-size: 23rpx; line-height: 1.7; }
	.fav-history { display: block; margin-top: 17rpx; color: #988a7c; font-size: 22rpx; line-height: 1.6; }
	.fav-footer { margin-top: 17rpx; padding-top: 17rpx; border-top: 2rpx dashed #eee1d4; display: flex; align-items: center; gap: 15rpx; }
	.fav-explain { flex: 1; color: #aa9b8c; font-size: 20rpx; line-height: 1.65; }
	.clear-local { flex-shrink: 0; padding: 9rpx 13rpx; color: #b0765a; font-size: 20rpx; font-weight: 600; }
	.logout-row { padding: 31rpx 0 8rpx; text-align: center; color: #b76d59; font-size: 25rpx; font-weight: 600; }
	.prototype-foot { padding: 15rpx 0 0; text-align: center; color: #a99a8b; font-size: 20rpx; line-height: 1.65; }
	.prototype-foot.soft { color: #b4a596; padding-top: 7rpx; }
	.tone-orange { background: linear-gradient(145deg, #fbe0b9, #f4b27d); }
	.tone-peach { background: linear-gradient(145deg, #ffe1d6, #ffc2c7); }
	.tone-slate { background: linear-gradient(145deg, #d8d8e7, #a5aaca); }
	.tone-gold { background: linear-gradient(145deg, #fbeab4, #f5d286); }
	.tone-mint { background: linear-gradient(145deg, #d3ebe1, #a3d4c4); }
	.tone-mist { background: linear-gradient(145deg, #e8ebee, #c7d1d7); }
</style>
