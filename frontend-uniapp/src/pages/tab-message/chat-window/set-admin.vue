<template>
	<view>
		<van-nav-bar placeholder left-arrow :fixed="true" title="设置管理员" @click-left="onClickLeft">
			<template #right>
				<text class="confirm-btn" @click="handleSetAdmin">完成</text>
			</template>
		</van-nav-bar>

		<!-- 搜索框 -->
		<view class="search-bar">
			<van-search
				:value="searchKeyword"
				placeholder="搜索成员昵称"
				@change="onSearchChange"
				@search="onSearch"
				@clear="onClearSearch"
			/>
		</view>

		<!-- 已选择成员 -->
		<view class="selected-section" v-if="selectedMember">
			<view class="section-title">已选择</view>
			<view class="selected-item">
				<van-image
					v-if="selectedMember.avatar"
					round
					width="48"
					height="48"
					:src="selectedMember.avatar"
					@click="removeSelected"
				/>
				<view v-else class="selected-avatar-placeholder" @click="removeSelected">
					{{ selectedMember.nickName?.charAt(0) || '?' }}
				</view>
				<text class="selected-nickname">{{ selectedMember.nickName }}</text>
				<view class="remove-icon" @click="removeSelected">×</view>
			</view>
		</view>

		<!-- 成员列表 -->
		<view class="member-section">
			<view class="section-title">群成员</view>
			<van-empty v-if="filteredMembers.length === 0" description="暂无成员或搜索结果为空" />
			<view class="member-list">
				<view class="member-item" v-for="member in filteredMembers" :key="member.userId" :class="{ 'member-disabled': member.role === 'admin' || member.role === 'owner' }">
					<view class="member-info" @click="selectMember(member)">
						<van-image
							v-if="member.avatar"
							round
							width="48"
							height="48"
							:src="member.avatar"
						/>
						<view v-else class="member-avatar-placeholder">
							{{ member.nickName?.charAt(0) || '?' }}
						</view>
						<view class="member-details">
							<text class="member-nickname">{{ member.nickName }}</text>
							<text class="member-role" v-if="member.role === 'owner'">群主</text>
							<text class="member-role" v-else-if="member.role === 'admin'">管理员</text>
						</view>
					</view>
					<van-radio
						:name="member.userId"
						:checked="selectedMember?.userId === member.userId"
						@change="() => selectMember(member)"
						custom-class="member-radio"
					/>
				</view>
			</view>
		</view>

		<!-- 加载中 -->
		<van-loading v-if="loading" class="loading" />
	</view>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { showConfirmDialog } from 'vant'
import { setGroupAdmin, groupInfo } from '@/api/messages'

// ========== 页面参数 ==========
const groupId = ref('')
const groupName = ref('')

onLoad((options: any) => {
	groupId.value = options.groupId || ''
	groupName.value = options.groupName ? decodeURIComponent(options.groupName) : ''
})

// ========== 成员列表 ==========
interface Member {
	userId: number
	nickName: string
	avatar: string
	role?: 'owner' | 'admin' | 'member'
}

const members = ref<Member[]>([])
const loading = ref(false)

const fetchMembers = async () => {
	loading.value = true
	try {
		const res = await groupInfo(groupId.value)
		const list: any[] = res.data?.members || res.data?.items || res.data?.list || []
		members.value = list.map((item: any) => ({
			userId: item.userId || item.id,
			nickName: item.nickName || item.nickname || item.name,
			avatar: item.avatar || item.avatarUrl,
			role: item.role
		}))
	} catch (e) {
		console.error('获取群成员列表失败', e)
		uni.showToast({ title: '获取群成员列表失败', icon: 'none' })
	} finally {
		loading.value = false
	}
}

// ========== 搜索功能 ==========
const searchKeyword = ref('')

const onSearchChange = (e: any) => {
	searchKeyword.value = e.detail
}

const onSearch = () => {
	// 搜索逻辑已通过 computed 实现
}

const onClearSearch = () => {
	searchKeyword.value = ''
}

const filteredMembers = computed(() => {
	if (!searchKeyword.value.trim()) {
		return members.value
	}
	const keyword = searchKeyword.value.toLowerCase()
	return members.value.filter(member => 
		member.nickName?.toLowerCase().includes(keyword)
	)
})

// ========== 选择功能 ==========
const selectedMember = ref<Member | null>(null)

