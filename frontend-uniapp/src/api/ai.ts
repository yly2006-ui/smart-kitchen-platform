import request from "@/utils/request";
//AI食物识图
export const recognizeFood = (data : any) => {
	return request({
		url: `/api/v1/ai/recognize-food`,
		method: "POST",
		data,
		isToken:true
	});
};

//AI饮食问答
export const dietQuestion = (data : any) => {
	return request({
		url: `/api/v1/ai/chat`,
		method: "POST",
		data,
		isToken:true
	});
};

//AI饮食问答流式输出
export const dietQuestionStream = (data : any) => {
	return request({
		url: `/api/v1/ai/chat/stream`,
		method: "POST",
		data,
		isToken:true
	});
};

//AI推荐提问
export const recommendQuestion = () => {
	return request({
		url: `/api/v1/ai/recommended-questions`,
		method: "GET",
		isToken:true
	});
};

//我的识图历史
export const recognizeHistory = (params ?: any) => {
	return request({
		url: `/api/v1/ai/recognitions`,
		method: "GET",
		params,
		isToken:true
	});
};

//我的AI对话记录
export const chatHistory = (params ?: any) => {
	return request({
		url: `/api/v1/ai/conversations`,
		method: "GET",
		params,
		isToken:true
	});
};

//AI对话详情
export const chatDetail = (id : string) => {
	return request({
		url: `/api/v1/ai/conversations/${id}`,
		method: "GET",
		isToken:true
	});
};

//删除AI对话
export const deleteChat = (id : string) => {
	return request({
		url: `/api/v1/ai/conversations/${id}`,
		method: "DELETE",
		isToken:true
	});
};

//删除识图历史
export const deleteRecHistory = (id : string) => {
	return request({
		url: `/api/v1/ai/recognitions/${id}`,
		method: "DELETE",
		isToken:true
	});
};