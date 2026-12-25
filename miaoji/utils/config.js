// 客户端运行配置是唯一入口：页面、组件、接口模块不得散落主机地址。
// 默认使用可离线演示的 Mock；显式设置 VITE_USE_MOCK=false 才启用真实后端。
const env = import.meta.env || {}
export const USE_MOCK = env.VITE_USE_MOCK !== 'false'

// 通过构建环境 VITE_BASE_URL 注入当前设备可访问的后端地址，不把临时联调地址写进业务代码。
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
	minLongitude: 106.1350,
	maxLongitude: 106.1430,
	minLatitude: 38.4930,
	maxLatitude: 38.5010
})

// 仅用于原型演示“定位成功后附近排序”，不参与真实 API 请求。
export const MOCK_LOCATION = Object.freeze({
	longitude: 106.139883,
	latitude: 38.496666,
	name: '学生活动中心附近'
})

// 原型演示账号，仅本地 mock 校验使用，不代表后端生产账号。
export const MOCK_DEMO_ACCOUNT = Object.freeze({ username: 'qiqi', password: 'demo123' })

// 真实高德 Android / Web Key 均不写入前端源码。
export const MAP_KEY_NAME = ''
