// 仅在 Android App 运行时向系统申请所需权限；H5、Mock 和小程序保持原有选择能力。
function isAndroidApp() {
	return typeof plus !== 'undefined' && plus.android &&
		typeof plus.android.requestPermissions === 'function' &&
		String((plus.os && plus.os.name) || '').toLowerCase() === 'android'
}

function androidVersion() {
	const matched = String((plus.os && plus.os.version) || '').match(/^\d+/)
	return matched ? Number(matched[0]) : 0
}

function permissionError(message, permanent) {
	const error = new Error(message)
	error.code = 'PERMISSION_DENIED'
	error.permanent = !!permanent
	return error
}

function requestNativePermission(permissions, deniedMessage) {
	if (!isAndroidApp()) return Promise.resolve()
	return new Promise((resolve, reject) => {
		try {
			plus.android.requestPermissions(permissions, (result) => {
				const granted = (result && result.granted) || []
				const deniedAlways = (result && result.deniedAlways) || []
				if (granted.length > 0) resolve(result)
				else reject(permissionError(deniedMessage, deniedAlways.length > 0))
			}, () => reject(permissionError(deniedMessage, false)))
		} catch (e) {
			reject(permissionError(deniedMessage, false))
		}
	})
}

export function ensureCameraPermission() {
	return requestNativePermission(['android.permission.CAMERA'], '未获得相机权限，无法拍摄照片')
}

export function ensureAlbumPermission() {
	if (!isAndroidApp()) return Promise.resolve()
	const version = androidVersion()
	let permissions
	if (version >= 14) {
		permissions = [
			'android.permission.READ_MEDIA_IMAGES',
			'android.permission.READ_MEDIA_VISUAL_USER_SELECTED'
		]
	} else if (version >= 13) {
		permissions = ['android.permission.READ_MEDIA_IMAGES']
	} else {
		permissions = ['android.permission.READ_EXTERNAL_STORAGE']
	}
	return requestNativePermission(permissions, '未获得相册权限，无法选择图片')
}

export function ensureLocationPermission() {
	return requestNativePermission([
		'android.permission.ACCESS_FINE_LOCATION',
		'android.permission.ACCESS_COARSE_LOCATION'
	], '未获得定位权限，已停留在校园中心')
}

function cancelledError() {
	const error = new Error('用户取消')
	error.cancelled = true
	return error
}

/**
 * Android 上先让同学明确选择“拍照/从相册选择”，再按所选来源申请权限并拉起系统选择器。
 * 拒绝或取消失败时返回可读错误，不修改页面原有内容；其它平台保持原 uni.chooseImage 行为。
 */
export function chooseImageWithPermission(options) {
	const opts = options || {}
	if (!isAndroidApp()) {
		return new Promise((resolve, reject) => {
			uni.chooseImage(Object.assign({}, opts, { success: resolve, fail: reject }))
		})
	}
	return new Promise((resolve, reject) => {
		uni.showActionSheet({
			itemList: ['拍照', '从相册选择'],
			success: (pick) => {
				const index = Number(pick.tapIndex)
				const camera = index === 0
				const ensure = camera ? ensureCameraPermission() : (index === 1 ? ensureAlbumPermission() : Promise.reject(cancelledError()))
				ensure.then(() => {
					uni.chooseImage(Object.assign({}, opts, {
						sourceType: [camera ? 'camera' : 'album'],
						success: resolve,
						fail: (err) => {
							if (String((err && err.errMsg) || '').toLowerCase().includes('cancel')) reject(cancelledError())
							else reject(new Error(camera ? '拍照失败，请检查相机是否可用' : '选择图片失败，请重试'))
						}
					}))
				}).catch(reject)
			},
			fail: () => reject(cancelledError())
		})
	})
}
