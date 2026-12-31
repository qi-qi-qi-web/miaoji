<template>
	<view class="page safe-top edit-page">
		<view class="edit-nav">
			<view class="nav-back" @click="goBack">‹</view>
			<view class="nav-center">
				<text class="nav-title">{{ isEdit ? '编辑猫咪档案' : '新建猫咪档案' }}</text>
			</view>
		</view>

		<view v-if="state === 'loading'" class="state-wrap card">
			<state-view state="loading" loading-title="加载中…" />
		</view>
		<view v-else-if="state === 'error'" class="state-wrap card">
			<state-view state="error" :error-text="loadError" @retry="initPage" />
		</view>

		<form v-else-if="state === 'ready'" @submit="onSubmit">
			<view v-if="isEdit" class="collab-note card"><text class="collab-icon">✎</text><text>所有登录同学都可以编辑这份档案；保存后会记录编辑者、时间和字段变化。</text></view>
			<!-- 封面与相册 -->
			<view class="cover-card card">
				<view class="cover-preview" :class="'tone-' + visual.tone">
					<image v-if="hasRealPath(form.coverPath)" class="cover-image" :src="imageUrl(form.coverPath)" mode="aspectFill" />
					<text v-else class="cover-emoji">{{ visual.emoji }}</text>
					<view class="cover-change" @click="chooseCover">
						<text>{{ uploadingCover ? '处理中…' : '更换封面 · JPG/PNG/WebP ≤ 5 MB' }}</text>
					</view>
					<view v-if="!form.coverPath" class="cover-required">请选择一张封面 *</view>
				</view>
				<text v-if="errors.coverPath" class="field-error block-error">{{ errors.coverPath }}</text>

				<view class="album-edit-row">
					<view class="album-edit-scroll">
						<view class="album-edit-track">
							<view v-for="(path, index) in form.photoPaths" :key="path + index" class="edit-photo">
								<view class="edit-photo-thumb" :class="'tone-' + visual.tone">
									<image v-if="hasRealPath(path)" class="edit-photo-image" :src="imageUrl(path)" mode="aspectFill" />
									<text v-else class="edit-photo-emoji">{{ visual.emoji }}</text>
									<view class="photo-remove" @click="removePhoto(index)">×</view>
								</view>
								<view class="photo-tools">
									<text @click="movePhoto(index, -1)">←</text>
									<text class="cover-set" :class="{ current: form.coverPath === path }" @click="setCoverFromPhoto(path)">{{ form.coverPath === path ? '封面' : '设封面' }}</text>
									<text @click="movePhoto(index, 1)">→</text>
								</view>
							</view>
							<view v-if="form.photoPaths.length < 20" class="edit-photo">
								<view class="edit-photo-add" @click="choosePhotos"><text>{{ uploadingPhotos ? '…' : '＋' }}</text></view>
								<text class="edit-photo-hint">{{ uploadingPhotos ? '处理中…' : '添加相册' }}</text>
							</view>
						</view>
					</view>
					<view class="album-explainer">
						<text class="album-limit">{{ form.photoPaths.length }}/20 张</text>
					</view>
				</view>
			</view>

			<!-- 基本档案 -->
			<view class="form-card card">
				<view class="card-head">
					<text class="head-accent">▎</text>
					<text class="head-title">基本档案</text>
				</view>

				<view class="form-group">
					<text class="field-label">名字<text class="required">*</text></text>
					<input class="field-input" v-model="form.name" maxlength="30" placeholder="例如：橘子" placeholder-class="placeholder" />
					<text v-if="errors.name" class="field-error">{{ errors.name }}</text>
				</view>

				<view class="two-col">
					<view class="form-group">
						<text class="field-label">性别<text class="required">*</text></text>
						<view class="segment">
							<view v-for="item in genders" :key="item" class="segment-item" :class="{ active: form.gender === item }" @click="form.gender = item">{{ item }}</view>
						</view>
					</view>
					<view class="form-group">
						<text class="field-label">毛色<text class="required">*</text></text>
						<input class="field-input" v-model="form.coatColor" maxlength="50" placeholder="如：橘白、三花" placeholder-class="placeholder" />
					</view>
				</view>
				<text v-if="errors.coatColor" class="field-error">{{ errors.coatColor }}</text>

				<view class="two-col">
					<view class="form-group">
						<text class="field-label">在校状态<text class="required">*</text></text>
						<picker mode="selector" :range="lifeOptions" :value="indexOf(lifeOptions, form.lifeStatus)" @change="onLifeChange">
							<view class="picker-field"><text>{{ form.lifeStatus }}</text><text class="picker-arrow">⌄</text></view>
						</picker>
					</view>
					<view class="form-group">
						<text class="field-label">健康状况<text class="required">*</text></text>
						<picker mode="selector" :range="healthOptions" :value="indexOf(healthOptions, form.healthStatus)" @change="onHealthChange">
							<view class="picker-field"><text>{{ form.healthStatus }}</text><text class="picker-arrow">⌄</text></view>
						</picker>
					</view>
				</view>

				<view class="form-group">
					<text class="field-label">是否绝育<text class="required">*</text></text>
					<view class="segment">
						<view class="segment-item half" :class="{ active: form.sterilized === 1 }" @click="form.sterilized = 1">已绝育</view>
						<view class="segment-item half" :class="{ active: form.sterilized === 0 }" @click="form.sterilized = 0">未绝育</view>
					</view>
					<text v-if="errors.sterilized" class="field-error">{{ errors.sterilized }}</text>
				</view>

				<view class="form-group">
					<text class="field-label">亲人性<text class="required">*</text></text>
					<picker mode="selector" :range="friendlinessOptions" :value="indexOf(friendlinessOptions, form.friendliness)" @change="onFriendlinessChange">
						<view class="picker-field"><text>{{ form.friendliness }}</text><text class="picker-arrow">⌄</text></view>
					</picker>
				</view>

				<view class="form-group">
					<text class="field-label">性格关键词<text class="optional">选填</text></text>
					<input class="field-input" v-model="form.personality" maxlength="255" placeholder="例如：贪吃、慢热、爱贴贴" placeholder-class="placeholder" />
				</view>

				<view class="form-group">
					<text class="field-label">关系备注<text class="optional">选填</text></text>
					<input class="field-input" v-model="form.relationshipNote" maxlength="500" placeholder="例如：常驻图书馆南门，和奶盖是好饭搭子" placeholder-class="placeholder" />
				</view>

				<view class="form-group">
					<text class="field-label">它的故事<text class="optional">选填</text></text>
					<textarea class="field-textarea story-area" v-model="form.story" maxlength="5000" placeholder="第一次遇见它是什么时候？有哪些习惯、趣事或需要同伴留意的情况？" placeholder-class="placeholder" />
					<text class="counter">{{ form.story.length }}/5000</text>
				</view>
			</view>

			<!-- 去向 -->
			<view class="form-card card">
				<view class="card-head">
					<text class="head-accent">▎</text>
					<text class="head-title">去哪儿遇见它</text>
					<view class="point-chip">公开观猫点</view>
				</view>
				<view class="form-group">
					<text class="field-label">在地图上展示的位置</text>
					<picker mode="selector" :range="spotOptions" range-key="name" :value="spotIndex" @change="onSpotChange">
						<view class="picker-field"><text>{{ selectedSpotName }}</text><text class="picker-arrow">⌄</text></view>
					</picker>
				</view>
			</view>

			<view v-if="errorMsg" class="submit-error">⚠ {{ errorMsg }}</view>
			<view class="action-row">
				<view class="btn btn-primary save-btn" :class="{ 'btn-disabled': submitting }" @click="onSubmit"><text>{{ submitting ? '保存中…' : (isEdit ? '保存修改' : '创建档案') }}</text></view>
				<view v-if="isEdit && isOwner" class="btn btn-danger-soft delete-btn" :class="{ 'btn-disabled': deleting }" @click="confirmDelete"><text>{{ deleting ? '删除中…' : '删除档案' }}</text></view>
			</view>
		</form>
	</view>
