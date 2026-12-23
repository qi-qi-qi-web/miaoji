<template>
	<view v-if="visible" class="sheet-root">
		<view class="sheet-mask" @click="onMask"></view>
		<view class="sheet-panel rise">
			<view class="sheet-handle"></view>
			<view class="sheet-head">
				<view class="flex-1">
					<text class="sheet-title">写一条投喂小记</text>
					<text class="sheet-subtitle">{{ catName ? '给 ' + catName + ' 记一笔今天的小观察' : '记录一次校园投喂' }}</text>
				</view>
				<view class="sheet-close" @click="onMask">×</view>
			</view>
			<scroll-view class="sheet-scroll" scroll-y>
				<view class="sheet-body">
					<view class="sheet-tip">
						<text>📝 小记只记录投喂与观察，不改动档案归属；仅在校猫咪可以新增投喂。</text>
					</view>
					<view class="form-block">
						<view class="field-label">投喂了什么<text class="required">*</text></view>
						<input class="field-input" v-model="foodType" maxlength="30" placeholder="例如：鸡肉罐头" placeholder-class="placeholder" />
						<view class="quick-row">
							<view v-for="item in quickFoods" :key="item" class="quick-chip" :class="{ picked: foodType === item }" @click="chooseFood(item)">{{ item }}</view>
						</view>
					</view>
					<view class="form-block">
						<view class="field-label">发生时间<text class="required">*</text></view>
						<view class="datetime-row">
							<picker class="datetime-picker" mode="date" :value="fedDate" @change="onDateChange">
								<view class="picker-box"><text>📅</text><text>{{ fedDate }}</text></view>
							</picker>
							<picker class="datetime-picker" mode="time" :value="fedTime" @change="onTimeChange">
								<view class="picker-box"><text>🕒</text><text>{{ fedTime }}</text></view>
							</picker>
						</view>
					</view>
					<view class="form-block">
						<view class="field-label">观察备注<text class="optional">选填</text></view>
						<textarea class="field-textarea note-area" v-model="note" maxlength="500" placeholder="吃得怎么样？有没有需要提醒同伴留意的情况？" placeholder-class="placeholder" />
						<text class="counter">{{ note.length }}/500</text>
					</view>
					<view class="form-block">
						<view class="field-label">留张照片<text class="optional">选填 1 张</text></view>
						<view v-if="photoPath" class="photo-preview">
							<image class="preview-img" :src="photoUrl" mode="aspectFill" />
							<view class="remove-photo" @click="removePhoto">×</view>
						</view>
						<view v-else class="photo-add" :class="{ disabled: uploading }" @click="choosePhoto">
							<text class="photo-plus">{{ uploading ? '…' : '＋' }}</text>
							<text class="photo-label">{{ uploading ? '正在处理照片…' : '添加一张照片' }}</text>
						</view>
						<text v-if="photoPath" class="photo-note">原型模式仅在本机预览，不会上传到真实服务器。</text>
					</view>
					<view v-if="errorMsg" class="form-error">⚠ {{ errorMsg }}</view>
				</view>
			</scroll-view>
			<view class="sheet-footer">
				<view class="btn btn-ghost footer-cancel" @click="onMask">先不记了</view>
				<view class="btn btn-primary footer-submit" :class="{ 'btn-disabled': !canSubmit }" @click="submit">
					{{ submitting ? '正在记下…' : '记下这次投喂' }}
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	import { createFeeding } from '../../api/feeding.js'
	import { resolveImageUrl } from '../../utils/format.js'
	import { uploadImage } from '../../utils/request.js'

	function pad(value) { return value < 10 ? '0' + value : '' + value }

	export default {
		name: 'feeding-sheet',
		emits: ['close', 'submitted'],
		props: {
			visible: { type: Boolean, default: false },
			catId: { type: [Number, String], default: 0 },
			catName: { type: String, default: '' }
		},
		data: function() {
			return {
				quickFoods: ['猫粮', '猫罐头', '鸡肉', '猫条'],
				foodType: '',
				note: '',
				photoPath: '',
				fedDate: '',
				fedTime: '',
				submitting: false,
				uploading: false,
				errorMsg: ''
			}
		},
		watch: {
			visible: function(value) { if (value) this.resetForm() },
			catId: function() { if (this.visible) this.resetForm() }
		},
		computed: {
			photoUrl: function() { return resolveImageUrl(this.photoPath) },
			canSubmit: function() { return !this.submitting && !this.uploading && !!this.foodType.trim() && !!this.fedDate && !!this.fedTime }
		},
		methods: {
			resetForm: function() {
				const now = new Date()
				this.foodType = ''
				this.note = ''
				this.photoPath = ''
				this.fedDate = now.getFullYear() + '-' + pad(now.getMonth() + 1) + '-' + pad(now.getDate())
				this.fedTime = pad(now.getHours()) + ':' + pad(now.getMinutes())
				this.submitting = false
				this.uploading = false
				this.errorMsg = ''
			},
			chooseFood: function(item) { this.foodType = item; this.errorMsg = '' },
			onDateChange: function(event) { this.fedDate = event.detail.value; this.errorMsg = '' },
			onTimeChange: function(event) { this.fedTime = event.detail.value; this.errorMsg = '' },
			onMask: function() { if (!this.submitting) this.$emit('close') },
			choosePhoto: function() {
				if (this.uploading) return
				uni.chooseImage({
					count: 1,
					sizeType: ['compressed'],
					sourceType: ['album', 'camera'],
					success: (res) => {
						const path = res.tempFilePaths && res.tempFilePaths[0]
						if (!path) return
						this.uploading = true
						this.errorMsg = ''
						uploadImage(path).then((data) => {
							this.photoPath = data.path
						}).catch((err) => {
							this.errorMsg = (err && err.message) || '照片没有选上，请重试'
						}).then(() => {
							this.uploading = false
						})
					}
				})
			},
			removePhoto: function() { this.photoPath = '' },
			submit: function() {
				if (this.submitting) return
				this.errorMsg = ''
				if (!this.foodType.trim()) { this.errorMsg = '请先填写或选择投喂的食物'; return }
				if (this.uploading) { this.errorMsg = '照片还在处理中，请稍等一下'; return }
				const when = new Date((this.fedDate + ' ' + this.fedTime + ':00').replace(/-/g, '/'))
				if (isNaN(when.getTime())) { this.errorMsg = '请选择有效的发生时间'; return }
				if (when.getTime() > Date.now() + 5 * 60 * 1000) { this.errorMsg = '投喂时间不能晚于当前时间'; return }
				this.submitting = true
				createFeeding({
					catId: Number(this.catId),
					foodType: this.foodType.trim(),
					note: this.note.trim(),
					photoPath: this.photoPath || null,
					fedAt: this.fedDate + ' ' + this.fedTime + ':00'
				}).then((log) => {
					this.submitting = false
					this.$emit('submitted', log)
				}).catch((err) => {
					this.submitting = false
					this.errorMsg = (err && err.message) || '这次没有记下来，请稍后再试'
				})
			}
		}
	}
