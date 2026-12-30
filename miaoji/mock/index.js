// 本地原型数据层：只服务 USE_MOCK=true 的离线点击演示。
// 账号、猫名、投喂、地图底图均为演示占位，不代表真实 App 运行或真实数据库数据。
import { CAMPUS_CENTER, MOCK_DEMO_ACCOUNT, MOCK_LOCATION, USE_MOCK } from '../utils/config.js'
import { formatDateTime, nowText, toDate } from '../utils/format.js'

const DB_KEY = 'miaoji_mock_db_v3'
const FAVORITES_KEY = 'miaoji_favorites'
const SEARCH_KEY = 'miaoji_search_history'

const USERS = [
	{ id: 1, username: 'qiqi', password: 'demo123', nickname: '齐同学', avatarPath: '' },
	{ id: 2, username: 'linya', password: 'demo123', nickname: '林同学', avatarPath: '' },
	{ id: 3, username: 'chenyu', password: 'demo123', nickname: '陈同学', avatarPath: '' }
]

const SPOTS = [
	{ id: 1, name: '怀远校区咖啡屋', address: '怀远校区 · 文萃北街217号', longitude: 106.139848, latitude: 38.495205, radiusM: 70, description: '校区内的咖啡店周边，常有猫在安静角落歇脚；请远观，不追摸、不投喂人类食物。' },
	{ id: 2, name: '菜鸟驿站', address: '怀远校区 · 8号公寓对面', longitude: 106.139560, latitude: 38.493220, radiusM: 60, description: '同学们取寄快递的必经处，来往较多；请留出通道，不要围堵休息的猫。' },
	{ id: 3, name: '食堂后门小花坛', address: '怀远校区 · 兰竹苑餐厅后门', longitude: 106.140162, latitude: 38.494972, radiusM: 60, description: '食堂后门的小花坛，常用餐后经过；可远观，不提倡随意投喂人类食物。' },
	{ id: 4, name: '文萃校区图书馆', address: '文萃校区 · 图书馆', longitude: 106.136031, latitude: 38.501761, radiusM: 70, description: '图书馆外的安静角落，常有猫在绿荫下歇脚；请轻声观察，不追逐。' },
	{ id: 5, name: '文萃校区兰沁苑餐厅', address: '文萃校区 · 兰沁苑餐厅', longitude: 106.132425, latitude: 38.503425, radiusM: 65, description: '餐厅周边的绿化带，来往同学较多；请在步道外侧轻声观察。' },
	{ id: 6, name: '文萃校区德润楼', address: '文萃校区 · 德润楼', longitude: 106.133725, latitude: 38.501925, radiusM: 60, description: '教学楼外的安静角落，常有猫在树荫下休息；请勿追逐或惊醒它们。' },
	{ id: 7, name: '贺兰山校区餐厅', address: '贺兰山校区 · 餐厅', longitude: 106.145149, latitude: 38.504338, radiusM: 65, description: '餐厅周边的开阔绿地，饭点人来人往；请与猫咪保持距离，不妨碍通行。' },
	{ id: 8, name: '贺兰山校区文荟楼', address: '贺兰山校区 · 文荟楼', longitude: 106.146703, latitude: 38.504516, radiusM: 70, description: '文荟楼外的绿化带，适合远远观察；请保持安静，不打扰猫咪休息。' },
	{ id: 9, name: '贺兰山校区教学楼', address: '贺兰山校区 · 教学楼', longitude: 106.140320, latitude: 38.502167, radiusM: 60, description: '教学楼附近的草坪与步道，请只远观，不聚集、不追逐。' }
]