</template>

<script>
	import { getCat, createCat, updateCat, deleteCat } from '../../api/cats.js'
	import { listSpots, uploadCatImage } from '../../api/spots.js'
	import { getToken, getStoredUser } from '../../utils/request.js'
	import { resolveImageUrl, catVisual } from '../../utils/format.js'
	import { getFavoriteIds, saveFavoriteIds } from '../../utils/local-state.js'

	function emptyForm() {
		return {
			name: '', gender: '未知', coatColor: '', personality: '',
			friendliness: '未知', healthStatus: '未知', sterilized: 0,
			lifeStatus: '在校', relationshipNote: '', story: '',
			coverPath: '', spotId: null, photoPaths: []
		}
	}

	export default {
		data: function() {
			return {
				editId: 0,
				user: {},
				state: 'loading',
				loadError: '',
				spots: [],
				form: emptyForm(),
				errors: {},
				errorMsg: '',
				submitting: false,
				deleting: false,
				ownerId: 0,
				uploadingCover: false,
				uploadingPhotos: false,
				genders: ['公', '母', '未知'],
				lifeOptions: ['在校', '毕业', '休学', '喵星'],
				healthOptions: ['健康', '需观察', '治疗中', '未知'],
				friendlinessOptions: ['亲人', '可接近', '警惕', '怕人', '未知']
			}
		},
		computed: {
			isEdit: function() { return !!this.editId },
			isOwner: function() { return !!(this.user && this.user.id && this.ownerId === this.user.id) },
			visual: function() { return catVisual({ coatColor: this.form.coatColor || '橘白' }) },
			spotOptions: function() {
				return [{ id: null, name: '不在地图展示' }].concat(this.spots)
			},
			spotIndex: function() {
				if (!this.form.spotId) return 0
				const index = this.spots.findIndex((spot) => Number(spot.id) === Number(this.form.spotId))
				return index >= 0 ? index + 1 : 0
			},
			selectedSpotName: function() {
				if (!this.form.spotId) return '不在地图展示'
				const spot = this.spots.find((item) => Number(item.id) === Number(this.form.spotId))
				return spot ? spot.name : '不在地图展示'
			}
		},
		onLoad: function(options) {
			this.editId = Number(options && options.id) || 0
			if (!getToken()) { uni.reLaunch({ url: '/pages/login/login' }); return }
			this.user = getStoredUser() || {}
			this.initPage()
		},
		methods: {
			indexOf: function(list, value) {
				const index = list.indexOf(value)
				return index >= 0 ? index : 0
			},
			hasRealPath: function(path) { return !!resolveImageUrl(path) },
			imageUrl: function(path) { return resolveImageUrl(path) },
			initPage: function() {
				this.state = 'loading'
				this.loadError = ''
				Promise.all([listSpots(), this.editId ? getCat(this.editId) : Promise.resolve(null)]).then((result) => {
					this.spots = result[0] || []
					const cat = result[1]
					if (this.editId) {
						if (!cat) throw { message: '档案不存在或已删除' }
						this.ownerId = cat.createdBy ? cat.createdBy.id : 0
						this.fillForm(cat)
					} else {
						this.form = emptyForm()
					}
					this.state = 'ready'
				}).catch((err) => {
					this.loadError = (err && err.message) || '加载失败，请稍后重试'
					this.state = 'error'
				})
			},
			fillForm: function(cat) {
				const photos = (cat.photos || []).slice().sort((a, b) => a.sortOrder - b.sortOrder).map((photo) => photo.path).filter((path) => !!path)
				this.form = {
					name: cat.name || '',
					gender: cat.gender || '未知',
					coatColor: cat.coatColor || '',
					personality: cat.personality || '',
					friendliness: cat.friendliness || '未知',
					healthStatus: cat.healthStatus || '未知',
					sterilized: Number(cat.sterilized) === 1 ? 1 : 0,
					lifeStatus: cat.lifeStatus || '在校',
					relationshipNote: cat.relationshipNote || '',
					story: cat.story || '',
					coverPath: cat.coverPath || '',
					spotId: cat.spot ? cat.spot.id : null,
					photoPaths: photos
				}
				this.errors = {}
				this.errorMsg = ''
			},
			goBack: function() {
				if (getCurrentPages().length > 1) uni.navigateBack({ delta: 1 })
				else uni.reLaunch({ url: '/pages/index/index' })
			},
			onLifeChange: function(event) { this.form.lifeStatus = this.lifeOptions[Number(event.detail.value)] || '在校' },
			onHealthChange: function(event) { this.form.healthStatus = this.healthOptions[Number(event.detail.value)] || '未知' },
			onFriendlinessChange: function(event) { this.form.friendliness = this.friendlinessOptions[Number(event.detail.value)] || '未知' },
			onSpotChange: function(event) {
				const index = Number(event.detail.value) || 0
				this.form.spotId = index === 0 ? null : this.spots[index - 1].id
			},
			pickImages: function(count) {
				return new Promise((resolve, reject) => {
					uni.chooseImage({
						count: count,
						sizeType: ['compressed'],
						sourceType: ['album', 'camera'],
						success: (res) => resolve((res && res.tempFilePaths) || []),
						fail: reject
					})
				})
			},
			chooseCover: function() {
				if (this.uploadingCover) return
				this.errors = Object.assign({}, this.errors, { coverPath: '' })
				this.pickImages(1).then((paths) => {
					if (!paths.length) return
					this.uploadingCover = true
					return uploadCatImage(paths[0]).then((data) => {
						this.form.coverPath = (data && data.path) || ''
					}).finally(() => { this.uploadingCover = false })
				}).catch((err) => {
					if (err && err.message === '用户取消') return
					uni.showToast({ title: (err && err.message) || '封面选择失败', icon: 'none' })
				})
			},
			choosePhotos: function() {
				if (this.uploadingPhotos) return
				const remain = 20 - this.form.photoPaths.length
				if (remain <= 0) { uni.showToast({ title: '相册最多 20 张', icon: 'none' }); return }
				this.pickImages(Math.min(9, remain)).then((paths) => {
					if (!paths.length) return
					this.uploadingPhotos = true
					const results = []
					const uploadNext = (index) => {
						if (index >= paths.length || results.length >= remain) {
							this.form.photoPaths = this.form.photoPaths.concat(results.filter(Boolean))
							return Promise.resolve()
						}
						return uploadCatImage(paths[index]).then((data) => {
							if (data && data.path) results.push(data.path)
							return uploadNext(index + 1)
						})
					}
					return uploadNext(0).then(() => {
						uni.showToast({ title: '已添加 ' + results.length + ' 张', icon: 'none' })
					}).finally(() => { this.uploadingPhotos = false })
				}).catch((err) => {
					this.uploadingPhotos = false
					uni.showToast({ title: (err && err.message) || '添加失败，请重试', icon: 'none' })
				})
			},
			removePhoto: function(index) {
				const removed = this.form.photoPaths[index]
				this.form.photoPaths = this.form.photoPaths.filter((item, i) => i !== index)
				if (removed && this.form.coverPath === removed) {
					this.form.coverPath = this.form.photoPaths.length ? this.form.photoPaths[0] : ''
				}
			},
			movePhoto: function(index, delta) {
				const target = index + delta
				if (target < 0 || target >= this.form.photoPaths.length) return
				const list = this.form.photoPaths.slice()
				const temp = list[index]
				list[index] = list[target]
				list[target] = temp
				this.form.photoPaths = list
			},
			setCoverFromPhoto: function(path) {
				this.form.coverPath = path
				this.errors = Object.assign({}, this.errors, { coverPath: '' })
			},
			validateForm: function() {
				const errors = {}
				const f = this.form
				if (!String(f.name || '').trim()) errors.name = '请填写名字'
				else if (String(f.name).trim().length > 30) errors.name = '名字不超过 30 字'
				if (!String(f.coatColor || '').trim()) errors.coatColor = '请填写毛色'
				else if (String(f.coatColor).trim().length > 50) errors.coatColor = '毛色不超过 50 字'
				if (f.sterilized !== 0 && f.sterilized !== 1) errors.sterilized = '请选择是否绝育'
				if (!f.coverPath) errors.coverPath = '请选择封面'
				if (f.photoPaths.length > 20) errors.photos = '相册最多 20 张'
				if (String(f.personality || '').length > 255) errors.personality = '性格关键词不超过 255 字'
				if (String(f.relationshipNote || '').length > 500) errors.relationshipNote = '关系备注不超过 500 字'
				if (String(f.story || '').length > 5000) errors.story = '故事不超过 5000 字'
				this.errors = errors
				const keys = Object.keys(errors)
				return keys.length ? errors[keys[0]] : ''
			},
			buildPayload: function() {
				return {
					name: String(this.form.name || '').trim(),
					gender: this.form.gender,
					coatColor: String(this.form.coatColor || '').trim(),
					personality: String(this.form.personality || '').trim(),
					friendliness: this.form.friendliness,
					healthStatus: this.form.healthStatus,
					sterilized: this.form.sterilized,
					lifeStatus: this.form.lifeStatus,
					relationshipNote: String(this.form.relationshipNote || '').trim(),
					story: String(this.form.story || '').trim(),
					coverPath: this.form.coverPath,
					spotId: this.form.spotId,
					photoPaths: this.form.photoPaths.slice()
				}
			},
			onSubmit: function() {
				if (this.submitting) return
				this.errorMsg = ''
				const message = this.validateForm()
				if (message) {
					this.errorMsg = message
					uni.showToast({ title: message, icon: 'none', duration: 2100 })
					return
				}
				this.submitting = true
				const payload = this.buildPayload()
				const action = this.isEdit ? updateCat(this.editId, payload) : createCat(payload)
				action.then((saved) => {
					uni.showToast({ title: this.isEdit ? '已保存，修改已留痕' : '已创建', icon: 'none' })
					if (this.isEdit) {
						if (getCurrentPages().length > 1) uni.navigateBack({ delta: 1 })
						else uni.redirectTo({ url: '/pages/cat/detail?id=' + this.editId })
					} else {
						uni.redirectTo({ url: '/pages/cat/detail?id=' + saved.id })
					}
				}).catch((err) => {
					this.errorMsg = (err && err.message) || '保存失败'
					uni.showToast({ title: this.errorMsg, icon: 'none', duration: 2300 })
				}).finally(() => { this.submitting = false })
			},
			confirmDelete: function() {
				if (this.deleting || !this.isEdit || !this.isOwner) return
				uni.showModal({
					title: '删除这份档案？',
					content: '相册与全部投喂记录将一并删除，且不可恢复。',
					confirmText: '确认删除',
					confirmColor: '#d85745',
					cancelText: '取消',
					success: (res) => { if (res.confirm) this.doDelete() }
				})
			},
			doDelete: function() {
				this.deleting = true
				this.errorMsg = ''
				deleteCat(this.editId).then(() => {
					saveFavoriteIds(getFavoriteIds().filter((id) => Number(id) !== Number(this.editId)))
					uni.showToast({ title: '已删除', icon: 'none' })
					uni.reLaunch({ url: '/pages/index/index' })
				}).catch((err) => {
					this.errorMsg = (err && err.message) || '删除失败'
					uni.showToast({ title: this.errorMsg, icon: 'none' })
				}).finally(() => { this.deleting = false })
			}
		}
	}