</script>

<style scoped>
	.sheet-root { position: fixed; left: 0; right: 0; top: 0; bottom: 0; z-index: 120; display: flex; flex-direction: column; justify-content: flex-end; }
	.sheet-mask { position: absolute; left: 0; right: 0; top: 0; bottom: 0; background: rgba(44, 32, 22, 0.48); }
	.sheet-panel {
		position: relative;
		z-index: 1;
		width: 100%;
		max-height: 89vh;
		display: flex;
		flex-direction: column;
		background: #fffdf9;
		border-radius: 44rpx 44rpx 0 0;
		box-shadow: 0 -18rpx 46rpx rgba(72, 49, 29, 0.16);
	}
	.sheet-handle { width: 76rpx; height: 8rpx; border-radius: 999rpx; background: #e4d8cb; margin: 18rpx auto 4rpx; flex-shrink: 0; }
	.sheet-head { display: flex; align-items: center; padding: 14rpx 34rpx 16rpx; flex-shrink: 0; }
	.sheet-title { display: block; font-size: 38rpx; line-height: 1.35; font-weight: 800; color: #2c2723; }
	.sheet-subtitle { display: block; margin-top: 4rpx; font-size: 23rpx; color: #92867a; }
	.sheet-close { width: 60rpx; height: 60rpx; border-radius: 50%; background: #f4ede3; color: #776b61; display: flex; align-items: center; justify-content: center; font-size: 44rpx; line-height: 1; }
	.sheet-scroll { flex: 1; min-height: 0; max-height: calc(89vh - 300rpx); }
	.sheet-body { padding: 6rpx 34rpx 24rpx; }
	.sheet-tip { padding: 18rpx 22rpx; border-radius: 22rpx; background: #edf6f2; color: #4f786f; font-size: 23rpx; line-height: 1.65; margin-bottom: 26rpx; }
	.form-block { margin-bottom: 26rpx; position: relative; }
	.quick-row { display: flex; flex-wrap: wrap; gap: 12rpx; margin-top: 16rpx; }
	.quick-chip { padding: 9rpx 22rpx; border-radius: 999rpx; border: 2rpx solid #eadccb; background: #fffaf5; color: #76685b; font-size: 23rpx; }
	.quick-chip.picked { border-color: #f1a182; background: #fff0e9; color: #c05b37; font-weight: 700; }
	.datetime-row { display: flex; gap: 16rpx; }
	.datetime-picker { flex: 1; min-width: 0; }
	.picker-box { height: 86rpx; padding: 0 22rpx; border: 2rpx solid #e8dccb; border-radius: 24rpx; background: #fffdf9; display: flex; align-items: center; gap: 10rpx; color: #4d433b; font-size: 27rpx; }
	.optional { margin-left: 12rpx; font-size: 21rpx; font-weight: 400; color: #9b8f84; }
	.note-area { height: 160rpx; min-height: 160rpx; }
	.counter { display: block; margin-top: 6rpx; text-align: right; color: #aa9d90; font-size: 21rpx; }
	.photo-add { width: 206rpx; height: 176rpx; border: 2rpx dashed #dccbb9; border-radius: 26rpx; background: #fffaf4; display: flex; flex-direction: column; align-items: center; justify-content: center; color: #a09387; }
	.photo-add.disabled { opacity: 0.6; }
	.photo-plus { font-size: 49rpx; line-height: 1.1; color: #c99270; }
	.photo-label { margin-top: 8rpx; font-size: 22rpx; }
	.photo-preview { position: relative; width: 206rpx; height: 176rpx; border-radius: 26rpx; overflow: hidden; }
	.preview-img { width: 100%; height: 100%; display: block; }
	.remove-photo { position: absolute; top: 8rpx; right: 8rpx; width: 42rpx; height: 42rpx; border-radius: 50%; background: rgba(44, 39, 35, 0.72); color: #fff; display: flex; align-items: center; justify-content: center; font-size: 32rpx; line-height: 1; }
	.photo-note { display: block; margin-top: 10rpx; color: #978b80; font-size: 21rpx; }
	.form-error { padding: 18rpx 22rpx; border-radius: 20rpx; background: #ffeae4; color: #b84a3e; font-size: 24rpx; line-height: 1.55; }
	.sheet-footer { display: flex; gap: 18rpx; padding: 18rpx 34rpx calc(24rpx + env(safe-area-inset-bottom)); border-top: 2rpx solid #f1e7db; background: #fffdf9; flex-shrink: 0; }
	.footer-cancel { width: 200rpx; padding: 0 18rpx; }
	.footer-submit { flex: 1; }
</style>
