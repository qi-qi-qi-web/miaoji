<template>
	<view class="login-page safe-top">
		<view class="glow glow-one"></view>
		<view class="glow glow-two"></view>
		<view class="login-inner">
			<view class="brand-area">
				<view class="brand-mark"><text>🐾</text></view>
				<text class="brand-name">喵籍</text>
				<text class="brand-slogan">记录校园里的每一只猫</text>
			</view>

			<view class="login-card card">
				<view class="auth-tabs" role="tablist">
					<view class="auth-tab" :class="{ active: mode === 'login' }" @click="switchMode('login')"><text>登录</text></view>
					<view class="auth-tab" :class="{ active: mode === 'register' }" @click="switchMode('register')"><text>注册</text></view>
				</view>
				<view class="welcome-row">
					<text class="welcome-title">{{ mode === 'login' ? '欢迎回来' : '加入喵籍' }}</text>
					<view class="mini-paw">🐈</view>
				</view>

				<view v-if="mode === 'register'" class="form-field">
					<text class="field-label">昵称</text>
					<view class="input-shell" :class="{ active: focusField === 'nickname' }">
						<text class="input-icon">😺</text>
						<input class="login-input" v-model="nickname" maxlength="30" placeholder="同学们怎么称呼你（2–30 字）" placeholder-class="placeholder" confirm-type="next" @focus="focusField = 'nickname'" @blur="focusField = ''" />
					</view>
				</view>
				<view class="form-field">
					<text class="field-label">用户名</text>
					<view class="input-shell" :class="{ active: focusField === 'username' }">
						<text class="input-icon">👤</text>
						<input class="login-input" v-model="username" maxlength="30" :placeholder="mode === 'register' ? '3–30 位字母、数字或下划线' : '请输入用户名'" placeholder-class="placeholder" confirm-type="next" @focus="focusField = 'username'" @blur="focusField = ''" />
					</view>
				</view>
				<view class="form-field">
					<text class="field-label">密码</text>
					<view class="input-shell" :class="{ active: focusField === 'password' }">
						<text class="input-icon">🔒</text>
						<input class="login-input" v-model="password" password maxlength="64" :placeholder="mode === 'register' ? '请设置 8–64 位密码' : '请输入密码'" placeholder-class="placeholder" confirm-type="next" @focus="focusField = 'password'" @blur="focusField = ''" @confirm="mode === 'login' && handleLogin()" />
					</view>
				</view>
				<view v-if="mode === 'register'" class="form-field">
					<text class="field-label">确认密码</text>
					<view class="input-shell" :class="{ active: focusField === 'confirm' }">
						<text class="input-icon">🔐</text>
						<input class="login-input" v-model="confirmPassword" password maxlength="64" placeholder="再输入一次密码" placeholder-class="placeholder" confirm-type="done" @focus="focusField = 'confirm'" @blur="focusField = ''" @confirm="handleRegister" />
					</view>
				</view>
				<view v-if="errorMsg" class="login-error">⚠ {{ errorMsg }}</view>
				<view class="login-btn btn btn-primary" :class="{ 'btn-disabled': submitting }" @click="mode === 'login' ? handleLogin() : handleRegister()">
					<text>{{ submitting ? (mode === 'login' ? '正在登录…' : '正在创建…') : (mode === 'login' ? '登录，去看看猫 →' : '创建账号，加入喵籍 →') }}</text>
				</view>
				<view class="demo-hint" v-if="mode === 'login' && isMock">
					<text class="demo-dot"></text>
					<text>演示账号：{{ demoAccount.username }} / {{ demoAccount.password }}</text>
				</view>
				<view class="register-note" v-if="mode === 'register'">
					<text>注册后即可共同维护猫咪档案 · 观猫点由校园统一维护</text>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	import { login, register as registerUser } from '../../api/auth.js'
	import { MOCK_DEMO_ACCOUNT, USE_MOCK } from '../../utils/config.js'
	import { getToken, saveSession } from '../../utils/request.js'

	export default {
		data: function() {
			return {
				mode: 'login',
				username: USE_MOCK ? MOCK_DEMO_ACCOUNT.username : '',
				password: USE_MOCK ? MOCK_DEMO_ACCOUNT.password : '',
				nickname: '',
				confirmPassword: '',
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
			switchMode: function(next) {
				if (this.submitting || this.mode === next) return
				this.mode = next
				this.errorMsg = ''
				this.password = ''
				this.confirmPassword = ''
				if (next === 'register') {
					this.username = ''
					this.nickname = ''
				} else if (this.isMock) {
					this.username = this.demoAccount.username
					this.password = this.demoAccount.password
				}
			},
			finishAuth: function(data, username, isRegister) {
				saveSession(data.token, data.user)
				try { uni.setStorageSync('miaoji_last_username', username) } catch (e) {}
				this.submitting = false
				if (isRegister) {
					uni.showToast({ title: '注册成功', icon: 'success', duration: 1200 })
				}
				uni.reLaunch({ url: '/pages/index/index' })
			},
			handleLogin: function() {
				if (this.submitting) return
				this.errorMsg = ''
				const username = String(this.username || '').trim()
				const password = String(this.password || '')
				if (!username) { this.errorMsg = '请输入用户名'; return }
				if (!password) { this.errorMsg = '请输入密码'; return }
				this.submitting = true
				login({ username: username, password: password }).then((data) => {
					this.finishAuth(data, username, false)
				}).catch((err) => {
					this.submitting = false
					this.errorMsg = (err && err.message) || '登录失败，请检查后重试'
					this.password = ''
				})
			},
			handleRegister: function() {
				if (this.submitting) return
				this.errorMsg = ''
				const username = String(this.username || '').trim()
				const nickname = String(this.nickname || '').trim()
				const password = String(this.password || '')
				if (!/^[A-Za-z0-9_]{3,30}$/.test(username)) { this.errorMsg = '用户名须为 3–30 位字母、数字或下划线'; return }
				if (nickname.length < 2 || nickname.length > 30) { this.errorMsg = '昵称长度须为 2–30 个字符'; return }
				if (password.length < 8 || password.length > 64) { this.errorMsg = '密码长度须为 8–64 个字符'; return }
				if (!password.trim()) { this.errorMsg = '密码不能全为空格'; return }
				if (password !== this.confirmPassword) { this.errorMsg = '两次输入的密码不一致'; return }
				this.submitting = true
				registerUser({ username: username, nickname: nickname, password: password }).then((data) => {
					this.finishAuth(data, username, true)
				}).catch((err) => {
					this.submitting = false
					this.errorMsg = (err && err.message) || '注册失败，请检查后重试'
					this.confirmPassword = ''
				})
			}
		}
	}
</script>

<style scoped>
	.login-page {
		position: relative;
		min-height: 100vh;
		overflow-x: hidden;
		background: linear-gradient(180deg, #fff5ea 0%, #fbf7f1 46%, #f7f0e6 100%);
	}
	.glow { position: absolute; border-radius: 50%; filter: blur(2rpx); pointer-events: none; }
	.glow-one { width: 520rpx; height: 520rpx; top: -190rpx; right: -180rpx; background: radial-gradient(circle, rgba(255, 193, 147, 0.55), rgba(255, 214, 187, 0)); }
	.glow-two { width: 430rpx; height: 430rpx; top: 290rpx; left: -240rpx; background: radial-gradient(circle, rgba(180, 226, 211, 0.42), rgba(220, 242, 233, 0)); }
	.login-inner { position: relative; z-index: 1; padding: 76rpx 42rpx calc(50rpx + env(safe-area-inset-bottom)); display: flex; flex-direction: column; align-items: center; }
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
	.brand-name { margin-top: 24rpx; font-family: "STSong", "Songti SC", "SimSun", serif; font-size: 78rpx; font-weight: 900; letter-spacing: 9rpx; color: #2b2622; line-height: 1.25; }
	.brand-slogan { margin-top: 6rpx; color: #8e7f72; font-size: 26rpx; letter-spacing: 2rpx; }
	.login-card { width: 100%; margin-top: 40rpx; padding: 28rpx 34rpx 36rpx; border-radius: 40rpx; background: rgba(255, 253, 249, 0.95); }
	.auth-tabs { display: flex; padding: 8rpx; border-radius: 24rpx; background: #f8efe3; margin-bottom: 28rpx; }
	.auth-tab { flex: 1; height: 64rpx; line-height: 64rpx; text-align: center; border-radius: 19rpx; font-size: 27rpx; font-weight: 700; color: #8d7b6c; }
	.auth-tab.active { background: #fffaf4; color: #de6548; box-shadow: 0 5rpx 16rpx rgba(130, 90, 55, 0.08); }
	.welcome-row { display: flex; align-items: center; justify-content: space-between; margin-bottom: 28rpx; }
	.welcome-title { display: block; font-size: 35rpx; font-weight: 800; color: #342d28; }
	.mini-paw { width: 74rpx; height: 74rpx; border-radius: 50%; background: #fff0e4; display: flex; align-items: center; justify-content: center; font-size: 38rpx; }
	.form-field { margin-bottom: 22rpx; }
	.form-field .field-label { display: block; font-size: 25rpx; font-weight: 700; color: #5d5148; margin-bottom: 10rpx; }
	.input-shell { height: 90rpx; border-radius: 26rpx; border: 2rpx solid #eadfce; background: #fffaf4; display: flex; align-items: center; padding: 0 24rpx; transition: border-color 0.2s; }
	.input-shell.active { border-color: #f0a88e; background: #fffdf9; }
	.input-icon { width: 46rpx; font-size: 28rpx; opacity: 0.72; }
	.login-input { flex: 1; height: 86rpx; line-height: 86rpx; font-size: 29rpx; color: #2c2723; }
	.login-error { margin: -2rpx 0 18rpx; padding: 15rpx 20rpx; border-radius: 18rpx; color: #b7463c; background: #ffe9e4; font-size: 24rpx; }
	.login-btn { min-height: 94rpx; border-radius: 28rpx; margin-top: 8rpx; font-size: 31rpx; letter-spacing: 1rpx; }
	.demo-hint { margin-top: 26rpx; display: flex; align-items: center; justify-content: center; gap: 10rpx; padding: 15rpx 18rpx; border-radius: 18rpx; background: #edf6f2; color: #4e7e73; font-size: 23rpx; }
	.demo-dot { width: 12rpx; height: 12rpx; border-radius: 50%; background: #4aa394; }
	.register-note { margin-top: 24rpx; text-align: center; font-size: 22rpx; line-height: 1.65; color: #847567; }
</style>