function seedCats() {
	return [
		{ id: 101, name: '橘子', gender: '公', coatColor: '橘白', personality: '贪吃、慢热、爱贴贴', friendliness: '亲人', healthStatus: '需观察', sterilized: 1, lifeStatus: '在校', relationshipNote: '常驻图书馆南门，和奶盖是好饭搭子', story: '第一次见是在图书馆南门的银杏树下，它很自然地在台阶上坐下，像在等一份午饭。现在听到开罐头的动静就会小跑过来。最近吃饭有一点慢，已提醒同伴多观察它的口腔情况。', coverPath: '', spotId: 1, createdById: 1, createdAt: '2026-12-19 10:20:00', updatedAt: '2026-12-23 09:18:00', photos: [{ id: 501, path: '', caption: '银杏树下的午后', sortOrder: 0 }], _tone: 'orange', _emoji: '🐈' },
		{ id: 102, name: '小橘灯', gender: '母', coatColor: '橘色', personality: '胆大、好奇、爱巡逻', friendliness: '警惕', healthStatus: '健康', sterilized: 0, lifeStatus: '在校', relationshipNote: '常在食堂后门等同学，但不喜欢被突然抱起', story: '有一双像小橘灯一样亮的眼睛。它喜欢沿着食堂后门的矮墙散步，听到脚步会停下来观察一会儿，再把尾巴翘得高高的。', coverPath: '', spotId: 3, createdById: 2, createdAt: '2026-12-18 12:05:00', updatedAt: '2026-12-22 19:02:00', photos: [], _tone: 'peach', _emoji: '🐱' },
		{ id: 103, name: '奶盖', gender: '母', coatColor: '白色', personality: '温柔、安静、慢条斯理', friendliness: '亲人', healthStatus: '需观察', sterilized: 1, lifeStatus: '在校', relationshipNote: '下午常在图书馆南门花坛边晒太阳', story: '通身雪白，只有耳朵尖有一点点浅橘。它吃饭总是慢条斯理，喜欢在离人群两步远的地方坐下，等一小块鸡肉。', coverPath: '', spotId: 1, createdById: 3, createdAt: '2026-12-17 15:30:00', updatedAt: '2026-12-21 17:45:00', photos: [], _tone: 'gold', _emoji: '🐱' },
		{ id: 104, name: '煤球', gender: '公', coatColor: '纯黑', personality: '谨慎、机敏、夜行', friendliness: '怕人', healthStatus: '健康', sterilized: 1, lifeStatus: '在校', relationshipNote: '听见脚步会躲进灌木丛，请远远观察', story: '一身乌黑的短毛，在夜色里只剩一对亮亮的眼睛。它胆子小，适应了图书馆东侧安静的环境，请不要追它，也不要强行靠近。', coverPath: '', spotId: 4, createdById: 2, createdAt: '2026-12-16 21:00:00', updatedAt: '2026-12-20 20:11:00', photos: [], _tone: 'slate', _emoji: '🐈‍⬛' },
		{ id: 105, name: '年糕', gender: '母', coatColor: '三花', personality: '黏人、话痨、爱晒太阳', friendliness: '亲人', healthStatus: '健康', sterilized: 1, lifeStatus: '在校', relationshipNote: '喜欢在教学楼东门长廊午睡', story: '三花长毛，像一块软软的年糕，是教学楼东门的长住居民。它喜欢晒着太阳打盹，也会冲着熟悉的人轻轻叫两声。', coverPath: '', spotId: 2, createdById: 1, createdAt: '2026-12-15 16:10:00', updatedAt: '2026-12-20 16:30:00', photos: [], _tone: 'gold', _emoji: '🐈' },
		{ id: 106, name: '橘座', gender: '公', coatColor: '橘白', personality: '沉稳、淡定、爱吃', friendliness: '亲人', healthStatus: '健康', sterilized: 1, lifeStatus: '在校', relationshipNote: '食堂后门的资深“学长”', story: '不急不躁的橘白大猫，见到熟悉的人会慢悠悠地走过来坐下。即使被其他小猫抢了先，也依然保持自己的节奏。', coverPath: '', spotId: 3, createdById: 3, createdAt: '2026-12-14 08:30:00', updatedAt: '2026-12-19 10:06:00', photos: [], _tone: 'orange', _emoji: '🐈' }
	]
}

