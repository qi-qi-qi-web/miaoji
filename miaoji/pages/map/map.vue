<template>
	<view class="page page-with-tab map-page">
		<view class="map-header">
			<view class="flex-1">
				<text class="map-title">观猫地图</text>
			</view>
			<view class="header-more" @click="goMine">⋯</view>
		</view>

		<view class="map-content">
			<view class="map-caption">
				<text class="caption-pin">📍</text>
				<view class="flex-1">
					<text class="caption-title">公开观猫点 · 非实时位置</text>
				</view>
			</view>

			<view v-if="state === 'loading'" class="map-state card">
				<state-view state="loading" loading-title="加载中…" />
			</view>
			<view v-else-if="state === 'error'" class="map-state card">
				<state-view state="error" :error-text="errorMsg" @retry="loadArea(true)" />
			</view>

			<block v-else>
				<!-- #ifdef APP-PLUS -->
				<view class="map-wrap native-map-wrap">
					<map id="miaoji-amap" class="native-map" :longitude="mapLongitude" :latitude="mapLatitude" :scale="mapScale" :markers="mapMarkers" :circles="mapCircles" @markertap="onMarkerTap"></map>
					<cover-view class="map-locate native-locate" :class="{ spinning: locating }" @click="refreshNearby">◎</cover-view>
				</view>
				<!-- #endif -->
				<!-- #ifndef APP-PLUS -->
				<view class="map-wrap">
					<view class="map-bg"></view>
					<view class="park park-one"></view>
					<view class="park park-two"></view>
					<view class="lake"></view>
					<text class="road-label road-one">银杏大道</text>
					<text class="road-label road-two">图书馆路</text>
					<text class="road-label road-three">博学路</text>

					<view v-for="(spot, index) in spots" :key="spot.id" class="map-marker" :class="{ selected: spot.id === selectedSpotId }" :style="markerStyle(spot, index)" @click="selectSpot(spot.id)">
						<view class="marker-pin" :class="markerTone(spot, index)"><text>{{ spot.catCount || 0 }}</text></view>
					</view>

					<view v-if="showMyDot" class="me-dot"></view>
					<view v-if="showMyDot" class="map-note">{{ locationSimulated ? '我的位置 · 模拟' : '我的位置 · 附近' }}</view>
					<view class="map-locate" :class="{ spinning: locating }" @click="refreshNearby"><text>◎</text></view>
					<text class="map-logo">示意底图</text>
				</view>
				<!-- #endif -->

				<view class="place-sheet card">
					<view class="grabber"></view>
					<view v-if="selectedSpot" class="place-head">
						<view class="flex-1">
							<view class="place-title-line">
								<text class="place-name">{{ selectedSpot.name }}</text>
								<text class="chosen-pill">已选中</text>
							</view>
							<text class="place-sub">公开观猫点 · 约 {{ selectedSpot.radiusM }} m 范围</text>
							<text class="place-desc">{{ selectedSpot.description }}</text>
						</view>
						<text class="place-leaf">🌿</text>
					</view>
					<view v-if="selectedSpot" class="spot-facts">
						<text class="facts-pill">📍 {{ selectedSpot.address }}</text>
						<text v-if="selectedDistance" class="distance-pill">距你约 {{ selectedDistance }}</text>
					</view>

					<view class="nearby-bar">
						<view class="flex-1">
							<text v-if="locating" class="nearby-text">正在定位…</text>
							<text v-else-if="locationReady" class="nearby-text blue">📍 当前约在 {{ currentAddress || '校园内' }}<text v-if="locationSimulated" class="sim-tag">模拟定位</text></text>
							<text v-else-if="locationMessage" class="nearby-text error">{{ locationMessage }}</text>
							<text v-else class="nearby-text">定位后按距离排序附近点位</text>
						</view>
						<view class="locate-sort-btn" :class="{ busy: locating }" @click="refreshNearby"><text>{{ locating ? '定位中…' : '定位并排序' }}</text></view>
					</view>

					<scroll-view v-if="nearbySpots.length" class="nearby-scroll" scroll-x :show-scrollbar="false">
						<view class="nearby-chips">
							<view v-for="(item, index) in nearbySpots" :key="item.id" class="nearby-chip" :class="{ active: item.id === selectedSpotId }" @click="selectSpot(item.id)">
								<text class="chip-rank">#{{ index + 1 }}</text><text>{{ item.name }}</text><text class="chip-distance">{{ distanceText(item.distanceMeters) }}</text>
							</view>
						</view>
					</scroll-view>
					<view class="sheet-divider"></view>
					<view class="cats-head">
						<text class="cats-title">常在这里活动的在校猫</text>
						<text class="cats-count">共 {{ spotCats.length }} 只档案</text>
					</view>
					<view v-if="loadingCats" class="cats-loading"><text>加载中…</text></view>
					<view v-else-if="catsError" class="cats-empty"><text>{{ catsError }}，点击重试</text></view>
					<view v-else-if="spotCats.length === 0" class="cats-empty"><text>暂无在校猫档案</text></view>
					<view v-else class="mini-cats">
						<view v-for="cat in spotCats" :key="cat.id" class="mini-cat" @click="goDetail(cat.id)">
							<view class="mini-ava" :class="'tone-' + miniVisual(cat).tone"><text>{{ miniVisual(cat).emoji }}</text></view>
							<view class="flex-1 mini-info">
								<text class="mini-name">{{ cat.name }}</text>
								<text class="mini-meta ellipsis">{{ cat.coatColor }} · {{ cat.lifeStatus }}</text>
							</view>
							<text class="mini-arrow">›</text>
						</view>
					</view>
				</view>
			</block>
		</view>

		<app-tabbar active="map" />
	</view>
