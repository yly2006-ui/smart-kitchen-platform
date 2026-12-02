/**
 * OSS 分片直传工具
 * 使用 ali-oss SDK 处理签名和上传，前端直接上传到 OSS
 */

import OSS from "ali-oss";

interface MultipartInitResult {
  sessionId: string;
  objectKey: string;
  checkpointKey?: string;
  partSize?: number;
  sts: {
    accessKeyId: string;
    accessKeySecret: string;
    securityToken: string;
    bucket: string;
    endpoint: string;
    region: string;
  };
}

/**
 * 完整分片上传流程：后台 init → OSS 分片上传（ali-oss SDK） → 后台 complete
 * @param file 要上传的文件
 * @param onProgress 进度回调 (0-100)
 * @param initFn 后台初始化接口
 * @param completeFn 后台完成接口
 * @returns { mediaId, ... }
 */
export async function multipartUploadVideo(
  file: File | Blob,
  onProgress: (percent: number) => void,
  initFn: (data: { fileName: string; fileSize: number; contentType?: string; fingerprint: string }) => Promise<any>,
  completeFn: (data: { sessionId: string; objectKey?: string }) => Promise<any>,
): Promise<{ mediaId: number; [key: string]: any }> {
  const fileName = (file as File).name || "video.mp4";
  const fileSize = file.size;

  // 1. 后台初始化分片上传，获取 STS 凭证和 objectKey
  const initRes = await initFn({
    fileName,
    fileSize,
    contentType: (file as File).type || "video/mp4",
    fingerprint: `${fileName}_${fileSize}_${(file as File).lastModified || 0}`,
  });

  const result: MultipartInitResult = initRes.data || initRes;
  const { sessionId, objectKey, partSize, checkpointKey, sts } = result;

  // 2. 使用 ali-oss SDK 分片上传到 OSS
  const client = new OSS({
    region: sts.region,
    accessKeyId: sts.accessKeyId,
    accessKeySecret: sts.accessKeySecret,
    stsToken: sts.securityToken,
    bucket: sts.bucket,
    endpoint: sts.endpoint,
    secure: true,
    // 如果后端返回了 partSize，使用它；否则 SDK 默认 1MB
    ...(partSize ? { partSize } : {}),
  });

  // 转换为 ali-oss 可接受的文件格式
  const uploadFile = file instanceof File ? file : new File([file], fileName);

  await client.multipartUpload(objectKey, uploadFile, {
    progress: (p: number, _checkpoint: any) => {
      onProgress(Math.round(p * 100));
    },
    // 断点续传：如果后端返回了 checkpointKey，传入
    ...(checkpointKey
      ? {
          checkpoint: JSON.parse(
            localStorage.getItem(`oss_checkpoint_${checkpointKey}`) || "null",
          ),
        }
      : {}),
  });

  // 3. 后台完成（创建资源记录，触发转码）
  const completeRes = await completeFn({ sessionId, objectKey });
  const mediaId = completeRes.data?.id ?? completeRes.mediaId;

  return { mediaId, ...(completeRes.data || completeRes) };
}