function seedFeeding() {
	return [
		{ id: 1, catId: 101, userId: 1, foodType: '鸡肉罐头', note: '吃得挺香，碗边留了一点', photoPath: '', fedAt: '2026-12-23 08:42:00', createdAt: '2026-12-23 08:43:00' },
		{ id: 2, catId: 105, userId: 1, foodType: '猫草棒', note: '闻了闻就开心地吃起来', photoPath: '', fedAt: '2026-12-23 07:55:00', createdAt: '2026-12-23 07:56:00' },
		{ id: 3, catId: 101, userId: 2, foodType: '猫饭', note: '食欲正常，旁边有清水', photoPath: '', fedAt: '2026-12-22 18:05:00', createdAt: '2026-12-22 18:06:00' },
		{ id: 4, catId: 102, userId: 1, foodType: '湿粮包', note: '小橘灯有点警觉，放远后才吃', photoPath: '', fedAt: '2026-12-22 12:10:00', createdAt: '2026-12-22 12:11:00' },
		{ id: 5, catId: 105, userId: 1, foodType: '猫条', note: '吃完主动蹭了蹭手', photoPath: '', fedAt: '2026-12-21 17:35:00', createdAt: '2026-12-21 17:36:00' },
		{ id: 6, catId: 101, userId: 1, foodType: '冻干小零食', note: '只吃了两口，有点慢', photoPath: '', fedAt: '2026-12-21 12:20:00', createdAt: '2026-12-21 12:21:00' },
		{ id: 7, catId: 103, userId: 2, foodType: '鸡胸肉', note: '奶盖慢条斯理，吃得干干净净', photoPath: '', fedAt: '2026-12-21 09:20:00', createdAt: '2026-12-21 09:21:00' },
		{ id: 8, catId: 106, userId: 3, foodType: '猫粮', note: '橘座正在认真干饭', photoPath: '', fedAt: '2026-12-20 08:05:00', createdAt: '2026-12-20 08:06:00' }
	]
}

function seedEditHistories() {
	return [
		{ id: 1, catId: 101, editorId: 2, editedAt: '2026-12-23 09:18:00', changedFields: '健康状况', changeDetail: '健康状况：「健康」→「需观察」' },
		{ id: 2, catId: 102, editorId: 1, editedAt: '2026-12-22 19:02:00', changedFields: '关系备注', changeDetail: '关系备注：「常在食堂后门等同学」→「常在食堂后门等同学，但不喜欢被突然抱起」' },
		{ id: 3, catId: 103, editorId: 1, editedAt: '2026-12-21 17:45:00', changedFields: '健康状况', changeDetail: '健康状况：「健康」→「需观察」' },
		{ id: 4, catId: 104, editorId: 3, editedAt: '2026-12-20 20:11:00', changedFields: '亲人性', changeDetail: '亲人性：「警惕」→「怕人」' },
		{ id: 5, catId: 105, editorId: 2, editedAt: '2026-12-20 16:30:00', changedFields: '健康状况', changeDetail: '健康状况：「需观察」→「健康」' },
		{ id: 6, catId: 106, editorId: 1, editedAt: '2026-12-19 10:06:00', changedFields: '性格关键词', changeDetail: '性格关键词：「爱吃、独来独往」→「沉稳、淡定、爱吃」' }
	]
}

function freshState() {
	// mock:// 只是演示占位标识，不指向真实文件；resolveImageUrl 会将其隐藏并回退到表情插画。
	const cats = seedCats().map((cat) => Object.assign({}, cat, {
		coverPath: cat.coverPath || 'mock://seed-cover-' + cat.id,
		photos: (cat.photos || []).map((photo, index) => Object.assign({}, photo, { path: photo.path || 'mock://seed-photo-' + cat.id + '-' + index }))
	}))
	return { version: 2, catSeq: 107, feedingSeq: 9, historySeq: 7, cats: cats, feedings: seedFeeding(), editHistories: seedEditHistories() }
}

let memoryState = null
let currentSessionUserId = 1

function loadState() {
	if (memoryState) return memoryState
	try {
		const stored = uni.getStorageSync(DB_KEY)
		if (stored && stored.version === 2 && Array.isArray(stored.cats) && Array.isArray(stored.editHistories)) memoryState = stored
	} catch (e) {}
	if (!memoryState) memoryState = freshState()
	return memoryState
}

function persist() {
	try { uni.setStorageSync(DB_KEY, memoryState) } catch (e) {}
}

function delay(result) {
	return new Promise((resolve) => {
		setTimeout(() => resolve(JSON.parse(JSON.stringify(result))), USE_MOCK ? 220 : 0)
	})
}

function failure(code, message) {
	return Promise.reject({ code: code, message: message })
}

function userBrief(id) {
	const user = USERS.find((item) => item.id === id) || { id: id || 0, nickname: '同学' }
	return { id: user.id, nickname: user.nickname }
}

function publicUser() {
	const user = USERS.find((item) => item.id === currentSessionUserId) || USERS[0]
	return { id: user.id, username: user.username, nickname: user.nickname, avatarPath: user.avatarPath }
}

function summary(cat) {
	return Object.assign({}, cat, {
		createdBy: userBrief(cat.createdById),
		spotName: (SPOTS.find((spot) => spot.id === cat.spotId) || {}).name || null
	})
}

