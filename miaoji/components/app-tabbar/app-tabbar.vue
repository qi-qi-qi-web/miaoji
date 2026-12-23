<template>
	<view class="tabbar">
		<view class="tab-inner">
			<view class="tab-item" :class="{ active: active === 'home' }" @click="go('home')">
				<text class="tab-icon">🐾</text>
				<text class="tab-label">图鉴</text>
			</view>
			<view class="tab-item" :class="{ active: active === 'map' }" @click="go('map')">
				<text class="tab-icon">🗺️</text>
				<text class="tab-label">观猫地图</text>
			</view>
			<view class="tab-item" :class="{ active: active === 'mine' }" @click="go('mine')">
				<text class="tab-icon">👤</text>
				<text class="tab-label">我的</text>
			</view>
		</view>
	</view>
</template>

<script>
	export default {
		name: 'app-tabbar',
		props: {
			active: { type: String, default: 'home' }
		},
		methods: {
			go: function(key) {
				if (key === this.active) return
				const urls = {
					home: '/pages/index/index',
					map: '/pages/map/map',
					mine: '/pages/mine/mine'
				}
				uni.reLaunch({ url: urls[key] })
			}
		}
	}
</script>

<style scoped>
	.tabbar {
		position: fixed;
		left: 0;
		right: 0;
		bottom: 0;
		z-index: 50;
		background: rgba(255, 253, 249, 0.97);
		border-top: 2rpx solid #eee3d6;
		box-shadow: 0 -8rpx 26rpx rgba(100, 73, 48, 0.06);
		padding-bottom: env(safe-area-inset-bottom);
	}
	.tab-inner {
		height: 112rpx;
		display: flex;
		align-items: center;
		justify-content: space-around;
	}
	.tab-item {
		flex: 1;
		height: 100%;
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		color: #887d73;
	}
	.tab-icon { font-size: 38rpx; line-height: 1.15; opacity: 0.7; }
	.tab-label { margin-top: 2rpx; font-size: 22rpx; font-weight: 600; line-height: 1.4; }
	.tab-item.active { color: #e66345; }
	.tab-item.active .tab-icon { opacity: 1; transform: translateY(-2rpx); }
	.tab-item.active .tab-label { font-weight: 800; }
</style>
