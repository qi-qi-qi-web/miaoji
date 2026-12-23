<template>
	<view class="login-page safe-top">
		<view class="glow glow-one"></view>
		<view class="glow glow-two"></view>
		<view class="login-inner">
			<view class="brand-area">
				<view class="brand-mark"><text>🐾</text></view>
				<text class="brand-name">喵籍</text>
				<text class="brand-slogan">把校园里的每一只猫，认真记下来</text>
			</view>

			<view class="login-card card">
				<view class="welcome-row">
					<view>
						<text class="welcome-title">欢迎回来</text>
						<text class="welcome-sub">登录后一起记录遇见的每一只猫</text>
					</view>
					<view class="mini-paw">🐈</view>
				</view>
				<view class="form-field">
					<text class="field-label">用户名</text>
					<view class="input-shell" :class="{ active: focusField === 'username' }">
						<text class="input-icon">👤</text>
						<input class="login-input" v-model="username" maxlength="40" placeholder="请输入用户名" placeholder-class="placeholder" confirm-type="next" @focus="focusField = 'username'" @blur="focusField = ''" />
					</view>
				</view>
				<view class="form-field">
					<text class="field-label">密码</text>
					<view class="input-shell" :class="{ active: focusField === 'password' }">
						<text class="input-icon">🔒</text>
						<input class="login-input" v-model="password" password maxlength="60" placeholder="请输入密码" placeholder-class="placeholder" confirm-type="done" @focus="focusField = 'password'" @blur="focusField = ''" @confirm="handleLogin" />
					</view>
				</view>
				<view v-if="errorMsg" class="login-error">⚠ {{ errorMsg }}</view>
				<view class="login-btn btn btn-primary" :class="{ 'btn-disabled': submitting }" @click="handleLogin">
					<text>{{ submitting ? '正在登录…' : '登录，去看看猫 →' }}</text>
				</view>
				<view class="demo-hint" v-if="isMock">
					<text class="demo-dot"></text>
					<text>原型演示账号：{{ demoAccount.username }} / {{ demoAccount.password }}</text>
				</view>
				<text class="privacy-note">演示账号仅用于原型验收；不展示真实密码，不收集精确位置。</text>
			</view>

			<view class="login-footer">
				<text class="footer-main">校园观猫档案 · 需求评审原型骨架</text>
				<text class="footer-sub">当前为本地模拟数据，不代表真实 App 运行或真机验收</text>
			</view>
		</view>
	</view>
</template>

<script>
	import { login } from '../../api/auth.js'
	import { MOCK_DEMO_ACCOUNT, USE_MOCK } from '../../utils/config.js'
	import { getToken, saveSession } from '../../utils/request.js'

	export default {
		data: function() {
			return {
				username: USE_MOCK ? MOCK_DEMO_ACCOUNT.username : '',
				password: USE_MOCK ? MOCK_DEMO_ACCOUNT.password : '',
				focusField: '',
				submitting: false,
				errorMsg: '',
				isMock: USE_MOCK,
				demoAccount: MOCK_DEMO_ACCOUNT
			}
		},
		onLoad: function() {
			if (getToken()) {
				uni.reLaunch({ url: '/pages/index/index' })
			}
		},
		methods: {
			handleLogin: function() {
				if (this.submitting) return
				this.errorMsg = ''
				const username = String(this.username || '').trim()
				const password = String(this.password || '')
				if (!username) { this.errorMsg = '请输入用户名'; return }
				if (!password) { this.errorMsg = '请输入密码'; return }
				this.submitting = true
				login({ username: username, password: password }).then((data) => {
					saveSession(data.token, data.user)
					try { uni.setStorageSync('miaoji_last_username', username) } catch (e) {}
					this.submitting = false
					uni.reLaunch({ url: '/pages/index/index' })
				}).catch((err) => {
					this.submitting = false
					this.errorMsg = (err && err.message) || '登录失败，请检查后重试'
					this.password = ''
				})
			}
		}
	}
</script>

