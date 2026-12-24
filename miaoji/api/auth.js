import { USE_MOCK } from '../utils/config.js'
import { request } from '../utils/request.js'
import * as mock from '../mock/index.js'

/** API-01 登录：成功后由页面持久化 token 与用户资料。 */
export function login(payload) {
	if (USE_MOCK) return mock.mockLogin(payload)
	return request({ url: '/api/auth/login', method: 'POST', data: payload, allowUnauthorized: true })
}

/** 自主注册普通用户：成功后直接获得登录态并进入图鉴。 */
export function register(payload) {
	if (USE_MOCK) return mock.mockRegister(payload)
	return request({ url: '/api/auth/register', method: 'POST', data: payload, allowUnauthorized: true })
}

/** API-02 退出登录：即使后端不可用，本地页面也会清理会话。 */
export function logout() {
	if (USE_MOCK) return mock.mockLogout()
	return request({ url: '/api/auth/logout', method: 'POST' })
}