</script>

<style scoped>
	.edit-page { padding-bottom: calc(44rpx + env(safe-area-inset-bottom)); background: linear-gradient(180deg, #fffaf3 0%, #fbf7f1 420rpx); }
	.edit-nav { display: flex; align-items: center; min-height: 102rpx; padding: 10rpx 28rpx 4rpx; }
	.nav-back { width: 72rpx; height: 72rpx; flex-shrink: 0; border-radius: 50%; background: #fffaf4; border: 2rpx solid #efe1d2; display: flex; align-items: center; justify-content: center; color: #54483f; font-size: 57rpx; line-height: 1; padding-bottom: 6rpx; }
	.nav-center { flex: 1; min-width: 0; padding: 0 16rpx; }
	.nav-title { display: block; font-size: 37rpx; font-weight: 800; color: #2c2723; line-height: 1.3; }
	.state-wrap { margin: 24rpx 34rpx; border-radius: 34rpx; overflow: hidden; }
	.collab-note { margin: 4rpx 34rpx 22rpx; padding: 20rpx 24rpx; display: flex; align-items: flex-start; gap: 12rpx; border-radius: 26rpx; background: #edf6f2; color: #3d7568; font-size: 23rpx; line-height: 1.65; box-shadow: none; }
	.collab-icon { color: #329782; font-weight: 800; }
	.cover-card { margin: 0 34rpx 24rpx; padding: 0; overflow: hidden; border-radius: 36rpx; }
	.cover-preview { position: relative; height: 360rpx; display: flex; align-items: center; justify-content: center; overflow: hidden; }
	.cover-preview::before { content: ''; position: absolute; width: 360rpx; height: 360rpx; border-radius: 50%; right: -100rpx; top: -180rpx; background: rgba(255, 255, 255, 0.24); }
	.cover-image { width: 100%; height: 100%; display: block; }
	.cover-emoji { font-size: 200rpx; line-height: 1; transform: translateY(-8rpx); }
	.cover-change { position: absolute; left: 28rpx; right: 28rpx; bottom: 22rpx; height: 68rpx; border-radius: 999rpx; background: rgba(59, 43, 33, 0.68); color: #fff9ef; font-size: 23rpx; font-weight: 700; display: flex; align-items: center; justify-content: center; }
	.cover-required { position: absolute; top: 20rpx; left: 22rpx; padding: 7rpx 16rpx; border-radius: 999rpx; background: #fff1ed; color: #c54d3c; font-size: 21rpx; font-weight: 700; }
	.block-error { padding: 12rpx 24rpx 0; }
	.album-edit-row { padding: 22rpx 22rpx 24rpx; }
	.album-edit-scroll { width: 100%; white-space: nowrap; overflow-x: auto; -webkit-overflow-scrolling: touch; }
	.album-edit-track { display: inline-flex; align-items: flex-start; gap: 16rpx; padding-right: 6rpx; }
	.edit-photo { width: 176rpx; flex-shrink: 0; }
	.edit-photo-thumb { position: relative; width: 176rpx; height: 176rpx; border-radius: 24rpx; overflow: hidden; display: flex; align-items: center; justify-content: center; }
	.edit-photo-image { width: 100%; height: 100%; display: block; }
	.edit-photo-emoji { font-size: 98rpx; line-height: 1; }
	.photo-remove { position: absolute; top: 6rpx; right: 6rpx; width: 40rpx; height: 40rpx; border-radius: 50%; background: rgba(61, 42, 31, 0.72); color: #fff; font-size: 34rpx; line-height: 36rpx; text-align: center; }
	.photo-tools { display: flex; align-items: center; justify-content: space-between; margin-top: 8rpx; color: #ab907a; font-size: 22rpx; font-weight: 700; }
	.photo-tools text { padding: 3rpx 4rpx; }
	.photo-tools .cover-set { font-size: 19rpx; color: #a1795e; font-weight: 600; }
	.photo-tools .cover-set.current { color: #e05f44; }
	.edit-photo-add { width: 176rpx; height: 176rpx; border-radius: 24rpx; border: 2rpx dashed #dcc8b6; background: #fffaf4; display: flex; align-items: center; justify-content: center; color: #cf8d6b; font-size: 65rpx; line-height: 1; }
	.edit-photo-hint { display: block; text-align: center; margin-top: 10rpx; color: #a89888; font-size: 21rpx; }
	.album-explainer { margin-top: 20rpx; display: flex; justify-content: flex-end; }
	.album-limit { flex-shrink: 0; color: #b49d87; margin-top: 2rpx; }
	.form-card { margin: 0 34rpx 24rpx; padding: 28rpx 28rpx 30rpx; box-shadow: 0 8rpx 26rpx rgba(111, 75, 45, 0.055); }
	.card-head { display: flex; align-items: center; margin-bottom: 24rpx; }
	.head-accent { color: #e76044; font-size: 34rpx; line-height: 1; margin-right: 5rpx; }
	.head-title { font-size: 32rpx; font-weight: 800; color: #332b26; }
	.point-chip { margin-left: auto; padding: 6rpx 17rpx; border-radius: 999rpx; background: #dff2e9; color: #3a8e73; font-size: 21rpx; font-weight: 700; }
	.form-group { margin-bottom: 23rpx; }
	.field-label { display: block; margin-bottom: 10rpx; font-size: 24rpx; font-weight: 700; color: #55473d; }
	.required { color: #e24c46; margin-left: 4rpx; }
	.optional { margin-left: 10rpx; color: #a69787; font-size: 20rpx; font-weight: 400; }
	.segment { display: flex; align-items: center; padding: 6rpx; border-radius: 22rpx; background: #f3ece3; }
	.segment-item { flex: 1; min-width: 0; height: 60rpx; border-radius: 18rpx; display: flex; align-items: center; justify-content: center; font-size: 24rpx; color: #847568; font-weight: 600; }
	.segment-item.half { flex: 1; }
	.segment-item.active { background: #fffdf9; color: #322a25; font-weight: 800; box-shadow: 0 3rpx 10rpx rgba(92, 65, 40, 0.11); }
	.two-col { display: flex; gap: 18rpx; }
	.two-col > .form-group { flex: 1; min-width: 0; }
	.picker-field { height: 78rpx; padding: 0 22rpx; border: 2rpx solid #eae0d5; border-radius: 21rpx; background: #fffdf9; display: flex; align-items: center; justify-content: space-between; font-size: 26rpx; color: #40362e; }
	.picker-arrow { color: #b6a390; font-size: 31rpx; line-height: 1; margin-top: -8rpx; }
	.field-error { display: block; margin-top: 7rpx; color: #c65847; font-size: 21rpx; line-height: 1.5; }
	.counter { display: block; text-align: right; margin-top: 5rpx; color: #b0a090; font-size: 20rpx; }
	.story-area { min-height: 230rpx; }
	.submit-error { margin: 0 34rpx 20rpx; padding: 15rpx 18rpx; border-radius: 18rpx; background: #fff0eb; color: #b85444; font-size: 23rpx; line-height: 1.6; }
	.action-row { display: flex; align-items: center; gap: 18rpx; margin: 4rpx 34rpx 0; }
	.save-btn { flex: 1; min-height: 92rpx; padding: 0 18rpx; font-size: 29rpx; border-radius: 29rpx; }
	.delete-btn { min-height: 92rpx; padding: 0 28rpx; border-radius: 29rpx; background: #fff8f3; color: #d85845; border: 2rpx solid #efc8bc; font-size: 27rpx; }
</style>
