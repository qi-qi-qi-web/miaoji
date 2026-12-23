// 客户端运行配置是唯一入口：页面、组件、接口模块不得散落主机地址。
// 当前交付的是可在 HBuilderX 中独立点击的原型骨架，默认使用本地演示数据。
export const USE_MOCK = true

// 真机联调时改为电脑在同一局域网下的地址，例如 http://192.168.1.20:8080。
// Android 模拟器访问宿主机可使用 http://10.0.2.2:8080。
export const BASE_URL = 'http://10.0.2.2:8080'

// GCJ-02 坐标，仅作为地图未定位时的默认视野与定位失败回退中心。
export const CAMPUS_CENTER = Object.freeze({
	longitude: 113.61762,
	latitude: 22.72170,
	name: '校园中心'
})

// 校园合理范围；真实定位超出此范围视为异常，不发送逆地理请求。
export const CAMPUS_RANGE = Object.freeze({
	minLongitude: 113.6070,
	maxLongitude: 113.6280,
	minLatitude: 22.7140,
	maxLatitude: 22.7310
})

// 仅用于原型演示“定位成功后附近排序”，不参与真实 API 请求。
export const MOCK_LOCATION = Object.freeze({
	longitude: 113.61880,
	latitude: 22.72068,
	name: '学生活动中心附近'
})

// 原型演示账号，仅本地 mock 校验使用，不代表后端生产账号。
export const MOCK_DEMO_ACCOUNT = Object.freeze({ username: 'qiqi', password: 'demo123' })

// 真实高德 Android / Web Key 均不写入前端源码。
export const MAP_KEY_NAME = ''
