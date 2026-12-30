import { request } from '../utils/request.js'
import { ensureLocationPermission } from '../utils/device-permission.js'

/** API-11 附近点位：只传 GCJ-02 经纬度；逆地理失败时后端仍返回原始 spots。 */
export function getNearby(params) {
	return request({ url: '/api/map/nearby', method: 'GET', data: params || {} })
}

/** 获取 GCJ-02 坐标；未获得定位权限或定位失败时由地图页保留校园中心与公开点位。 */
export function locateUser() {
	return ensureLocationPermission().then(() => new Promise((resolve, reject) => {
		uni.getLocation({
			type: 'gcj02',
			isHighAccuracy: true,
			success: (res) => resolve({
				longitude: Number(res.longitude),
				latitude: Number(res.latitude)
			}),
			fail: (err) => reject({ code: 0, message: '定位未成功，已停留在校园中心', raw: err })
		})
	}))
}
