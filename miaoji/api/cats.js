import { USE_MOCK } from '../utils/config.js'
import { request } from '../utils/request.js'
import * as mock from '../mock/index.js'

/** API-03 图鉴列表：keyword / spotId / lifeStatus / healthStatus / page / size 等。 */
export function listCats(params) {
	if (USE_MOCK) return mock.mockListCats(params)
	return request({ url: '/api/cats', method: 'GET', data: params || {} })
}

/** API-04 猫咪详情（含公开点位、相册与最近三条投喂）。 */
export function getCat(id) {
	if (USE_MOCK) return mock.mockGetCat(id)
	return request({ url: '/api/cats/' + id, method: 'GET' })
}

/** 协作编辑记录（只读）：编辑者、时间、改动字段与旧值→新值。 */
export function getCatEditHistory(id, params) {
	if (USE_MOCK) return mock.mockGetCatEditHistory(id, params)
	return request({ url: '/api/cats/' + id + '/edit-history', method: 'GET', data: params || {} })
}

/** API-05 新建档案。 */
export function createCat(payload) {
	if (USE_MOCK) return mock.mockCreateCat(payload)
	return request({ url: '/api/cats', method: 'POST', data: payload })
}

/** API-06 全量更新档案：所有已登录同学可协作编辑，由后端记录编辑者与差异。 */
export function updateCat(id, payload) {
	if (USE_MOCK) return mock.mockUpdateCat(id, payload)
	return request({ url: '/api/cats/' + id, method: 'PUT', data: payload })
}

/** API-07 删除档案：破坏性操作仍仅限建档者。 */
export function deleteCat(id) {
	if (USE_MOCK) return mock.mockDeleteCat(id)
	return request({ url: '/api/cats/' + id, method: 'DELETE' })
}

/** API-08 我创建的档案，分页结果。 */
export function listMyCats(params) {
	if (USE_MOCK) return mock.mockListMine(params)
	return request({ url: '/api/cats/mine', method: 'GET', data: params || {} })
}

/** 本机收藏 / 搜索历史只在原型阶段由本地数据层维护，不伪装为服务端接口。 */
export const localFavorites = {
	all: mock.getFavorites,
	save: mock.saveFavorites,
	clear: mock.clearLocalPrototype
}

export const localSearch = {
	all: mock.getSearchHistory,
	push: mock.pushSearchHistory
}
