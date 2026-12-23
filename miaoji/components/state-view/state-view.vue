<template>
	<view class="state-wrap" :class="{ compact: compact }">
		<template v-if="state === 'loading'">
			<view class="loader-ring"></view>
			<text class="state-title">{{ loadingTitle }}</text>
			<text class="state-desc">{{ loadingText }}</text>
		</template>
		<template v-else-if="state === 'empty'">
			<view class="state-icon soft-teal">🐾</view>
			<text class="state-title">{{ emptyTitle }}</text>
			<text class="state-desc">{{ emptyText }}</text>
			<view v-if="actionText" class="state-action teal-action" @click="onAction">{{ actionText }}</view>
		</template>
		<template v-else>
			<view class="state-icon soft-danger">😿</view>
			<text class="state-title">{{ errorTitle }}</text>
			<text class="state-desc">{{ errorText || '请检查网络后再试一次，已保留当前页面。' }}</text>
			<view class="state-action" @click="onRetry">{{ retryText }}</view>
		</template>
	</view>
</template>

<script>
	export default {
		name: 'state-view',
		emits: ['retry', 'action'],
		props: {
			state: { type: String, default: 'loading' },
			loadingTitle: { type: String, default: '正在寻找校园里的猫咪…' },
			loadingText: { type: String, default: '稍等一下，马上就好' },
			emptyTitle: { type: String, default: '这里还没有猫咪档案' },
			emptyText: { type: String, default: '换个筛选条件，或记录你遇见的第一只猫。' },
			errorTitle: { type: String, default: '暂时没有把猫咪带回来' },
			errorText: { type: String, default: '' },
			retryText: { type: String, default: '重新试试' },
			actionText: { type: String, default: '' },
			compact: { type: Boolean, default: false }
		},
		methods: {
			onRetry: function() { this.$emit('retry') },
			onAction: function() { this.$emit('action') }
		}
	}
</script>

<style scoped>
	.state-wrap {
		min-height: 480rpx;
		padding: 70rpx 40rpx;
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		text-align: center;
	}
	.state-wrap.compact { min-height: 300rpx; padding: 46rpx 30rpx; }
	.loader-ring {
		width: 66rpx;
		height: 66rpx;
		border-radius: 50%;
		border: 7rpx solid #f7dfd3;
		border-top-color: #ed6a4b;
		animation: miaoji-spin 0.9s linear infinite;
		margin-bottom: 26rpx;
	}
	.state-icon {
		width: 126rpx;
		height: 126rpx;
		border-radius: 50%;
		display: flex;
		align-items: center;
		justify-content: center;
		font-size: 62rpx;
		margin-bottom: 24rpx;
	}
	.soft-teal { background: #e4f3ee; }
	.soft-danger { background: #ffeae4; }
	.state-title { font-size: 32rpx; font-weight: 800; color: #443a33; }
	.state-desc { margin-top: 12rpx; max-width: 560rpx; font-size: 25rpx; line-height: 1.7; color: #8b7f74; }
	.state-action {
		margin-top: 30rpx;
		padding: 18rpx 44rpx;
		border-radius: 999rpx;
		font-size: 26rpx;
		font-weight: 700;
		color: #fffaf5;
		background: linear-gradient(135deg, #ed6a4b, #f6925f);
		box-shadow: 0 8rpx 20rpx rgba(237, 106, 75, 0.2);
	}
	.teal-action { color: #1c6f64; background: #e4f3ee; box-shadow: none; }
</style>
