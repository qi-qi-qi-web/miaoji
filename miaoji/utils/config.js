// 客户端运行配置是唯一入口：页面、组件、接口模块不得散落主机地址。
// 客户端始终连接真实后端；构建环境通过 VITE_BASE_URL 注入设备可访问的地址。
const env = import.meta.env || {}

// Android 模拟器可用 http://10.0.2.2:8080；真机需填电脑的局域网地址。
export const BASE_URL = env.VITE_BASE_URL || 'http://10.0.2.2:8080'

// GCJ-02 坐标，仅作为地图未定位时的默认视野与定位失败回退中心。
export const CAMPUS_CENTER = Object.freeze({
	longitude: 106.13920,
	latitude: 38.49750,
	name: '校园中心'
})

// 校园合理范围；真实定位超出此范围视为异常，不发送逆地理请求。
export const CAMPUS_RANGE = Object.freeze({
	minLongitude: 106.1270,
	maxLongitude: 106.1500,
	minLatitude: 38.4900,
	maxLatitude: 38.5070
})

// 真实高德 Android / Web Key 均不写入前端源码。
export const MAP_KEY_NAME = ''
