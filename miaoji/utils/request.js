import { BASE_URL, USE_MOCK } from './config.js'

const TOKEN_KEY = 'token'
const USER_KEY = 'miaoji_user'
let redirecting = false

export function getToken() {
	try { return uni.getStorageSync(TOKEN_KEY) || '' } catch (e) { return '' }
}

export function getStoredUser() {
	try { return uni.getStorageSync(USER_KEY) || null } catch (e) { return null }
}

export function saveSession(token, user) {
	uni.setStorageSync(TOKEN_KEY, token)
	uni.setStorageSync(USER_KEY, user || null)
}

export function clearSession() {
	try { uni.removeStorageSync(TOKEN_KEY) } catch (e) {}
	try { uni.removeStorageSync(USER_KEY) } catch (e) {}
}

export function request(options) {
	const opts = options || {}
	const token = getToken()
	const header = Object.assign({ 'Content-Type': 'application/json' }, opts.header || {})
	if (token) header.Authorization = 'Bearer ' + token
	return new Promise((resolve, reject) => {
		uni.request({
			url: BASE_URL + opts.url,
			method: opts.method || 'GET',
			data: opts.data || undefined,
			header: header,
			timeout: opts.timeout || 12000,
			success: (response) => {
				const body = response.data || {}
				const status = response.statusCode
				if (opts.allowUnauthorized && status === 401) {
					reject({ code: 401, message: body.message || '未登录或登录已失效' })
					return
				}
				if (status === 401 || body.code === 401) {
					handleUnauthorized()
					reject({ code: 401, message: body.message || '未登录或登录已失效' })
					return
				}
				if (status < 200 || status >= 300) {
					reject({ code: status, message: body.message || '服务暂时不可用，请稍后重试' })
					return
				}
				if (body.code === 0) {
					resolve(body.data)
					return
				}
				reject({ code: body.code, message: body.message || '请求未成功，请稍后重试' })
			},
			fail: () => {
				reject({ code: -1, message: '网络连接失败，请检查后端服务是否可用' })
			}
		})
	})
}

function handleUnauthorized() {
	clearSession()
	if (redirecting) return
	redirecting = true
	setTimeout(() => {
		redirecting = false
		uni.reLaunch({ url: '/pages/login/login' })
	}, 0)
}

/** 真实环境走 multipart；原型模式直接返回本地预览路径，不伪装为服务器上传。 */
export function uploadImage(filePath) {
	if (USE_MOCK) return Promise.resolve({ path: filePath })
	return new Promise((resolve, reject) => {
		const token = getToken()
		uni.uploadFile({
			url: BASE_URL + '/api/files/images',
			filePath: filePath,
			name: 'file',
			header: token ? { Authorization: 'Bearer ' + token } : {},
			success: (response) => {
				let body = {}
				try { body = typeof response.data === 'string' ? JSON.parse(response.data) : response.data } catch (e) {}
				if (response.statusCode === 401 || body.code === 401) {
					handleUnauthorized()
					reject({ code: 401, message: body.message || '未登录或登录已失效' })
					return
				}
				if (body.code === 0 && body.data && body.data.path) {
					resolve(body.data)
					return
				}
				reject({ code: body.code || response.statusCode, message: body.message || '图片上传失败，请重试' })
			},
			fail: () => reject({ code: -1, message: '图片上传失败，请检查网络后重试' })
		})
	})
}
