<script>
	export default {
		onLaunch: function() {
			// 页面数据一律在 onShow / onLoad 时从数据层重新获取，不在此处伪造运行日志。
		}
	}
</script>

<style>
	page {
		--bg: #fbf7f1;
		--paper: #fffdf9;
		--paper-warm: #fff9f2;
		--ink: #2c2723;
		--ink-soft: #514840;
		--muted: #857a70;
		--line: #eee4d7;
		--line-strong: #e4d4c3;
		--brand: #ed6a4b;
		--brand-deep: #dc5b3e;
		--brand-soft: #fff0e9;
		--peach: #fdf0dc;
		--teal: #27877c;
		--teal-soft: #e4f3ee;
		--amber: #a86912;
		--amber-soft: #fff2d8;
		--danger: #bd4338;
		--danger-soft: #ffe8e4;
		--shadow: 0 12rpx 36rpx rgba(111, 75, 45, 0.08);
		background: #fbf7f1;
		color: #2c2723;
		font-family: -apple-system, BlinkMacSystemFont, "PingFang SC", "Microsoft YaHei", "Helvetica Neue", sans-serif;
		font-size: 28rpx;
		line-height: 1.55;
	}

	view, text, scroll-view, image, input, textarea, picker {
		box-sizing: border-box;
	}

	.page {
		min-height: 100vh;
		background: #fbf7f1;
		color: #2c2723;
		position: relative;
		overflow-x: hidden;
	}

	.page-with-tab {
		padding-bottom: calc(154rpx + env(safe-area-inset-bottom));
	}

	.page-no-tab {
		padding-bottom: calc(44rpx + env(safe-area-inset-bottom));
	}

	.container {
		padding-left: 34rpx;
		padding-right: 34rpx;
	}

	.safe-top {
		padding-top: var(--status-bar-height);
	}

	.card {
		background: var(--paper);
		border: 2rpx solid rgba(225, 210, 193, 0.62);
		border-radius: 34rpx;
		box-shadow: var(--shadow);
	}

	.muted { color: var(--muted); }
	.tiny { font-size: 22rpx; line-height: 1.6; }
	.bold { font-weight: 700; }
	.ellipsis { overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
	.flex { display: flex; align-items: center; }
	.flex-between { display: flex; align-items: center; justify-content: space-between; }
	.flex-1 { flex: 1; min-width: 0; }
	.gap-12 { gap: 12rpx; }
	.gap-16 { gap: 16rpx; }
	.gap-20 { gap: 20rpx; }

	.btn {
		min-height: 88rpx;
		padding: 0 34rpx;
		border-radius: 26rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		font-size: 29rpx;
		font-weight: 700;
		line-height: 1.25;
		text-align: center;
	}

	.btn:active { opacity: 0.82; }
	.btn-primary {
		color: #fffaf5;
		background: linear-gradient(135deg, #ed6a4b 0%, #f6925f 100%);
		box-shadow: 0 12rpx 26rpx rgba(237, 106, 75, 0.25);
	}
	.btn-ghost {
		color: #5c5047;
		background: #fffaf5;
		border: 2rpx solid #eadccb;
	}
	.btn-danger {
		color: #bd4338;
		background: #fffaf7;
		border: 2rpx solid #e7b3aa;
	}
	.btn-disabled { opacity: 0.48; }

	.pill {
		display: inline-flex;
		align-items: center;
		padding: 6rpx 18rpx;
		border-radius: 999rpx;
		font-size: 22rpx;
		font-weight: 700;
		line-height: 1.4;
	}
	.pill-orange { color: #b85b24; background: #fff0e3; }
	.pill-teal { color: #247c70; background: #e7f5ef; }
	.pill-amber { color: #9a6517; background: #fff2d8; }
	.pill-danger { color: #b44b3f; background: #ffe8e4; }
	.pill-muted { color: #7b6f65; background: #f3ede5; }

	.section-head {
		display: flex;
		align-items: center;
		justify-content: space-between;
		margin: 34rpx 0 20rpx;
	}
	.section-title {
		font-size: 34rpx;
		font-weight: 800;
		letter-spacing: 1rpx;
		color: var(--ink);
	}
	.section-link { color: var(--brand); font-size: 24rpx; font-weight: 700; }

	.field-label {
		display: flex;
		align-items: center;
		font-size: 26rpx;
		font-weight: 700;
		color: var(--ink-soft);
		margin-bottom: 14rpx;
	}
	.required { color: var(--brand); margin-left: 5rpx; }
	.field-input {
		width: 100%;
		height: 88rpx;
		padding: 0 26rpx;
		border: 2rpx solid #e8dccb;
		border-radius: 24rpx;
		background: #fffdf9;
		color: var(--ink);
		font-size: 28rpx;
		line-height: 88rpx;
	}
	.field-textarea {
		width: 100%;
		min-height: 180rpx;
		padding: 22rpx 26rpx;
		border: 2rpx solid #e8dccb;
		border-radius: 24rpx;
		background: #fffdf9;
		color: var(--ink);
		font-size: 28rpx;
		line-height: 1.6;
	}
	.placeholder { color: #b2a69b; }

	.divider { height: 2rpx; background: #f0e7dc; }

	@keyframes miaoji-spin {
		from { transform: rotate(0deg); }
		to { transform: rotate(360deg); }
	}
	@keyframes miaoji-rise {
		from { opacity: 0; transform: translateY(20rpx); }
		to { opacity: 1; transform: translateY(0); }
	}
	.rise { animation: miaoji-rise 0.28s ease-out both; }
</style>
