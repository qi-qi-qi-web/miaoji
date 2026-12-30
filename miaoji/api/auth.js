import { request } from '../utils/request.js'

/** API-01 登录：成功后由页面持久化 token 与用户资料。 */
export function login(payload) {
	return request({ url: '/api/auth/login', method: 'POST', data: payload, allowUnauthorized: true })
}

/** 自主注册普通用户：成功后直接获得登录态并进入图鉴。 */
export function register(payload) {
	return request({ url: '/api/auth/register', method: 'POST', data: payload, allowUnauthorized: true })
}

/** API-02 退出登录：即使后端不可用，本地页面也会清理会话。 */
export function logout() {
	return request({ url: '/api/auth/logout', method: 'POST' })
}
