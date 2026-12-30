import { request } from '../utils/request.js'

/** API-12 新增投喂小记；只允许在校猫，不改动档案归属。 */
export function createFeeding(payload) {
	return request({ url: '/api/feeding-logs', method: 'POST', data: payload })
}

/** API-13 查询某只猫的投喂记录（分页）。 */
export function listFeedingLogs(params) {
	return request({ url: '/api/feeding-logs', method: 'GET', data: params || {} })
}

/** API-14 查询我提交过的投喂记录（分页）。 */
export function listMyFeedings(params) {
	return request({ url: '/api/feeding-logs/mine', method: 'GET', data: params || {} })
}