</template>

<script>
	import { listSpots } from '../../api/spots.js'
	import { getNearby, locateUser } from '../../api/map.js'
	import { listCats } from '../../api/cats.js'
	import { getToken } from '../../utils/request.js'
	import { catVisual, formatDistance } from '../../utils/format.js'
	import { CAMPUS_CENTER } from '../../utils/config.js'

	export default {
		data: function() {
			return {
				state: 'loading',
				errorMsg: '',
				spots: [],
				selectedSpotId: 0,
				pendingSpotId: 0,
				spotCats: [],
				loadingCats: false,
				catsError: '',
				catsRequestSeq: 0,
				locating: false,
				locationReady: false,
				locationSimulated: false,
				userLocated: false,
				userLongitude: 0,
				userLatitude: 0,
				mapLongitude: Number(CAMPUS_CENTER.longitude),
				mapLatitude: Number(CAMPUS_CENTER.latitude),
				mapScale: 16,
				currentAddress: '',
				locationMessage: '',
				nearbySpots: [],
				distanceMap: {},
				initializedOnce: false
			}
		},
		computed: {
			selectedSpot: function() {
				return this.spots.find((spot) => spot.id === this.selectedSpotId) || null
			},
			selectedDistance: function() {
				const value = this.distanceMap[this.selectedSpotId]
				return value === undefined ? '' : formatDistance(value)
			},
			showMyDot: function() {
				return this.userLocated
			},
			mapMarkers: function() {
				const markers = this.spots.map((spot, index) => {
					const selected = spot.id === this.selectedSpotId
					const tone = this.markerTone(spot, index)
					const icon = tone === 'pin-selected' ? 'pin-selected.png' : (tone === 'pin-teal' ? 'pin-teal.png' : 'pin-orange.png')
					const count = Number.isFinite(Number(spot.catCount)) ? Number(spot.catCount) : 0
					return {
						id: Number(spot.id),
						latitude: Number(spot.latitude),
						longitude: Number(spot.longitude),
						iconPath: '/static/markers/' + icon,
						width: 34,
						height: 42,
						anchor: { x: 0.5, y: 1 },
						callout: {
							content: String(count),
							display: 'ALWAYS',
							color: '#FFFFFF',
							fontSize: 12,
							fontWeight: 'bold',
							bgColor: selected ? '#2F2B28' : (tone === 'pin-teal' ? '#24897C' : '#EE6C4E'),
							borderRadius: 12,
							padding: 4,
							textAlign: 'center'
						}
					}
				})
				if (this.userLocated) {
					markers.push({
						id: 999999,
						latitude: this.userLatitude,
						longitude: this.userLongitude,
						iconPath: '/static/markers/user-dot.png',
						width: 22,
						height: 22,
						anchor: { x: 0.5, y: 0.5 },
						zIndex: 20
					})
				}
				return markers
			},
			mapCircles: function() {
				if (!this.selectedSpot) return []
				return [{
					latitude: Number(this.selectedSpot.latitude),
					longitude: Number(this.selectedSpot.longitude),
					radius: Number(this.selectedSpot.radiusM) || 60,
					color: '#882F897C',
					fillColor: '#222F897C',
					strokeWidth: 2
				}]
			}
		},
		onLoad: function(options) {
			this.pendingSpotId = Number(options && options.spotId) || 0
			if (!getToken()) { uni.reLaunch({ url: '/pages/login/login' }); return }
			this.loadArea(true)
		},
		onShow: function() {
			if (!getToken()) { uni.reLaunch({ url: '/pages/login/login' }); return }
			// 编辑/删除档案后返回地图时刷新每个点位的在校猫数量与名单。
			if (this.initializedOnce) this.loadArea(false)
		},
		methods: {
			loadArea: function(showLoading) {
				if (showLoading) this.state = 'loading'
				this.errorMsg = ''
				listSpots().then((list) => {
					this.spots = list || []
					const exists = (id) => this.spots.some((spot) => spot.id === Number(id))
					let desired = null
					desired = this.pendingSpotId && exists(this.pendingSpotId) ? Number(this.pendingSpotId) : null
					if (!desired && this.selectedSpotId && exists(this.selectedSpotId)) desired = Number(this.selectedSpotId)
					if (!desired && this.spots.length) desired = this.spots[0].id
					this.pendingSpotId = 0
					this.selectedSpotId = desired || 0
					this.state = 'ready'
					this.initializedOnce = true
					this.focusSpot(this.selectedSpot)
					if (this.selectedSpotId) this.loadSpotCats(this.selectedSpotId)
					else { this.spotCats = []; this.catsError = '' }
				}).catch((err) => {
					this.errorMsg = (err && err.message) || '加载失败，请稍后重试'
					this.state = 'error'
				})
			},
			loadSpotCats: function(spotId) {
				const seq = ++this.catsRequestSeq
				this.loadingCats = true
				this.catsError = ''
				listCats({ spotId: spotId, lifeStatus: '在校', page: 1, size: 20 }).then((res) => {
					if (seq !== this.catsRequestSeq) return
					this.spotCats = (res && res.list) || []
				}).catch((err) => {
					if (seq !== this.catsRequestSeq) return
					this.spotCats = []
					this.catsError = (err && err.message) || '加载失败'
				}).finally(() => { if (seq === this.catsRequestSeq) this.loadingCats = false })
			},
			selectSpot: function(spotId) {
				const id = Number(spotId)
				if (!this.spots.some((spot) => spot.id === id)) return
				this.selectedSpotId = id
				this.focusSpot(this.selectedSpot)
				this.loadSpotCats(id)
			},
			focusSpot: function(spot) {
				if (!spot || !Number.isFinite(Number(spot.longitude)) || !Number.isFinite(Number(spot.latitude))) return
				this.mapLongitude = Number(spot.longitude)
				this.mapLatitude = Number(spot.latitude)
			},
			onMarkerTap: function(event) {
				const detail = (event && event.detail) || {}
				this.selectSpot(detail.markerId)
			},
			refreshNearby: function() {
				if (this.locating || this.state !== 'ready') return
				this.locating = true
				this.locationMessage = ''
				locateUser().then((location) => {
					this.locationSimulated = !!location.simulated
					this.userLongitude = Number(location.longitude)
					this.userLatitude = Number(location.latitude)
					this.userLocated = true
					this.mapLongitude = this.userLongitude
					this.mapLatitude = this.userLatitude
					return getNearby({ longitude: location.longitude, latitude: location.latitude, limit: 10 })
				}).then((result) => {
					const map = {}
					;(result.spots || []).forEach((spot) => { map[spot.id] = spot.distanceMeters })
					this.distanceMap = map
					this.nearbySpots = result.spots || []
					this.currentAddress = result.currentAddress || ''
					this.locationReady = true
					uni.showToast({ title: this.locationSimulated ? '已使用模拟定位' : '定位成功', icon: 'none' })
				}).catch((err) => {
					this.locationReady = false
					this.nearbySpots = []
					this.distanceMap = {}
					this.locationMessage = (err && err.message) || '定位失败，可手动选择点位'
					uni.showToast({ title: this.locationMessage, icon: 'none', duration: 2300 })
				}).finally(() => { this.locating = false })
			},
			markerStyle: function(spot, index) {
				const positions = {
					1: { left: 212, top: 576 },
					2: { left: 292, top: 626 },
					3: { left: 362, top: 540 },
					4: { left: 478, top: 280 },
					5: { left: 560, top: 204 },
					6: { left: 416, top: 250 },
					7: { left: 578, top: 352 },
					8: { left: 620, top: 300 },
					9: { left: 510, top: 366 }
				}
				const pos = positions[spot.id] || { left: 150 + (index % 4) * 115, top: 330 + (index % 3) * 115 }
				return 'left:' + pos.left + 'rpx;top:' + pos.top + 'rpx;'
			},
			markerTone: function(spot, index) {
				if (spot.id === this.selectedSpotId) return 'pin-selected'
				const tones = { 2: 'pin-teal', 3: 'pin-orange', 4: 'pin-teal' }
				return tones[spot.id] || (index % 2 === 0 ? 'pin-orange' : 'pin-teal')
			},
			miniVisual: function(cat) { return catVisual(cat) },
			distanceText: function(value) { return formatDistance(value) },
			goDetail: function(id) { uni.navigateTo({ url: '/pages/cat/detail?id=' + id }) },
			goMine: function() { uni.reLaunch({ url: '/pages/mine/mine' }) }
		}
	}
