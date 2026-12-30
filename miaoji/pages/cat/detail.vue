<template>
	<view class="page safe-top detail-page">
		<view class="nav-bar">
			<view class="nav-back" @click="goBack">‹</view>
			<view class="nav-title-wrap">
				<text class="nav-title">猫咪详情</text>
			</view>
			<view v-if="state === 'ready'" class="nav-edit" @click="goEdit">✎ 编辑</view>
			<view v-else class="nav-placeholder"></view>
		</view>

		<view v-if="state === 'loading'" class="detail-state card container-space">
			<state-view state="loading" loading-title="加载中…" />
		</view>
		<view v-else-if="state === 'error'" class="detail-state card container-space">
			<state-view state="error" :error-text="errorMsg" @retry="loadDetail(true)" />
		</view>

		<view v-else-if="state === 'ready' && cat" class="detail-body">
			<view class="hero card rise">
				<view class="hero-cover" :class="'tone-' + visual.tone">
					<image v-if="showCover" class="hero-image" :src="coverUrl" mode="aspectFill" @error="coverFailed = true" />
					<text v-else class="hero-emoji">{{ visual.emoji }}</text>
					<view class="hero-tags">
						<text class="pill glass-pill">{{ cat.lifeStatus }}</text>
						<text class="pill glass-pill">{{ cat.healthStatus }}</text>
					</view>
					<view class="favorite-btn" :class="{ liked: favorited }" @click.stop="toggleFavorite">
						<text>{{ favorited ? '♥' : '♡' }}</text>
					</view>
					<view class="hero-caption">
						<text>{{ coverPath ? '封面 · ' + cat.name : '示意封面 · ' + cat.name }}</text>
						<text v-if="photoCount" class="caption-count">{{ photoCount }} 张</text>
					</view>
				</view>
				<view class="identity-block">
					<view class="name-line">
						<text class="identity-name">{{ cat.name }}</text>
						<text class="identity-sex">{{ sexSymbol }}</text>
						<text class="identity-health pill" :class="healthClass">{{ cat.healthStatus }}</text>
					</view>
					<view class="identity-tags">
						<text class="soft-tag">🍊 {{ cat.coatColor }}</text>
						<text class="soft-tag">💛 {{ cat.friendliness }}</text>
						<text class="soft-tag">{{ cat.sterilized ? '已绝育' : '未绝育' }}</text>
					</view>
				</view>
			</view>

			<view class="info-grid">
				<view class="info-tile card">
					<text class="info-label">性格关键词</text>
					<text class="info-value">{{ cat.personality || '暂无记录' }}</text>
				</view>
				<view class="info-tile card">
					<text class="info-label">建档人</text>
					<view class="owner-row">
						<text class="info-value">{{ cat.createdBy ? cat.createdBy.nickname : '同学' }}</text>
					</view>
				</view>
				<view class="info-tile card">
					<text class="info-label">最近更新</text>
					<text class="info-value">{{ updatedText }}</text>
				</view>
				<view class="info-tile card">
					<text class="info-label">公开去处</text>
					<text class="info-value">{{ cat.spotName || '暂未设置' }}</text>
				</view>
			</view>

			<view class="section-card card">
				<view class="section-card-title"><text class="title-icon">📖</text><text>它的故事</text></view>
				<text class="story-text">{{ cat.story || '暂无故事记录' }}</text>
				<view v-if="cat.relationshipNote" class="relation-note">
					<text class="relation-label">关系备注</text>
					<text class="relation-text">{{ cat.relationshipNote }}</text>
				</view>
			</view>

			<view class="section-card card history-card">
				<view class="flex-between">
					<view class="section-card-title"><text class="title-icon">🕘</text><text>编辑记录</text></view>
					<text class="history-count">{{ historyTotal }} 次</text>
				</view>
				<view v-if="!history.length" class="history-empty"><text>这份档案还没有被修改过</text></view>
				<view v-else class="history-list">
					<view v-for="record in visibleHistory" :key="record.id" class="history-item">
						<view class="history-rail"><view class="history-dot"></view><view class="history-line"></view></view>
						<view class="history-main">
							<view class="history-head">
								<text class="history-editor">{{ record.editor ? record.editor.nickname : '同学' }}</text>
								<text class="history-time">{{ historyTime(record.editedAt) }}</text>
							</view>
							<text class="history-fields">修改了 {{ record.changedFields }}</text>
							<text v-if="expandedHistoryId === record.id" class="history-detail">{{ record.changeDetail }}</text>
							<text v-if="record.changedFields !== '未修改字段'" class="history-toggle" @click="toggleHistory(record.id)">{{ expandedHistoryId === record.id ? '收起变更 ▴' : '查看变更 ▾' }}</text>
						</view>
					</view>
					<view v-if="history.length > 3" class="history-more" @click="showAllHistory = !showAllHistory"><text>{{ showAllHistory ? '收起记录' : '查看全部 ' + history.length + ' 条记录' }}</text></view>
				</view>
			</view>

			<view class="section-card card">
				<view class="flex-between">
					<view class="section-card-title"><text class="title-icon">🌿</text><text>常去的地方</text></view>
					<text class="map-link" @click="goMap">{{ cat.spot ? '看地图 →' : '去观猫地图 →' }}</text>
				</view>
				<view v-if="cat.spot" class="location-row" @click="goMap">
					<view class="location-pin">📍</view>
					<view class="flex-1">
						<text class="location-name">{{ cat.spot.name }}</text>
						<text class="location-desc">公开点位 · 约 {{ cat.spot.radiusM }} m 范围</text>
						<text class="location-address">{{ cat.spot.address }}</text>
					</view>
					<text class="chevron">›</text>
				</view>
				<view v-else class="location-empty">
					<text class="location-empty-icon">🍃</text>
					<text>暂未设置公开观猫点</text>
				</view>
			</view>

			<view class="section-card card album-card">
				<view class="flex-between album-head">
					<view class="section-card-title"><text class="title-icon">📸</text><text>{{ cat.name }}的小相册</text></view>
					<text class="album-count">{{ photoCount }} 张</text>
				</view>
				<view class="album-scroll">
					<view class="album-row">
						<view v-for="(photo, index) in cat.photos" :key="photo.id || index" class="album-item">
							<view class="album-thumb" :class="'tone-' + visual.tone">
								<image v-if="imageUrl(photo.path)" class="album-image" :src="imageUrl(photo.path)" mode="aspectFill" />
								<text v-else class="album-emoji">{{ visual.emoji }}</text>
								<text v-if="index === 0 && !cat.photoPathsSeparate" class="album-index">{{ index + 1 }}</text>
							</view>
							<text v-if="photo.caption" class="album-caption ellipsis">{{ photo.caption }}</text>
						</view>
						<view class="album-item" @click="goEdit">
							<view class="album-add"><text>＋</text></view>
							<text class="album-caption">编辑相册</text>
						</view>
					</view>
				</view>
			</view>

			<view class="section-card card feeding-card">
				<view class="flex-between feeding-head">
					<view class="section-card-title"><text class="title-icon">🍽</text><text>最近投喂</text><text class="feeding-count">{{ recentFeedings.length }} 条</text></view>
					<text class="map-link" @click="openFeed">{{ cat.lifeStatus === '在校' ? '写一条 →' : '查看' }}</text>
				</view>
				<view v-if="recentFeedings.length === 0" class="feed-empty">
					<text>暂无投喂记录</text>
				</view>
				<view v-else>
					<view v-for="(log, index) in recentFeedings" :key="log.id" class="feed-item" :class="{ last: index === recentFeedings.length - 1 }">
						<view class="feed-icon"><text>{{ foodIcon(log.foodType) }}</text></view>
						<view class="flex-1">
							<text class="feed-title">{{ log.user ? log.user.nickname : '同学' }} 投喂了 {{ log.foodType }}</text>
							<text class="feed-note" v-if="log.note">{{ log.note }}</text>
							<text class="feed-time">{{ feedTime(log.fedAt) }}</text>
						</view>
						<image v-if="log.photoPath" class="feed-thumb" :src="imageUrl(log.photoPath)" mode="aspectFill" />
					</view>
				</view>
			</view>
		</view>

		<view v-if="state === 'ready' && cat" class="bottom-bar">
			<view class="bottom-inner">
				<view class="btn btn-ghost bottom-edit" @click="goEdit"><text>✎ 编辑档案</text></view>
				<view class="btn bottom-feed" :class="cat.lifeStatus === '在校' ? 'btn-primary' : 'btn-disabled feed-disabled'" @click="openFeed">
					<text>🍽 {{ cat.lifeStatus === '在校' ? '写一条投喂小记' : '非在校 · 暂不能投喂' }}</text>
				</view>
			</view>
		</view>

		<feeding-sheet :visible="showFeed" :cat-id="catId" :cat-name="cat ? cat.name : ''" @close="showFeed = false" @submitted="onFeedSubmitted" />
	</view>
