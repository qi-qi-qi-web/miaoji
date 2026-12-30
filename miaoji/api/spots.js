import { request, uploadImage } from '../utils/request.js'

/** API-09 上传单张图片（页面也可直接调用 uploadImage 获取上传中的 UI 状态）。 */
export function uploadCatImage(filePath) {
	return uploadImage(filePath)
}

/** API-10 获取公开粗略观猫点及在校猫档案数。 */
export function listSpots() {
	return request({ url: '/api/spots', method: 'GET' })
}