<style scoped>
	.login-page {
		position: relative;
		min-height: 100vh;
		overflow: hidden;
		background: linear-gradient(180deg, #fff5ea 0%, #fbf7f1 46%, #f7f0e6 100%);
	}
	.glow { position: absolute; border-radius: 50%; filter: blur(2rpx); pointer-events: none; }
	.glow-one { width: 520rpx; height: 520rpx; top: -190rpx; right: -180rpx; background: radial-gradient(circle, rgba(255, 193, 147, 0.55), rgba(255, 214, 187, 0)); }
	.glow-two { width: 430rpx; height: 430rpx; top: 290rpx; left: -240rpx; background: radial-gradient(circle, rgba(180, 226, 211, 0.42), rgba(220, 242, 233, 0)); }
	.login-inner { position: relative; z-index: 1; padding: 110rpx 42rpx calc(50rpx + env(safe-area-inset-bottom)); display: flex; flex-direction: column; align-items: center; }
	.brand-area { display: flex; flex-direction: column; align-items: center; }
	.brand-mark {
		width: 146rpx;
		height: 146rpx;
		border-radius: 44rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		background: linear-gradient(145deg, #ff9469, #ed6446);
		box-shadow: 0 20rpx 42rpx rgba(228, 101, 67, 0.27);
		transform: rotate(-4deg);
	}
	.brand-mark text { font-size: 77rpx; color: #4b2925; transform: rotate(4deg); }
	.brand-name { margin-top: 27rpx; font-family: "STSong", "Songti SC", "SimSun", serif; font-size: 78rpx; font-weight: 900; letter-spacing: 9rpx; color: #2b2622; line-height: 1.25; }
	.brand-slogan { margin-top: 6rpx; color: #8e7f72; font-size: 26rpx; letter-spacing: 2rpx; }
	.login-card { width: 100%; margin-top: 52rpx; padding: 40rpx 34rpx 36rpx; border-radius: 40rpx; background: rgba(255, 253, 249, 0.95); }
	.welcome-row { display: flex; align-items: center; justify-content: space-between; margin-bottom: 28rpx; }
	.welcome-title { display: block; font-size: 35rpx; font-weight: 800; color: #342d28; }
	.welcome-sub { display: block; margin-top: 4rpx; font-size: 23rpx; color: #94877b; }
	.mini-paw { width: 74rpx; height: 74rpx; border-radius: 50%; background: #fff0e4; display: flex; align-items: center; justify-content: center; font-size: 38rpx; }
	.form-field { margin-bottom: 24rpx; }
	.form-field .field-label { display: block; font-size: 25rpx; font-weight: 700; color: #5d5148; margin-bottom: 11rpx; }
	.input-shell { height: 92rpx; border-radius: 26rpx; border: 2rpx solid #eadfce; background: #fffaf4; display: flex; align-items: center; padding: 0 24rpx; transition: border-color 0.2s; }
	.input-shell.active { border-color: #f0a88e; background: #fffdf9; }
	.input-icon { width: 46rpx; font-size: 28rpx; opacity: 0.72; }
	.login-input { flex: 1; height: 88rpx; line-height: 88rpx; font-size: 29rpx; color: #2c2723; }
	.login-error { margin: -4rpx 0 20rpx; padding: 15rpx 20rpx; border-radius: 18rpx; color: #b7463c; background: #ffe9e4; font-size: 24rpx; }
	.login-btn { min-height: 94rpx; border-radius: 28rpx; margin-top: 8rpx; font-size: 31rpx; letter-spacing: 1rpx; }
	.demo-hint { margin-top: 26rpx; display: flex; align-items: center; justify-content: center; gap: 10rpx; padding: 15rpx 18rpx; border-radius: 18rpx; background: #edf6f2; color: #4e7e73; font-size: 23rpx; }
	.demo-dot { width: 12rpx; height: 12rpx; border-radius: 50%; background: #4aa394; }
	.privacy-note { display: block; margin-top: 20rpx; text-align: center; color: #a09589; font-size: 21rpx; line-height: 1.65; }
	.login-footer { margin-top: 42rpx; display: flex; flex-direction: column; align-items: center; text-align: center; }
	.footer-main { color: #8b7d70; font-size: 24rpx; font-weight: 600; }
	.footer-sub { margin-top: 6rpx; color: #ada195; font-size: 21rpx; }
</style>
