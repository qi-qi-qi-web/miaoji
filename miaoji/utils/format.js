import { BASE_URL, CAMPUS_RANGE, USE_MOCK } from './config.js'

function pad(value) {
	return value < 10 ? '0' + value : '' + value
}

/** 将接口时间（yyyy-MM-dd HH:mm:ss）安全解析为本地 Date。 */
export function toDate(value) {
	if (!value) return null
	if (value instanceof Date) return value
	if (typeof value === 'number') return new Date(value)
	const text = String(value).replace('T', ' ').replace(/-/g, '/')
	const date = new Date(text)
	return isNaN(date.getTime()) ? null : date
}

export function formatDateTime(value) {
	const date = toDate(value)
	if (!date) return ''
	return date.getFullYear() + '-' + pad(date.getMonth() + 1) + '-' + pad(date.getDate()) +
		' ' + pad(date.getHours()) + ':' + pad(date.getMinutes())
}

export function formatFeedTime(value) {
	const date = toDate(value)
	if (!date) return ''
	const now = new Date()
	const startToday = new Date(now.getFullYear(), now.getMonth(), now.getDate()).getTime()
	const startThat = new Date(date.getFullYear(), date.getMonth(), date.getDate()).getTime()
	const days = Math.round((startToday - startThat) / 86400000)
	const time = pad(date.getHours()) + ':' + pad(date.getMinutes())
	if (days === 0) return '今天 ' + time
	if (days === 1) return '昨天 ' + time
	if (date.getFullYear() === now.getFullYear()) {
		return (date.getMonth() + 1) + '月' + date.getDate() + '日 ' + time
	}
	return date.getFullYear() + '年' + (date.getMonth() + 1) + '月' + date.getDate() + '日 ' + time
}

export function nowText() {
	return formatDateTime(new Date()) + ':00'
}

/** 仅集中处理相对 /uploads 路径；绝对地址、本地临时图片原样返回。 */
export function resolveImageUrl(path) {
	if (!path) return ''
	if (USE_MOCK) return String(path).indexOf('mock://') === 0 ? '' : path
	if (/^(https?:|data:|file:|blob:|content:|\/?static\/)/.test(path)) return path
	return BASE_URL + (String(path).charAt(0) === '/' ? '' : '/') + path
}

export function formatDistance(meters) {
	const value = Number(meters)
	if (!isFinite(value) || value < 0) return ''
	if (value < 1000) return Math.round(value) + ' m'
	return (value / 1000).toFixed(1) + ' km'
}

export function formatCount(value) {
	const number = Number(value) || 0
	return number > 99 ? '99+' : String(number)
}

/** 原型没有真实照片时，用色系与表情作为可视化占位，原型说明中已声明。 */
export function catVisual(cat) {
	const source = cat || {}
	const coat = source.coatColor || ''
	let tone = source._tone || ''
	let emoji = source._emoji || ''
	if (!tone) {
		if (coat.indexOf('橘') >= 0 || coat.indexOf('橙') >= 0) tone = 'orange'
		else if (coat.indexOf('黑') >= 0) tone = 'slate'
		else if (coat.indexOf('三花') >= 0) tone = 'gold'
		else if (coat.indexOf('白') >= 0) tone = 'peach'
		else if (coat.indexOf('灰') >= 0) tone = 'mist'
		else tone = 'mint'
	}
	if (!emoji) {
		if (tone === 'slate') emoji = '🐈‍⬛'
		else if (tone === 'gold' || tone === 'peach') emoji = '🐱'
		else emoji = '🐈'
	}
	return { tone: tone, emoji: emoji }
}

export function catMeta(cat) {
	if (!cat) return ''
	return [cat.coatColor, cat.friendliness].filter(Boolean).join(' · ')
}

export function sanitizeText(value) {
	return value === null || value === undefined ? '' : String(value)
}

export function isCampusCoordinate(longitude, latitude) {
	const range = CAMPUS_RANGE
	const lng = Number(longitude)
	const lat = Number(latitude)
	return isFinite(lng) && isFinite(lat) &&
		lng >= range.minLongitude && lng <= range.maxLongitude &&
		lat >= range.minLatitude && lat <= range.maxLatitude
}
