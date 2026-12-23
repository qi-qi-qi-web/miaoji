import { USE_MOCK } from '../utils/config.js'
import { request } from '../utils/request.js'
import * as mock from '../mock/index.js'

/** API-12 新增投喂小记；只允许在校猫，不改动档案归属。 */
export function createFeeding(payload) {
	if (USE_MOCK) return mock.mockCreateFeeding(payload)
	return request({ url: '/api/feeding-logs', method: 'POST', data: payload })
}

/** API-13 查询某只猫的投喂记录（分页）。 */
export function listFeedingLogs(params) {
	if (USE_MOCK) return mock.mockListFeeding(params)
	return request({ url: '/api/feeding-logs', method: 'GET', data: params || {} })
}

/** API-14 查询我提交过的投喂记录（分页）。 */
export function listMyFeedings(params) {
	if (USE_MOCK) return mock.mockListMineFeeding(params)
	return request({ url: '/api/feeding-logs/mine', method: 'GET', data: params || {} })
}