</template>

<script>
	import { getCat, getCatEditHistory } from '../../api/cats.js'
	import { resolveImageUrl, catVisual, formatDateTime, formatFeedTime } from '../../utils/format.js'
	import { getStoredUser, getToken } from '../../utils/request.js'
	import { getFavoriteIds, saveFavoriteIds } from '../../utils/local-state.js'

	export default {
		data: function() {
			return {
				catId: 0,
				cat: null,
				user: {},
				state: 'loading',
				errorMsg: '',
				favorited: false,
				coverFailed: false,
				showFeed: false,
				history: [],
				historyTotal: 0,
				showAllHistory: false,
				expandedHistoryId: 0
			}
		},
		computed: {
			visual: function() { return catVisual(this.cat || {}) },
			coverUrl: function() { return resolveImageUrl(this.cat ? this.cat.coverPath : '') },
			coverPath: function() { return !!this.coverUrl },
			showCover: function() { return this.coverPath && !this.coverFailed },
			sexSymbol: function() {
				if (!this.cat) return ''
				return this.cat.gender === '公' ? '♂' : this.cat.gender === '母' ? '♀' : '性别未知'
			},
			healthClass: function() {
				const value = this.cat ? this.cat.healthStatus : ''
				if (value === '健康') return 'pill-teal'
				if (value === '需观察') return 'pill-amber'
				if (value === '治疗中') return 'pill-danger'
				return 'pill-muted'
			},
			updatedText: function() { return formatDateTime(this.cat ? this.cat.updatedAt : '') },
			recentFeedings: function() { return (this.cat && this.cat.recentFeedings) || [] },
			photoCount: function() { return (this.cat && this.cat.photos && this.cat.photos.length) || 0 },
			visibleHistory: function() { return this.showAllHistory ? this.history : this.history.slice(0, 3) }
		},
		onLoad: function(options) {
			this.catId = Number(options && options.id) || 0
		},
		onShow: function() {
			if (!getToken()) {
				uni.reLaunch({ url: '/pages/login/login' })
				return
			}
			this.user = getStoredUser() || {}
			const favorites = getFavoriteIds()
			this.favorited = favorites.indexOf(Number(this.catId)) >= 0
			this.loadDetail(true)
			this.loadHistory()
		},
		methods: {
			loadDetail: function(showLoading) {
				if (!this.catId) { this.state = 'error'; this.errorMsg = '缺少猫咪档案编号'; return }
				if (showLoading) this.state = 'loading'
				this.errorMsg = ''
				getCat(this.catId).then((data) => {
					this.cat = data
					this.coverFailed = false
					this.state = 'ready'
				}).catch((err) => {
					this.cat = null
					this.state = 'error'
					this.errorMsg = (err && err.message) || '加载失败，请稍后重试'
				})
			},
			imageUrl: function(path) { return resolveImageUrl(path) },
			feedTime: function(value) { return formatFeedTime(value) },
			historyTime: function(value) { return formatDateTime(value) },
			toggleHistory: function(id) { this.expandedHistoryId = this.expandedHistoryId === id ? 0 : id },
			loadHistory: function() {
				getCatEditHistory(this.catId, { page: 1, size: 50 }).then((data) => {
					this.history = (data && data.list) || []
					this.historyTotal = (data && data.total) || 0
					this.expandedHistoryId = this.history.length ? this.history[0].id : 0
				}).catch(() => {
					this.history = []
					this.historyTotal = 0
				})
			},
			foodIcon: function(food) {
				const text = food || ''
				if (text.indexOf('罐') >= 0 || text.indexOf('湿粮') >= 0) return '🥫'
				if (text.indexOf('鸡') >= 0 || text.indexOf('肉') >= 0) return '🍗'
				if (text.indexOf('条') >= 0) return '🐟'
				if (text.indexOf('冻干') >= 0 || text.indexOf('零食') >= 0) return '🍪'
				return '🥣'
			},
			goBack: function() {
				if (getCurrentPages().length > 1) uni.navigateBack({ delta: 1 })
				else uni.reLaunch({ url: '/pages/index/index' })
			},
			goHome: function() { uni.reLaunch({ url: '/pages/index/index' }) },
			goEdit: function() {
				uni.navigateTo({ url: '/pages/cat/edit?id=' + this.catId })
			},
			goMap: function() {
				const query = this.cat && this.cat.spot ? '?spotId=' + this.cat.spot.id : ''
				uni.reLaunch({ url: '/pages/map/map' + query })
			},
			toggleFavorite: function() {
				const id = Number(this.catId)
				let ids = getFavoriteIds()
				if (ids.indexOf(id) >= 0) ids = ids.filter((item) => item !== id)
				else ids.unshift(id)
				saveFavoriteIds(ids)
				this.favorited = ids.indexOf(id) >= 0
				uni.showToast({ title: this.favorited ? '已收藏' : '已取消收藏', icon: 'none' })
			},
			openFeed: function() {
				if (!this.cat) return
				if (this.cat.lifeStatus !== '在校') {
					uni.showToast({ title: '仅在校猫咪可新增投喂', icon: 'none' })
					return
				}
				this.showFeed = true
			},
			onFeedSubmitted: function() {
				this.showFeed = false
				uni.showToast({ title: '已记录', icon: 'none' })
				this.loadDetail(false)
			}
		}
	}
