<template>
	<view class="container">
		<view class="header">
			<text class="title">历史短信</text>
		</view>
		<view class="content">
			<text class="placeholder">历史短信功能开发中...</text>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				
			}
		},
		onLoad() {
			
		},
		methods: {
			
		}
	}
</script>

<style>
	.container {
		padding: 20rpx;
		background-color: #f5f5f5;
		min-height: 100vh;
	}
	
	.header {
		background-color: #fff;
		padding: 30rpx;
		border-radius: 10rpx;
		margin-bottom: 20rpx;
		box-shadow: 0 2rpx 10rpx rgba(0,0,0,0.1);
	}
	
	.title {
		font-size: 36rpx;
		font-weight: bold;
		color: #333;
	}
	
	.content {
		background-color: #fff;
		padding: 40rpx;
		border-radius: 10rpx;
		text-align: center;
		box-shadow: 0 2rpx 10rpx rgba(0,0,0,0.1);
	}
	
	.placeholder {
		font-size: 28rpx;
		color: #999;
	}
</style>
