import request from "@/utils/request";

/**
 * 发布动态
 * @param data.content       动态文本内容
 * @param data.mediaIds      图片/视频ID列表
 * @param data.relatedRecipeId 关联菜谱ID
 * @param data.topics        话题标签，如['打卡', '减脂']
 * @param data.location      位置信息
 * @param data.visibility    可见性: public-公开 / friends-仅好友 / private-私密
 */
export const publishFeed = (data: {
  content: string;
  mediaIds?: number[];
  relatedRecipeId?: number;
  topics?: string[];
  location?: string;
  visibility?: string;
}) => {
  return request({
    url: "/api/v1/posts",
    method: "POST",
    data,
    isToken: true,
  });
};
