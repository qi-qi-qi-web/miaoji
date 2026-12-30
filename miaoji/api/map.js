import { USE_MOCK } from '../utils/config.js'
import { request } from '../utils/request.js'
import { ensureLocationPermission } from '../utils/device-permission.js'
import * as mock from '../mock/index.js'

/** API-11 附近点位：只传 GCJ-02 经纬度；逆地理失败时后端仍返回原始 spots。 */
export function getNearby(params) {
	if (USE_MOCK) return mock.mockNearby(params)
	return request({ url: '/api/map/nearby', method: 'GET', data: params || {} })
}

/** 获取 GCJ-02 定位；原型使用明确的模拟定位，真实模式才调用系统定位。 */
export function locateUser() {
	if (USE_MOCK) return mock.mockSimulatedLocation()
	return ensureLocationPermission().then(() => new Promise((resolve, reject) => {
		uni.getLocation({
			type: 'gcj02',
			isHighAccuracy: true,
			success: (res) => resolve({
				longitude: Number(res.longitude),
				latitude: Number(res.latitude),
				simulated: false
			}),
			fail: (err) => reject({ code: 0, message: '定位未成功，已停留在校园中心', raw: err })
		})
	}))
}