function spotView(spot, state) {
	return Object.assign({}, spot, {
		catCount: state.cats.filter((cat) => cat.spotId === spot.id && cat.lifeStatus === '在校').length
	})
}

function feedingView(log) {
	const state = loadState()
	const cat = state.cats.find((item) => item.id === log.catId)
	return {
		id: log.id, catId: log.catId, catName: cat ? cat.name : '已删除的猫咪档案',
		user: userBrief(log.userId), foodType: log.foodType, note: log.note || '',
		photoPath: log.photoPath || '', fedAt: log.fedAt, createdAt: log.createdAt
	}
}

function paginate(list, page, size, mapper) {
	const safePage = Math.max(1, Number(page) || 1)
	const safeSize = Math.min(50, Math.max(1, Number(size) || 10))
	const start = (safePage - 1) * safeSize
	const items = list.slice(start, start + safeSize).map(mapper || ((item) => item))
	return { list: items, total: list.length, page: safePage, size: safeSize, pages: Math.ceil(list.length / safeSize) }
}

function sortByTimeDesc(field) {
	return (a, b) => {
		const left = toDate(a[field])
		const right = toDate(b[field])
		const diff = (right ? right.getTime() : 0) - (left ? left.getTime() : 0)
		return diff !== 0 ? diff : b.id - a.id
	}
}

export function mockLogin(payload) {
	const body = payload || {}
	const username = String(body.username || '').trim()
	const password = String(body.password || '')
	if (!username || !password) return failure(400, '请输入用户名和密码')
	const user = USERS.find((item) => item.username === username && item.password === password)
	if (!user) return failure(401, '用户名或密码不正确')
	currentSessionUserId = user.id
	return delay({ token: 'mock-token-' + user.username, user: publicUser() })
}

export function mockRegister(payload) {
	const body = payload || {}
	const username = String(body.username || '').trim()
	const nickname = String(body.nickname || '').trim()
	const password = String(body.password || '')
	if (!/^[A-Za-z0-9_]{3,30}$/.test(username)) return failure(400, '用户名须为 3–30 位字母、数字或下划线')
	if (nickname.length < 2 || nickname.length > 30) return failure(400, '昵称长度须为 2–30 个字符')
	if (password.length < 8 || password.length > 64) return failure(400, '密码长度须为 8–64 个字符')
	if (!password.trim()) return failure(400, '密码不能全为空格')
	if (USERS.some((item) => item.username === username)) return failure(409, '用户名已被使用，请换一个')
	const user = { id: USERS.reduce((max, item) => Math.max(max, item.id), 0) + 1, username: username, password: password, nickname: nickname, avatarPath: '' }
	USERS.push(user)
	currentSessionUserId = user.id
	return delay({ token: 'mock-token-' + user.username, user: publicUser() })
}

export function mockLogout() {
	return delay(null)
}

export function mockListCats(params) {
	const p = params || {}
	const state = loadState()
	let list = state.cats.slice()
	if (p.keyword) {
		const keyword = String(p.keyword).trim().toLowerCase()
		if (keyword) list = list.filter((cat) => (cat.name + ' ' + cat.coatColor).toLowerCase().indexOf(keyword) >= 0)
	}
	if (p.spotId !== undefined && p.spotId !== null && p.spotId !== '') list = list.filter((cat) => cat.spotId === Number(p.spotId))
	if (p.lifeStatus) list = list.filter((cat) => cat.lifeStatus === p.lifeStatus)
	if (p.healthStatus) list = list.filter((cat) => cat.healthStatus === p.healthStatus)
	if (p.gender) list = list.filter((cat) => cat.gender === p.gender)
	if (p.sterilized !== undefined && p.sterilized !== null && p.sterilized !== '') list = list.filter((cat) => Number(cat.sterilized) === Number(p.sterilized))
	if (p.friendliness) list = list.filter((cat) => cat.friendliness === p.friendliness)
	list.sort(sortByTimeDesc('updatedAt'))
	return delay(paginate(list, p.page, p.size, summary))
}

