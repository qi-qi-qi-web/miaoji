<template>
	<view class="cat-card" hover-class="cat-card-pressed" @click="handleTap">
		<view class="cat-cover" :class="'tone-' + visual.tone">
			<image v-if="showImage" class="cat-photo" :src="imageUrl" mode="aspectFill" @error="onImageError" />
			<text v-else class="cat-emoji">{{ visual.emoji }}</text>
			<view class="sex-badge" :class="sexClass">{{ sexSymbol }}</view>
			<view v-if="cat.healthStatus === '需观察' || cat.healthStatus === '治疗中'" class="observe-dot">
				{{ cat.healthStatus === '治疗中' ? '需照护' : '需观察' }}
			</view>
		</view>
		<view class="cat-info">
			<view class="name-row">
				<text class="cat-name ellipsis">{{ cat.name || '未命名猫咪' }}</text>
				<text class="sex-text">{{ sexSymbol }}</text>
			</view>
			<text class="cat-meta ellipsis">{{ metaLine }}</text>
			<text class="cat-spot ellipsis">{{ cat.spotName || '暂未设置公开观猫点' }}</text>
			<view class="tag-row">
				<text class="pill" :class="lifeClass">{{ cat.lifeStatus || '未知' }}</text>
				<text class="pill" :class="healthClass">{{ cat.healthStatus || '未知' }}</text>
				<text class="pill" :class="friendClass">{{ cat.friendliness || '未知' }}</text>
			</view>
		</view>
	</view>
</template>

<script>
	import { catVisual, resolveImageUrl } from '../../utils/format.js'

	export default {
		name: 'cat-card',
		emits: ['select'],
		props: {
			cat: {
				type: Object,
				default: function() { return {} }
			}
		},
		data() {
			return { imageFailed: false }
		},
		watch: {
			'cat.coverPath': function() { this.imageFailed = false }
		},
		computed: {
			visual: function() { return catVisual(this.cat) },
			imageUrl: function() { return resolveImageUrl(this.cat.coverPath) },
			showImage: function() { return !!(this.cat.coverPath && !this.imageFailed) },
			sexSymbol: function() {
				if (this.cat.gender === '公') return '♂'
				if (this.cat.gender === '母') return '♀'
				return '？'
			},
			sexClass: function() { return this.cat.gender === '母' ? 'is-female' : 'is-male' },
			metaLine: function() {
				return [this.cat.coatColor, this.cat.friendliness].filter(Boolean).join(' · ')
			},
			lifeClass: function() { return this.cat.lifeStatus === '在校' ? 'pill-teal' : 'pill-muted' },
			healthClass: function() {
				if (this.cat.healthStatus === '健康') return 'pill-teal'
				if (this.cat.healthStatus === '需观察') return 'pill-amber'
				if (this.cat.healthStatus === '治疗中') return 'pill-danger'
				return 'pill-muted'
			},
			friendClass: function() {
				if (this.cat.friendliness === '亲人') return 'pill-orange'
				if (this.cat.friendliness === '可接近') return 'pill-amber'
				return 'pill-muted'
			}
		},
		methods: {
			handleTap: function() { this.$emit('select', this.cat.id) },
			onImageError: function() { this.imageFailed = true }
		}
	}
</script>

<style scoped>
	.cat-card {
		width: 100%;
		overflow: hidden;
		border-radius: 32rpx;
		background: #fffdf9;
		border: 2rpx solid rgba(225, 210, 193, 0.72);
		box-shadow: 0 12rpx 32rpx rgba(111, 75, 45, 0.08);
	}
	.cat-card-pressed { opacity: 0.82; transform: scale(0.992); }
	.cat-cover {
		position: relative;
		height: 254rpx;
		overflow: hidden;
		display: flex;
		align-items: center;
		justify-content: center;
	}
	.cat-cover::before {
		content: '';
		position: absolute;
		width: 160rpx;
		height: 160rpx;
		border-radius: 50%;
		top: -54rpx;
		right: -36rpx;
		background: rgba(255, 255, 255, 0.28);
	}
	.cat-photo { width: 100%; height: 100%; display: block; }
	.cat-emoji { font-size: 142rpx; line-height: 1; margin-top: 12rpx; }
	.tone-orange { background: linear-gradient(145deg, #fbe0b9, #f4b27d); }
	.tone-peach { background: linear-gradient(145deg, #ffe1d6, #ffc2c7); }
	.tone-slate { background: linear-gradient(145deg, #d8d8e7, #a5aaca); }
	.tone-gold { background: linear-gradient(145deg, #fbeab4, #f5d286); }
	.tone-mint { background: linear-gradient(145deg, #d3ebe1, #a3d4c4); }
	.tone-mist { background: linear-gradient(145deg, #e8ebee, #c7d1d7); }
	.sex-badge {
		position: absolute;
		top: 18rpx;
		left: 18rpx;
		width: 46rpx;
		height: 46rpx;
		border-radius: 50%;
		display: flex;
		align-items: center;
		justify-content: center;
		background: rgba(255, 253, 249, 0.86);
		font-size: 26rpx;
		font-weight: 800;
	}
	.is-male { color: #3a8d9f; }
	.is-female { color: #c1688f; }
	.observe-dot {
		position: absolute;
		top: 20rpx;
		right: 18rpx;
		padding: 4rpx 14rpx;
		font-size: 20rpx;
		font-weight: 700;
		color: #8e5c19;
		background: rgba(255, 246, 224, 0.9);
		border-radius: 999rpx;
	}
	.cat-info { padding: 20rpx 22rpx 24rpx; }
	.name-row { display: flex; align-items: center; gap: 8rpx; }
	.cat-name { font-size: 34rpx; font-weight: 800; color: #2c2723; max-width: 210rpx; line-height: 1.35; }
	.sex-text { font-size: 24rpx; color: #8c9ba7; font-weight: 700; }
	.cat-meta { display: block; margin-top: 4rpx; font-size: 23rpx; color: #7c7067; }
	.cat-spot { display: block; margin-top: 6rpx; font-size: 22rpx; color: #a0958b; }
	.tag-row { display: flex; flex-wrap: wrap; gap: 8rpx; margin-top: 16rpx; }
	.tag-row .pill { padding: 4rpx 12rpx; font-size: 20rpx; }
</style>
