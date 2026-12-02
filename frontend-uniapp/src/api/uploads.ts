import request from "@/utils/request";
import { uploadFile } from "@/utils/request";

//上传视频
export const uploadVideo = (data: any) => {
  return request({
    url: `/api/v1/uploads/videos`,
    method: "POST",
    data,
  });
};

//上传视频文件（支持进度回调的 after-read 即时上传）
export const uploadVideoFile = (
  filePath: File,
  onProgress?: (percent: number) => void,
  silent?: boolean,
) => {
  return uploadFile({
    url: "/api/v1/uploads/videos",
    filePath,
    name: "file",
    isToken: true,
    silent,
    onProgress,
  });
};

//初始化视频分片直传（获取 OSS 凭证和 objectKey）
export const initVideoMultipart = (data: {
  fileName: string;
  fileSize: number;
  contentType?: string;
  fingerprint: string;
}) => {
  return request({
    url: `/api/v1/uploads/videos/multipart/init`,
    method: "POST",
    data,
    isToken: true,
  });
};

//完成视频分片直传（通知服务端 OSS 上传已完成，创建资源记录）
export const completeVideoMultipart = (data: {
  sessionId: string;
  objectKey?: string;
}) => {
  return request({
    url: `/api/v1/uploads/videos/multipart/complete`,
    method: "POST",
    data,
    isToken: true,
  });
};

//取消视频分片上传会话
export const cancelVideoUploadSession = (sessionId: string) => {
  return request({
    url: `/api/v1/uploads/videos/multipart/${sessionId}/cancel`,
    method: "POST",
  });
};

//上传图片
export const uploadImage = (
  filePath: File,
  onProgress?: (percent: number) => void,
  silent?: boolean,
) => {
  return uploadFile({
    url: "/api/v1/uploads/images",
    filePath,
    name: "file",
    isToken: true,
    silent,
    onProgress,
  });
};
//上传语音
export const uploadAudio = (data: any) => {
  return request({
    url: `/api/v1/uploads/audios`,
    method: "POST",
    data,
  });
};

//查询上传资源信息
export const uploadResourceInfo = (mediaId: string | number) => {
  return request({
    url: `/api/v1/uploads/${mediaId}`,
    method: "GET",
  });
};

//查询视频分片上传会话
export const videoUploadSessionInfo = (sessionId: string) => {
  return request({
    url: `/api/v1/uploads/videos/multipart/${sessionId}`,
    method: "GET",
  });
};