export function mockGetCat(id) {
	const state = loadState()
	const cat = state.cats.find((item) => item.id === Number(id))
	if (!cat) return failure(404, '猫咪档案不存在或已被删除')
	const base = summary(cat)
	const spot = SPOTS.find((item) => item.id === cat.spotId) || null
	const feeds = state.feedings.filter((log) => log.catId === cat.id).sort(sortByTimeDesc('fedAt'))
	return delay(Object.assign({}, base, {
		spot: spot ? spotView(spot, state) : null,
		photos: (cat.photos || []).slice().sort((a, b) => a.sortOrder - b.sortOrder),
		recentFeedings: feeds.slice(0, 3).map(feedingView)
	}))
}

function cleanPayload(body) {
	const p = body || {}
	const name = String(p.name || '').trim()
	if (!name) return { error: '请填写猫咪名字' }
	if (name.length > 30) return { error: '名字不能超过 30 个字' }
	if (!p.gender) return { error: '请选择性别' }
	if (!String(p.coatColor || '').trim()) return { error: '请填写毛色' }
	if (String(p.coatColor || '').trim().length > 50) return { error: '毛色不能超过 50 个字' }
	if (!p.friendliness) return { error: '请选择亲人性' }
	if (!p.healthStatus) return { error: '请选择健康状况' }
	if (!p.lifeStatus) return { error: '请选择在校状态' }
	if (p.sterilized === undefined || p.sterilized === null || p.sterilized === '') return { error: '请选择是否绝育' }
	if (String(p.story || '').length > 5000) return { error: '它的故事不能超过 5000 字' }
	if (String(p.personality || '').length > 255) return { error: '性格关键词不能超过 255 个字' }
	if (String(p.relationshipNote || '').length > 500) return { error: '关系备注不能超过 500 个字' }
	const photoPaths = Array.isArray(p.photoPaths) ? p.photoPaths.filter(Boolean).slice(0, 20) : []
	return {
		value: {
			name: name.trim(), gender: p.gender, coatColor: String(p.coatColor).trim(),
			personality: String(p.personality || '').trim(), friendliness: p.friendliness,
			healthStatus: p.healthStatus, sterilized: Number(p.sterilized), lifeStatus: p.lifeStatus,
			relationshipNote: String(p.relationshipNote || '').trim(), story: String(p.story || '').trim(),
			coverPath: String(p.coverPath || '').trim(), spotId: p.spotId ? Number(p.spotId) : null,
			photos: photoPaths.map((path, index) => ({ id: Date.now() + index, path: path, caption: '', sortOrder: index }))
		}
	}
}

function shorten(value) {
	const text = String(value === null || value === undefined ? '' : value).trim()
	if (!text) return '未填写'
	return text.length > 100 ? text.slice(0, 99) + '…' : text
}

function buildMockHistory(cat, next) {
	const labels = ['名字', '性别', '毛色', '性格关键词', '亲人性', '健康状况', '绝育', '在校状态', '关系备注', '它的故事', '封面', '公开观猫点', '相册']
	const before = {
		name: cat.name, gender: cat.gender, coatColor: cat.coatColor, personality: cat.personality || '',
		friendliness: cat.friendliness, healthStatus: cat.healthStatus, sterilized: Number(cat.sterilized) ? '是' : '否',
		lifeStatus: cat.lifeStatus, relationshipNote: cat.relationshipNote || '', story: cat.story || '',
		coverPath: cat.coverPath || '',
		spotId: cat.spotId ? ((SPOTS.find((s) => s.id === cat.spotId) || {}).name || String(cat.spotId)) : '',
		photos: (cat.photos || []).filter((p) => p.path !== cat.coverPath).sort((a, b) => a.sortOrder - b.sortOrder).map((p) => p.path).join('、')
	}
	const after = {
		name: next.name, gender: next.gender, coatColor: next.coatColor, personality: next.personality,
		friendliness: next.friendliness, healthStatus: next.healthStatus, sterilized: next.sterilized ? '是' : '否',
		lifeStatus: next.lifeStatus, relationshipNote: next.relationshipNote, story: next.story,
		coverPath: next.coverPath,
		spotId: next.spotId ? ((SPOTS.find((s) => s.id === next.spotId) || {}).name || String(next.spotId)) : '',
		photos: (next.photos || []).filter((p) => p.path !== next.coverPath).sort((a, b) => a.sortOrder - b.sortOrder).map((p) => p.path).join('、')
	}
	const keys = ['name', 'gender', 'coatColor', 'personality', 'friendliness', 'healthStatus', 'sterilized', 'lifeStatus', 'relationshipNote', 'story', 'coverPath', 'spotId', 'photos']
	const changed = []
	const details = []
	keys.forEach((key, index) => {
		if (String(before[key]).trim() !== String(after[key]).trim()) {
			changed.push(labels[index])
			details.push(labels[index] + '：「' + shorten(before[key]) + '」→「' + shorten(after[key]) + '」')
		}
	})
	return {
		changedFields: changed.length ? changed.join('、') : '未修改字段',
		changeDetail: details.length ? details.join('\n') : '本次提交未改变档案字段（仅刷新了保存时间）'
	}
}