</script>

<style scoped>
	.map-page { background: linear-gradient(180deg, #fffaf4 0%, #fbf7f1 300rpx); }
	.map-header { display: flex; align-items: center; padding: 28rpx 38rpx 20rpx; }
	.map-title { display: block; font-size: 45rpx; font-weight: 900; color: #2b2622; letter-spacing: 1rpx; line-height: 1.35; }
	.header-more { width: 68rpx; height: 68rpx; border-radius: 50%; background: #fff6ea; display: flex; align-items: center; justify-content: center; color: #9c8e81; font-size: 37rpx; font-weight: 800; }
	.map-content { padding: 0 30rpx; }
	.map-caption { display: flex; align-items: center; padding: 17rpx 23rpx; border-radius: 25rpx; background: #e1f3ef; margin-bottom: 20rpx; }
	.caption-pin { font-size: 26rpx; margin-right: 10rpx; }
	.caption-title { display: block; color: #286e67; font-size: 24rpx; font-weight: 800; line-height: 1.55; }
	.map-state { min-height: 500rpx; border-radius: 34rpx; overflow: hidden; }
	.map-wrap { position: relative; height: 820rpx; border-radius: 40rpx; overflow: hidden; border: 2rpx solid #e5d8c7; background-color: #e8eedc; box-shadow: 0 16rpx 35rpx rgba(94, 74, 44, 0.11); }
	/* #ifdef APP-PLUS */
	.native-map-wrap { background-color: #e8eedc; }
	.native-map { width: 100%; height: 100%; border-radius: 38rpx; }
	.native-locate { z-index: 20; }
	/* #endif */
	.map-bg { position: absolute; left: 0; right: 0; top: 0; bottom: 0; background: linear-gradient(116deg, transparent 32%, #fffdf8 32.5%, #fffdf8 36%, transparent 36.5%), linear-gradient(28deg, transparent 46%, #fffdf8 46.5%, #fffdf8 50%, transparent 50.5%), linear-gradient(84deg, transparent 72%, #fffdf8 72.5%, #fffdf8 76%, transparent 76.5%), linear-gradient(154deg, transparent 12%, #faf7ed 12.5%, #faf7ed 16%, transparent 16.5%); background-color: #e8eedc; }
	.park { position: absolute; background: #d5e7c2; }
	.park-one { width: 276rpx; height: 204rpx; left: -45rpx; top: 340rpx; border-radius: 39% 61% 56% 44% / 42% 46% 54% 58%; transform: rotate(19deg); }
	.park-two { width: 228rpx; height: 154rpx; right: -46rpx; top: 55rpx; border-radius: 53% 47% 15% 85%; }
	.lake { position: absolute; width: 208rpx; height: 116rpx; right: 26rpx; top: 462rpx; border-radius: 52% 48% 67% 33% / 62% 49% 51% 38%; background: #c5e0e5; transform: rotate(-17deg); }
	.road-label { position: absolute; color: #9b9584; font-size: 19rpx; letter-spacing: 2rpx; }
	.road-one { left: 272rpx; top: 196rpx; transform: rotate(-15deg); }
	.road-two { left: 64rpx; top: 620rpx; transform: rotate(28deg); }
	.road-three { right: 60rpx; top: 520rpx; transform: rotate(52deg); opacity: 0.6; }
	.map-marker { position: absolute; z-index: 3; padding: 8rpx; }
	.marker-pin { width: 70rpx; height: 70rpx; border-radius: 32rpx 32rpx 32rpx 8rpx; background: #ee6c4e; display: flex; align-items: center; justify-content: center; color: #fff; font-size: 29rpx; font-weight: 900; box-shadow: 0 8rpx 15rpx rgba(130, 76, 46, 0.24); transform: rotate(-3deg); border: 3rpx solid rgba(255, 255, 255, 0.55); }
	.pin-teal .marker-pin { background: #24897c; }
	.pin-orange .marker-pin { background: #ee6c4e; }
	.pin-selected .marker-pin { background: #2f2b28; box-shadow: 0 0 0 11rpx rgba(47, 43, 40, 0.13), 0 11rpx 22rpx rgba(43, 33, 26, 0.28); transform: scale(1.1) rotate(-3deg); border-color: rgba(255, 255, 255, 0.82); }
	.me-dot { position: absolute; left: 450rpx; top: 586rpx; width: 30rpx; height: 30rpx; border-radius: 50%; background: #2e83ce; border: 6rpx solid #fff; box-shadow: 0 0 0 12rpx rgba(46, 131, 207, 0.19); z-index: 2; }
	.map-note { position: absolute; left: 504rpx; top: 624rpx; font-size: 19rpx; color: #36709d; background: rgba(255, 255, 255, 0.8); border-radius: 11rpx; padding: 6rpx 11rpx; z-index: 4; }
	.map-locate { position: absolute; right: 24rpx; top: 24rpx; width: 72rpx; height: 72rpx; border-radius: 50%; background: #fff; display: flex; align-items: center; justify-content: center; font-size: 39rpx; color: #6d675d; box-shadow: 0 6rpx 16rpx rgba(42, 39, 30, 0.17); z-index: 5; }
	.map-locate.spinning { color: #e3664a; }
	.map-logo { position: absolute; left: 20rpx; top: 27rpx; font-size: 18rpx; color: #7d8577; background: rgba(255, 255, 255, 0.76); padding: 6rpx 11rpx; border-radius: 8rpx; z-index: 4; }
	.place-sheet { position: relative; z-index: 8; margin: -38rpx 18rpx 0; border-radius: 38rpx; padding: 20rpx 28rpx 25rpx; box-shadow: 0 14rpx 36rpx rgba(85, 64, 43, 0.121); }
	.grabber { width: 68rpx; height: 8rpx; border-radius: 8rpx; background: #e6dace; margin: 0 auto 18rpx; }
	.place-head { display: flex; align-items: flex-start; }
	.place-title-line { display: flex; align-items: center; flex-wrap: wrap; gap: 12rpx; }
	.place-name { font-size: 35rpx; font-weight: 900; color: #2c2723; line-height: 1.45; }
	.chosen-pill { padding: 5rpx 15rpx; border-radius: 999rpx; background: #ffe8e0; color: #dc6147; font-size: 20rpx; font-weight: 700; }
	.place-sub { display: block; margin-top: 5rpx; color: #74675c; font-size: 23rpx; line-height: 1.6; }
	.place-desc { display: block; margin-top: 4rpx; color: #958779; font-size: 22rpx; line-height: 1.65; }
	.place-leaf { font-size: 46rpx; margin-left: 15rpx; margin-top: 2rpx; }
	.spot-facts { display: flex; flex-wrap: wrap; align-items: center; gap: 12rpx; margin-top: 15rpx; }
	.facts-pill { padding: 8rpx 16rpx; border-radius: 999rpx; background: #f8f3ed; color: #817467; font-size: 21rpx; line-height: 1.4; }
	.distance-pill { padding: 8rpx 16rpx; border-radius: 999rpx; background: #e9f4f1; color: #3c887b; font-size: 21rpx; font-weight: 700; line-height: 1.4; }
	.nearby-bar { display: flex; align-items: center; gap: 14rpx; margin-top: 18rpx; padding: 14rpx 16rpx 14rpx 19rpx; border-radius: 23rpx; background: #f7f2eb; }
	.nearby-text { display: block; font-size: 21rpx; line-height: 1.6; color: #786a5e; }
	.nearby-text.blue { color: #36709d; }
	.nearby-text.error { color: #b96a55; }
	.sim-tag { display: inline-block; margin-left: 8rpx; padding: 1rpx 10rpx; background: #dcecf6; color: #3c79a1; border-radius: 8rpx; font-size: 18rpx; }
	.locate-sort-btn { flex-shrink: 0; padding: 13rpx 19rpx; border-radius: 18rpx; background: #fffdf9; border: 2rpx solid #e8dccc; color: #776657; font-size: 21rpx; font-weight: 700; }
	.locate-sort-btn.busy { opacity: 0.58; }
	.nearby-scroll { width: 100%; white-space: nowrap; margin-top: 15rpx; }
	.nearby-chips { display: inline-flex; width: max-content; gap: 11rpx; padding-right: 10rpx; }
	.nearby-chip { flex-shrink: 0; white-space: nowrap; display: flex; align-items: center; gap: 7rpx; padding: 11rpx 17rpx; border-radius: 999rpx; background: #f8f3ed; color: #73665a; font-size: 21rpx; border: 2rpx solid transparent; }
	.nearby-chip.active { background: #fff1e5; color: #a95f3f; border-color: #f2c9ad; font-weight: 700; }
	.chip-rank { color: #c18a62; font-weight: 800; }
	.chip-distance { padding-left: 7rpx; color: #398a7e; font-weight: 700; }
	.sheet-divider { height: 2rpx; background: #f0e6db; margin: 19rpx 0 17rpx; }
	.cats-head { display: flex; align-items: center; justify-content: space-between; margin-bottom: 12rpx; }
	.cats-title { font-size: 26rpx; font-weight: 800; color: #463a31; }
	.cats-count { font-size: 21rpx; color: #a39385; }
	.cats-loading, .cats-empty { padding: 22rpx 10rpx; text-align: center; font-size: 23rpx; color: #9a8c7d; line-height: 1.65; }
	.mini-cats { display: flex; flex-wrap: wrap; gap: 13rpx; }
	.mini-cat { width: calc(50% - 7rpx); display: flex; align-items: center; padding: 13rpx 13rpx; border: 2rpx solid #eee4d8; border-radius: 23rpx; background: #fffaf5; box-sizing: border-box; }
	.mini-ava { width: 65rpx; height: 65rpx; border-radius: 20rpx; display: flex; align-items: center; justify-content: center; font-size: 39rpx; flex-shrink: 0; margin-right: 12rpx; }
	.mini-info { min-width: 0; }
	.mini-name { display: block; font-size: 25rpx; font-weight: 800; color: #3b3029; line-height: 1.45; }
	.mini-meta { display: block; color: #9a8a7d; font-size: 19rpx; margin-top: 2rpx; }
	.mini-arrow { color: #c5b4a4; font-size: 37rpx; margin-left: 4rpx; }
	.tone-orange { background: linear-gradient(145deg, #fbe0b9, #f4b27d); }
	.tone-peach { background: linear-gradient(145deg, #ffe1d6, #ffc2c7); }
	.tone-slate { background: linear-gradient(145deg, #d8d8e7, #a5aaca); }
	.tone-gold { background: linear-gradient(145deg, #fbeab4, #f5d286); }
	.tone-mint { background: linear-gradient(145deg, #d3ebe1, #a3d4c4); }
	.tone-mist { background: linear-gradient(145deg, #e8ebee, #c7d1d7); }
</style>
