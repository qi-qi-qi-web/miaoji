// 仅保存本机偏好（收藏与最近搜索），不参与账号或档案业务数据。
const FAVORITES_KEY = 'miaoji_favorites'
const SEARCH_KEY = 'miaoji_search_history'

function uniqueIds(ids) {
	const unique = []
	;(ids || []).forEach((id) => {
		const value = Number(id)
		if (Number.isFinite(value) && value > 0 && unique.indexOf(value) < 0) unique.push(value)
	})
	return unique
}

export function getFavoriteIds() {
	try {
		const stored = uni.getStorageSync(FAVORITES_KEY)
		if (Array.isArray(stored)) return uniqueIds(stored)
	} catch (e) {}
	return []
}

export function saveFavoriteIds(ids) {
	const unique = uniqueIds(ids)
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

export function clearLocalPreferences() {
	try { uni.removeStorageSync(FAVORITES_KEY) } catch (e) {}
	try { uni.removeStorageSync(SEARCH_KEY) } catch (e) {}
}