export function mockCreateCat(body) {
	const parsed = cleanPayload(body)
	if (parsed.error) return failure(400, parsed.error)
	if (!parsed.value.coverPath) return failure(400, '请选择一张封面图片')
	const state = loadState()
	const now = nowText()
	const cat = Object.assign({ id: state.catSeq++, createdById: currentSessionUserId, createdAt: now, updatedAt: now }, parsed.value)
	state.cats.push(cat)
	persist()
	return delay(summary(cat))
}

export function mockUpdateCat(id, body) {
	const state = loadState()
	const cat = state.cats.find((item) => item.id === Number(id))
	if (!cat) return failure(404, '猫咪档案不存在或已被删除')
	const parsed = cleanPayload(body)
	if (parsed.error) return failure(400, parsed.error)
	if (!parsed.value.coverPath) return failure(400, '请选择一张封面图片')
	const change = buildMockHistory(cat, parsed.value)
	const editedAt = nowText()
	Object.assign(cat, parsed.value, { updatedAt: editedAt })
	state.editHistories.push(Object.assign({
		id: state.historySeq++, catId: cat.id, editorId: currentSessionUserId, editedAt: editedAt
	}, change))
	persist()
	return delay(summary(cat))
}

export function mockGetCatEditHistory(id, params) {
	const state = loadState()
	const cat = state.cats.find((item) => item.id === Number(id))
	if (!cat) return failure(404, '猫咪档案不存在或已被删除')
	const list = state.editHistories.filter((item) => item.catId === cat.id).sort(sortByTimeDesc('editedAt'))
	return delay(paginate(list, (params || {}).page, (params || {}).size, (item) => ({
		id: item.id, editor: userBrief(item.editorId), editedAt: item.editedAt,
		changedFields: item.changedFields, changeDetail: item.changeDetail
	})))
}

export function mockDeleteCat(id) {
	const state = loadState()
	const index = state.cats.findIndex((item) => item.id === Number(id))
	if (index < 0) return failure(404, '猫咪档案不存在或已被删除')
	if (state.cats[index].createdById !== currentSessionUserId) return failure(403, '只有档案创建者可以删除')
	const removed = state.cats.splice(index, 1)[0]
	state.feedings = state.feedings.filter((log) => log.catId !== removed.id)
	persist()
	return delay(null)
}

export function mockListMine(params) {
	const p = params || {}
	const state = loadState()
	const list = state.cats.filter((cat) => cat.createdById === currentSessionUserId).sort(sortByTimeDesc('updatedAt'))
	return delay(paginate(list, p.page, p.size, summary))
}

export function mockListSpots() {
	const state = loadState()
	return delay(SPOTS.map((spot) => spotView(spot, state)))
}

function rad(value) { return value * Math.PI / 180 }

function distanceMeters(a, b) {
	const earth = 6371000
	const deltaLat = rad(b.latitude - a.latitude)
	const deltaLng = rad(b.longitude - a.longitude)
	const s = Math.sin(deltaLat / 2) * Math.sin(deltaLat / 2) +
		Math.cos(rad(a.latitude)) * Math.cos(rad(b.latitude)) * Math.sin(deltaLng / 2) * Math.sin(deltaLng / 2)
	return Math.round(earth * 2 * Math.atan2(Math.sqrt(s), Math.sqrt(1 - s)))
}

export function mockNearby(params) {
	const p = params || {}
	const longitude = Number(p.longitude)
	const latitude = Number(p.latitude)
	if (!isFinite(longitude) || !isFinite(latitude)) return failure(400, '定位坐标无效，请重试')
	const state = loadState()
	const points = SPOTS.map((spot) => Object.assign(spotView(spot, state), {
		distanceMeters: distanceMeters({ longitude: longitude, latitude: latitude }, spot)
	})).sort((a, b) => a.distanceMeters - b.distanceMeters)
	const limit = Math.max(1, Math.min(10, Number(p.limit) || points.length))
	const nearest = points[0]
	return delay({ currentAddress: nearest.name + '附近', addressResolved: true, spots: points.slice(0, limit) })
}