</script>

<style scoped>
	.detail-page { padding-bottom: calc(196rpx + env(safe-area-inset-bottom)); background: linear-gradient(180deg, #fff9f1 0%, #fbf7f1 440rpx); }
	.nav-bar { display: flex; align-items: center; min-height: 102rpx; padding: 10rpx 28rpx 8rpx; }
	.nav-back { width: 72rpx; height: 72rpx; border-radius: 50%; background: #fffaf4; border: 2rpx solid #efe1d2; display: flex; align-items: center; justify-content: center; color: #54483f; font-size: 57rpx; line-height: 1; padding-bottom: 6rpx; }
	.nav-title-wrap { flex: 1; min-width: 0; padding: 0 18rpx; }
	.nav-title { display: block; font-size: 37rpx; font-weight: 800; color: #2c2723; line-height: 1.35; }
	.nav-edit { height: 63rpx; padding: 0 22rpx; border-radius: 20rpx; border: 2rpx solid #eadccb; background: #fffaf4; color: #67584c; font-size: 24rpx; font-weight: 700; display: flex; align-items: center; justify-content: center; }
	.nav-placeholder { width: 96rpx; height: 2rpx; }
	.detail-state { margin: 30rpx 34rpx 0; border-radius: 34rpx; overflow: hidden; }
	.detail-body { padding: 14rpx 34rpx 0; }
	.hero { overflow: hidden; border-radius: 40rpx; }
	.hero-cover { position: relative; height: 430rpx; display: flex; align-items: center; justify-content: center; overflow: hidden; }
	.hero-cover::before { content: ''; position: absolute; width: 390rpx; height: 390rpx; border-radius: 50%; top: -185rpx; right: -95rpx; background: rgba(255, 255, 255, 0.24); }
	.hero-image { width: 100%; height: 100%; display: block; }
	.hero-emoji { font-size: 250rpx; line-height: 1; transform: translateY(-6rpx); }
	.tone-orange { background: linear-gradient(145deg, #fbe0b9, #f4b27d); }
	.tone-peach { background: linear-gradient(145deg, #ffe1d6, #ffc2c7); }
	.tone-slate { background: linear-gradient(145deg, #d8d8e7, #a5aaca); }
	.tone-gold { background: linear-gradient(145deg, #fbeab4, #f5d286); }
	.tone-mint { background: linear-gradient(145deg, #d3ebe1, #a3d4c4); }
	.tone-mist { background: linear-gradient(145deg, #e8ebee, #c7d1d7); }
	.hero-tags { position: absolute; top: 24rpx; left: 24rpx; display: flex; gap: 10rpx; }
	.glass-pill { background: rgba(255, 251, 244, 0.88); color: #8b5221; border: 2rpx solid rgba(255, 255, 255, 0.55); }
	.favorite-btn { position: absolute; top: 20rpx; right: 20rpx; width: 72rpx; height: 72rpx; border-radius: 50%; display: flex; align-items: center; justify-content: center; background: rgba(255, 251, 244, 0.9); color: #9a7d6a; font-size: 41rpx; line-height: 1; box-shadow: 0 6rpx 16rpx rgba(100, 74, 47, 0.1); }
	.favorite-btn.liked { color: #e35556; background: #fff4f1; }
	.hero-caption { position: absolute; right: 22rpx; bottom: 20rpx; display: flex; align-items: center; gap: 12rpx; padding: 9rpx 20rpx; border-radius: 999rpx; background: rgba(64, 44, 32, 0.67); color: #fff8ef; font-size: 22rpx; }
	.caption-count { padding-left: 12rpx; border-left: 2rpx solid rgba(255, 255, 255, 0.4); }
	.identity-block { padding: 24rpx 26rpx 28rpx; }
	.name-line { display: flex; align-items: center; gap: 12rpx; }
	.identity-name { font-size: 58rpx; line-height: 1.25; font-weight: 900; color: #2b2521; letter-spacing: 2rpx; }
	.identity-sex { color: #86a0aa; font-size: 32rpx; font-weight: 800; margin-right: auto; }
	.identity-health { padding: 7rpx 20rpx; }
	.identity-tags { display: flex; flex-wrap: wrap; gap: 12rpx; margin-top: 18rpx; }
	.soft-tag { padding: 8rpx 18rpx; border-radius: 999rpx; background: #fff3e5; color: #8f6338; font-size: 23rpx; font-weight: 600; }
	.info-grid { display: flex; flex-wrap: wrap; justify-content: space-between; margin-top: 22rpx; }
	.info-tile { width: calc(50% - 10rpx); margin-bottom: 20rpx; padding: 22rpx 24rpx; border-radius: 28rpx; box-shadow: none; background: #fffaf5; }
	.info-label { display: block; font-size: 22rpx; color: #9a8d80; margin-bottom: 10rpx; }
	.info-value { display: block; font-size: 26rpx; font-weight: 700; color: #433931; line-height: 1.55; word-break: break-word; }
	.owner-row { display: flex; flex-wrap: wrap; align-items: baseline; gap: 8rpx; }
	.section-card { padding: 28rpx 28rpx; margin-bottom: 22rpx; box-shadow: 0 8rpx 26rpx rgba(111, 75, 45, 0.055); }
	.section-card-title { display: flex; align-items: center; font-size: 31rpx; font-weight: 800; color: #352d27; }
	.title-icon { margin-right: 10rpx; font-size: 29rpx; }
	.story-text { display: block; margin-top: 18rpx; font-size: 28rpx; line-height: 1.9; color: #53463d; text-align: justify; }
	.relation-note { margin-top: 20rpx; padding: 18rpx 20rpx; border-radius: 20rpx; background: #fff7ee; }
	.relation-label { display: block; font-size: 21rpx; color: #ad8b70; margin-bottom: 4rpx; }
	.relation-text { display: block; font-size: 25rpx; line-height: 1.7; color: #755c49; }
	.history-count { color: #9a8c7f; font-size: 22rpx; }
	.history-empty { padding: 22rpx 0 4rpx; font-size: 24rpx; color: #9a8c7f; }
	.history-list { margin-top: 22rpx; }
	.history-item { display: flex; align-items: stretch; }
	.history-rail { width: 30rpx; display: flex; flex-direction: column; align-items: center; flex-shrink: 0; margin-right: 12rpx; }
	.history-dot { width: 16rpx; height: 16rpx; border-radius: 50%; background: #ef9a76; border: 4rpx solid #ffeadf; margin-top: 8rpx; box-sizing: content-box; }
	.history-line { width: 2rpx; flex: 1; background: #f1e1d2; margin: 4rpx 0; }
	.history-item:last-child .history-line { display: none; }
	.history-main { flex: 1; min-width: 0; padding-bottom: 24rpx; }
	.history-head { display: flex; align-items: baseline; justify-content: space-between; gap: 12rpx; }
	.history-editor { font-size: 25rpx; font-weight: 800; color: #42372f; }
	.history-time { font-size: 21rpx; color: #a6998c; }
	.history-fields { display: block; margin-top: 6rpx; font-size: 23rpx; color: #7c6959; line-height: 1.65; }
	.history-detail { display: block; margin-top: 10rpx; padding: 14rpx 16rpx; border-radius: 16rpx; background: #fff6ec; color: #766253; font-size: 22rpx; line-height: 1.75; white-space: pre-line; word-break: break-word; }
	.history-toggle { display: inline-block; margin-top: 6rpx; color: #d66b4d; font-size: 22rpx; font-weight: 700; padding: 4rpx 0; }
	.history-more { text-align: center; margin-top: 4rpx; padding: 12rpx 0 2rpx; color: #b06950; font-size: 23rpx; font-weight: 700; }
	.map-link { color: #e16447; font-size: 24rpx; font-weight: 700; padding: 8rpx 0 8rpx 18rpx; }
	.location-row { display: flex; align-items: center; margin-top: 20rpx; padding: 18rpx 18rpx; border-radius: 24rpx; background: #fff8f0; }
	.location-pin { width: 62rpx; height: 62rpx; border-radius: 50%; background: #e4f3ee; display: flex; align-items: center; justify-content: center; font-size: 30rpx; margin-right: 16rpx; flex-shrink: 0; }
	.location-name { display: block; font-size: 27rpx; font-weight: 800; color: #443b34; }
	.location-desc { display: block; margin-top: 4rpx; font-size: 21rpx; color: #9a8c7f; line-height: 1.55; }
	.location-address { display: block; margin-top: 3rpx; font-size: 21rpx; color: #b2a396; }
	.chevron { color: #c3b5a8; font-size: 44rpx; line-height: 1; margin-left: 10rpx; }
	.location-empty { margin-top: 18rpx; display: flex; align-items: flex-start; gap: 12rpx; color: #948678; font-size: 25rpx; line-height: 1.7; }
	.location-empty-icon { font-size: 30rpx; }
	.album-head { margin-bottom: 18rpx; }
	.album-count { color: #a09386; font-size: 21rpx; }
	.album-scroll { width: 100%; overflow-x: auto; white-space: nowrap; -webkit-overflow-scrolling: touch; }
	.album-row { display: inline-flex; gap: 18rpx; padding-right: 10rpx; }
	.album-item { width: 194rpx; flex-shrink: 0; }
	.album-thumb { position: relative; width: 194rpx; height: 194rpx; border-radius: 26rpx; overflow: hidden; display: flex; align-items: center; justify-content: center; }
	.album-image { width: 100%; height: 100%; display: block; }
	.album-emoji { font-size: 106rpx; line-height: 1; }
	.album-index { position: absolute; top: 10rpx; left: 10rpx; min-width: 35rpx; height: 35rpx; border-radius: 50%; background: rgba(68, 48, 35, 0.62); color: #fff; font-size: 20rpx; display: flex; align-items: center; justify-content: center; }
	.album-caption { display: block; margin-top: 8rpx; color: #807367; font-size: 21rpx; text-align: center; }
	.album-add { width: 194rpx; height: 194rpx; border-radius: 26rpx; border: 2rpx dashed #dcc9b8; background: #fffaf4; display: flex; align-items: center; justify-content: center; color: #d09672; font-size: 66rpx; line-height: 1; }
	.album-empty { padding: 18rpx 0 6rpx; font-size: 24rpx; color: #988a7d; }
	.feeding-head { margin-bottom: 12rpx; }
	.feeding-count { margin-left: 12rpx; color: #a19386; font-size: 21rpx; font-weight: 400; }
	.feed-item { display: flex; align-items: flex-start; padding: 20rpx 0; border-bottom: 2rpx solid #f3ebe1; }
	.feed-item.last { border-bottom: none; }
	.feed-icon { width: 60rpx; height: 60rpx; border-radius: 50%; background: #fff3e4; display: flex; align-items: center; justify-content: center; font-size: 30rpx; margin-right: 16rpx; flex-shrink: 0; }
	.feed-title { display: block; font-size: 26rpx; font-weight: 800; color: #41362f; line-height: 1.55; }
	.feed-note { display: block; margin-top: 2rpx; font-size: 24rpx; color: #76685d; line-height: 1.6; }
	.feed-time { display: block; margin-top: 3rpx; font-size: 21rpx; color: #a89a8d; }
	.feed-thumb { width: 80rpx; height: 80rpx; border-radius: 16rpx; margin-left: 12rpx; flex-shrink: 0; }
	.feed-empty { padding: 24rpx 0 10rpx; display: flex; flex-direction: column; align-items: center; text-align: center; color: #938679; font-size: 25rpx; line-height: 1.7; }
	.bottom-bar { position: fixed; left: 0; right: 0; bottom: 0; z-index: 60; background: rgba(255, 253, 249, 0.97); border-top: 2rpx solid #efe4d7; box-shadow: 0 -8rpx 26rpx rgba(94, 68, 45, 0.065); padding: 16rpx 30rpx calc(18rpx + env(safe-area-inset-bottom)); }
	.bottom-inner { display: flex; align-items: center; gap: 18rpx; }
	.bottom-edit { width: 240rpx; padding: 0 16rpx; min-height: 86rpx; font-size: 27rpx; }
	.bottom-feed { flex: 1; min-height: 86rpx; padding: 0 14rpx; font-size: 28rpx; }
	.feed-disabled { background: #c9b9a9; box-shadow: none; color: #fffaf5; }
</style>
