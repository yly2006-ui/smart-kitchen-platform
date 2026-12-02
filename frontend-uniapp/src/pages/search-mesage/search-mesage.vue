<template>
	<view>
		<!-- 搜索页 -->
		<van-search :clearable="false" style="padding-right: 10px;" v-model="searchParams.keyword"
			placeholder="请输入搜索关键词" background="#fff" shape="round" @update:model-value="debouncedSearchMessages">
			<template #left>
				<van-icon style="margin-right: 10px;" name="arrow-left" @click="onClickLeft" />
			</template>
		</van-search>
		<!-- 搜索结果 -->
		<view class="result-content" v-if="!!searchParams.keyword">
			<!-- 群聊 -->
			<view class="section" v-if="searchResult.groupList.length>0">
				<view class="section-title">
					群聊
				</view>
				<view class="list-item" v-for="item in searchResult.groupList" @click="goToGroupChat(item)">
					<view class="avatar group" :style="{ backgroundColor: item.groupColor }">
						{{ item.groupIcon }}
					</view>
					<view class="info">
						<view class="top-row">
							<view class="name">{{ item.groupName }}</view>
							<text class="time">{{ item.relativeTime }}</text>
						</view>
						<view class="last-msg">
							{{ item.lastMessagePreview }}
						</view>
					</view>
					<view class="unread" v-if="item.unreadCount > 0">
						{{ item.unreadCount }}
					</view>
				</view>
			</view>
			<!-- 私信 -->
			<view class="section" v-if="searchResult.privateList.length>0">
				<view class="section-title">
					私信
				</view>
				<view class="list-item" v-for="item in searchResult.privateList" @click="goToPrivateChat(item)">
					<van-badge v-if="item.isOnline" dot position="bottom-right" color="#52c41a">
						<view class="avatar">
							<van-image lazy-load round width="48" height="48" :src="item.targetAvatarUrl" />
						</view>
					</van-badge>
					<view class="avatar" v-else>
						<van-image lazy-load round width="48" height="48" :src="item.targetAvatarUrl" />
					</view>
					<view class="info">
						<view class="top-row">
							<text class="name">
								{{ item.targetNickname }}
							</text>
							<text class="time">{{ item.relativeTime }}</text>
						</view>
						<view class="last-msg">
							{{ item.lastMessagePreview }}
						</view>
					</view>
					<view class="unread" v-if="item.unreadCount > 0">
						{{ item.unreadCount }}
					</view>
				</view>
			</view>
		</view>
	</view>
</template>

<script setup>
	import {
		search
	} from '@/api/messages'
	import {
		ref
	} from 'vue';

	//返回
	const onClickLeft = () => history.back();

	// 搜索条件
	const searchParams = ref({
		keyword: "",
		scene: "",
		page: null,
		pageSize: null,
	})
	//搜索结果
	const searchResult = ref({
		groupList: [],
		privateList: []
	})
	const searchMessages = async () => {
		const res = await search(searchParams.value)
		console.log(res.data);
		searchResult.value = res.data
	}

	// 防抖工具函数（uni-app 全端兼容，仅用 setTimeout/clearTimeout）
	function debounce(fn, delay = 500) {
		let timer = null
		return (...args) => {
			if (timer) clearTimeout(timer)
			timer = setTimeout(() => {
				fn(...args)
				timer = null
			}, delay)
		}
	}

	const debouncedSearchMessages = debounce(searchMessages)

	// 跳转私聊
	const goToPrivateChat = (item) => {
		uni.navigateTo({
			url: `/pages/tab-message/chat-window/chat-window?conversationId=${item.conversationId}&type=private&title=${encodeURIComponent(item.targetNickname)}`
		})
	}

	// 跳转群聊
	const goToGroupChat = (item) => {
		uni.navigateTo({
			url: `/pages/tab-message/chat-window/chat-window?conversationId=${item.conversationId}&type=group&groupId=${item.groupId}&title=${encodeURIComponent(item.groupName)}&groupIcon=${encodeURIComponent(item.groupIcon || '')}&groupColor=${encodeURIComponent(item.groupColor || '')}`
		})
	}
</script>

<style lang="scss" scoped>
	.section-title {
		font-size: 15px;
		color: #777;
		padding: 16px 16px 8px;
	}

	.avatar {
		width: 48px;
		height: 48px;
		border-radius: 50%;
		flex-shrink: 0;
		display: flex;
		align-items: center;
		justify-content: center;
		font-size: 20px;
		position: relative;
	}

	.group {
		border-radius: 12px;
	}

	.list-item {
		display: flex;
		align-items: center;
		gap: 12px;
		padding: 14px 16px;
		background: #fff;
		border-bottom: 1px solid #f8f8f8;
	}

	.info {
		flex: 1;
		min-width: 0;

		.top-row {
			display: flex;
			justify-content: space-between;
			align-items: center;
			margin-bottom: 4px;

			.name {
				font-size: 15px;
				font-weight: 500;
				color: #333;
			}

			.time {
				font-size: 11px;
				color: #ccc;
			}
		}

		.last-msg {
			font-size: 13px;
			color: #999;
			white-space: nowrap;
			overflow: hidden;
			text-overflow: ellipsis;
		}
	}

	.unread {
		min-width: 20px;
		height: 20px;
		padding: 0 5px;
		border-radius: 10px;
		background-color: #ee0a24;
		color: #fff;
		font-size: 12px;
		line-height: 20px;
		text-align: center;
		flex-shrink: 0;
	}
</style>