export function mockSimulatedLocation() {
	return delay(Object.assign({}, MOCK_LOCATION, { simulated: true }))
}

function feedingPayload(body) {
	const p = body || {}
	const foodType = String(p.foodType || '').trim()
	if (!foodType) return { error: '请填写投喂的食物' }
	if (foodType.length > 30) return { error: '食物名称不能超过 30 个字' }
	if (String(p.note || '').length > 500) return { error: '投喂小记不能超过 500 个字' }
	const fedAt = String(p.fedAt || '').trim()
	if (!fedAt || !toDate(fedAt)) return { error: '请选择投喂时间' }
	const fedTime = toDate(fedAt).getTime()
	if (fedTime > Date.now() + 5 * 60 * 1000) return { error: '投喂时间不能晚于当前时间' }
	return { value: { catId: Number(p.catId || 0), foodType: foodType, note: String(p.note || '').trim(), photoPath: p.photoPath || '', fedAt: formatDateTime(fedAt) + ':00' } }
}

export function mockCreateFeeding(body) {
	const parsed = feedingPayload(body)
	if (parsed.error) return failure(400, parsed.error)
	const state = loadState()
	const cat = state.cats.find((item) => item.id === parsed.value.catId)
	if (!cat) return failure(404, '猫咪档案不存在或已被删除')
	if (cat.lifeStatus !== '在校') return failure(409, '该猫咪当前非在校状态，暂不能新增投喂')
	const now = nowText()
	const log = Object.assign({ id: state.feedingSeq++, userId: currentSessionUserId, createdAt: now }, parsed.value)
	state.feedings.push(log)
	persist()
	return delay(feedingView(log))
}

export function mockListFeeding(params) {
	const p = params || {}
	const state = loadState()
	let list = state.feedings.slice()
	if (p.catId !== undefined && p.catId !== null && p.catId !== '') list = list.filter((log) => log.catId === Number(p.catId))
	list.sort(sortByTimeDesc('fedAt'))
	return delay(paginate(list, p.page, p.size, feedingView))
}

export function mockListMineFeeding(params) {
	const p = params || {}
	const state = loadState()
	const list = state.feedings.filter((log) => log.userId === currentSessionUserId).sort(sortByTimeDesc('fedAt'))
	return delay(paginate(list, p.page, p.size, feedingView))
}

export function mockMineSummary() {
	const state = loadState()
	const mine = state.cats.filter((cat) => cat.createdById === currentSessionUserId).sort(sortByTimeDesc('updatedAt'))
	const feeds = state.feedings.filter((log) => log.userId === currentSessionUserId).sort(sortByTimeDesc('fedAt'))
	return delay({ catCount: mine.length, feedingCount: feeds.length, cats: mine.slice(0, 3).map(summary), feedings: feeds.slice(0, 3).map(feedingView) })
}

export function getFavorites() {
	try {
		const stored = uni.getStorageSync(FAVORITES_KEY)
		if (Array.isArray(stored)) return stored
	} catch (e) {}
	return [101, 104, 103, 105]
}

export function saveFavorites(ids) {
	const unique = []
	;(ids || []).forEach((id) => { if (unique.indexOf(Number(id)) < 0) unique.push(Number(id)) })
	try { uni.setStorageSync(FAVORITES_KEY, unique) } catch (e) {}
	return unique
}

export function getSearchHistory() {
	try {
		const stored = uni.getStorageSync(SEARCH_KEY)
		if (Array.isArray(stored)) return stored
	} catch (e) {}
	return []
}

export function pushSearchHistory(keyword) {
	const text = String(keyword || '').trim()
	if (!text) return getSearchHistory()
	const history = [text].concat(getSearchHistory().filter((item) => item !== text)).slice(0, 5)
	try { uni.setStorageSync(SEARCH_KEY, history) } catch (e) {}
	return history
}

export function clearLocalPrototype() {
	saveFavorites([])
	try { uni.removeStorageSync(SEARCH_KEY) } catch (e) {}
}

export function resetMockData() {
	memoryState = freshState()
	persist()
}

export { USERS, SPOTS, MOCK_DEMO_ACCOUNT, CAMPUS_CENTER }