const selectMember = (member: Member) => {
	if (member.role === 'admin' || member.role === 'owner') {
		uni.showToast({ title: '该成员已是管理员', icon: 'none' })
		return
	}
	selectedMember.value = member
}

const removeSelected = () => {
	selectedMember.value = null
}

// ========== 设置管理员 ==========
const handleSetAdmin = async () => {
	if (!selectedMember.value) {
		uni.showToast({ title: '请选择要设置为管理员的成员', icon: 'none' })
		return
	}

	try {
		await showConfirmDialog({
			title: '确认设置',
			message: `确定要将 ${selectedMember.value.nickName} 设置为管理员吗？`,
			confirmButtonText: '确定',
			cancelButtonText: '取消'
		})

		loading.value = true
		const res = await setGroupAdmin(groupId.value, selectedMember.value.userId)
		
		if (res.code === 200) {
			uni.showToast({ title: '设置管理员成功', icon: 'success' })
			setTimeout(() => {
				uni.navigateBack()
			}, 1500)
		} else {
			uni.showToast({ title: res.message || '设置失败', icon: 'none' })
		}
	} catch (error: any) {
		// 用户取消确认
		if (error === 'cancel') return
		
		console.error('设置管理员失败', error)
		uni.showToast({ title: '设置失败，请重试', icon: 'none' })
	} finally {
		loading.value = false
	}
}

// ========== 返回 ==========
const onClickLeft = () => {
	uni.navigateBack()
}

// ========== 初始化 ==========
onMounted(() => {
	fetchMembers()
})
</script>

<style lang="scss" scoped>
.confirm-btn {
	color: #ff6b35;
	font-size: 14px;
	padding: 0 4px;
}

.search-bar {
	padding: 8px 12px;
	background: #fff;
}

.selected-section {
	padding: 12px 16px;
	background: #fff;
	border-bottom: 8px solid #f5f5f5;

	.section-title {
		font-size: 14px;
		font-weight: 600;
		color: #333;
		margin-bottom: 12px;
	}

	.selected-item {
		position: relative;
		display: flex;
		align-items: center;
		gap: 12px;
		padding: 8px 12px;
		background: #f9f9f9;
		border-radius: 8px;

		.selected-avatar-placeholder {
			width: 48px;
			height: 48px;
			border-radius: 50%;
			background: linear-gradient(135deg, #a1c4fd, #c2e9fb);
			display: flex;
			align-items: center;
			justify-content: center;
			font-size: 18px;
			color: #fff;
			flex-shrink: 0;
		}

		.selected-nickname {
			font-size: 16px;
			color: #333;
			font-weight: 500;
			flex: 1;
		}

		.remove-icon {
			width: 24px;
			height: 24px;
			background: #ff4444;
			color: #fff;
			border-radius: 50%;
			display: flex;
			align-items: center;
			justify-content: center;
			font-size: 16px;
			font-weight: bold;
			cursor: pointer;
		}
	}
}

.member-section {
	padding: 12px 16px;
	background: #fff;

	.section-title {
		font-size: 14px;
		font-weight: 600;
		color: #333;
		margin-bottom: 12px;
	}

	.member-list {
		.member-item {
			display: flex;
			align-items: center;
			justify-content: space-between;
			padding: 12px 0;
			border-bottom: 1px solid #f0f0f0;

			&:last-child {
				border-bottom: none;
			}

			&.member-disabled {
				opacity: 0.45;
				pointer-events: none;
			}

			.member-info {
				display: flex;
				align-items: center;
				gap: 12px;
				flex: 1;

				.member-avatar-placeholder {
					width: 48px;
					height: 48px;
					border-radius: 50%;
					background: linear-gradient(135deg, #a1c4fd, #c2e9fb);
					display: flex;
					align-items: center;
					justify-content: center;
					font-size: 18px;
					color: #fff;
					flex-shrink: 0;
				}

				.member-details {
					flex: 1;
					display: flex;
					flex-direction: column;
					gap: 4px;

					.member-nickname {
						font-size: 16px;
						color: #333;
						font-weight: 500;
					}

					.member-role {
						font-size: 12px;
						color: #999;
					}
				}
			}

			:deep(.member-radio) {
				.van-radio__icon--checked .van-icon {
					background-color: #ff6b35;
					border-color: #ff6b35;
				}
			}
		}
	}
}

.loading {
	position: fixed;
	top: 50%;
	left: 50%;
	transform: translate(-50%, -50%);
}
</style>