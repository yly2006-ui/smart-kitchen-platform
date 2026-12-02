import { getToken, removeToken } from "./auth";
import env from "./env";

// 请求配置类型
interface RequestOptions {
  url: string;
  method?: "GET" | "POST" | "PUT" | "DELETE";
  data?: any;
  params?: any;
  isToken?: boolean;
  silent?: boolean;
  file?: boolean;
  header?: any;
}

// 响应结果类型
interface ResponseResult {
  code: number;
  msg: string;
  [key: string]: any;
}

/**
 * 基础请求封装
 */
export default function request(
  options: RequestOptions,
): Promise<ResponseResult> {
  const {
    url,
    method = "GET",
    data = {},
    params = {},
    isToken,
    silent,
    header = {},
    file,
  } = options;

  const mergeData = { ...data, ...params };

  // 需要携带 token
  if (isToken) {
    header["Authorization"] = getToken() || "";
  }

  // GET 请求手动拼接 query string，避免 uni.request 在部分平台未序列化 data 导致参数丢失
  let finalUrl = env.BASE_URL + url;
  if (method === "GET" && Object.keys(mergeData).length > 0) {
    const qs = Object.entries(mergeData)
      .filter(([, v]) => v !== undefined && v !== null && v !== "")
      .map(([k, v]) => `${encodeURIComponent(k)}=${encodeURIComponent(String(v))}`)
      .join("&");
    if (qs) {
      finalUrl += (url.includes("?") ? "&" : "?") + qs;
    }
  }

  return new Promise((resolve, reject) => {
    uni.request({
      url: finalUrl,
      method,
      data: method !== "GET" ? mergeData : undefined,
      header,
      success(xhr) {
        const res = xhr.data as ResponseResult;
        if (res.code && res.code !== 200) {
          if (res.code === 401) {
            handleUnAuth(res);
          } else if (!silent) {
            handleCommonError(res);
          }
          return reject(res);
        }

        resolve(res);
      },
      fail(xhr) {
        console.error(xhr);
        if (!silent) {
          handleCommonError({
            msg: "服务器异常，请稍后再试",
          });
        }
        reject(xhr);
      },
    });
  });
}

// ===== 新增：文件上传 =====
export function uploadFile(options: {
  url: string;
  filePath: string | File;
  name?: string;
  formData?: Record<string, any>;
  isToken?: boolean;
  silent?: boolean;
  onProgress?: (percent: number) => void;
}): Promise<ResponseResult> {
  const {
    url,
    filePath,
    name = "file",
    formData = {},
    isToken = true,
    silent = false,
    onProgress,
  } = options;
  const headers: Record<string, string> = {};

  if (isToken) {
    headers["Authorization"] = getToken() || "";
  }

  return new Promise((resolve, reject) => {
    const fd = new FormData();
    fd.append(name, filePath as File);
    Object.keys(formData).forEach((k) => fd.append(k, formData[k]));

    const xhr = new XMLHttpRequest();
    xhr.open("POST", env.BASE_URL + url);
    if (headers["Authorization"]) {
      xhr.setRequestHeader("Authorization", headers["Authorization"]);
    }

    // 上传进度
    if (onProgress) {
      xhr.upload.onprogress = (e) => {
        if (e.lengthComputable) {
          onProgress(Math.round((e.loaded / e.total) * 100));
        }
      };
    }

    xhr.onload = () => {
      try {
        const res = JSON.parse(xhr.responseText) as ResponseResult;
        if (res.code && res.code !== 200) {
          if (res.code === 401) {
            removeToken();
            uni.showModal({
              title: "提示",
              content: "登录过期，请重新登录",
              showCancel: false,
              success() {
                uni.navigateTo({ url: "/pages/login/login" });
              },
            });
          } else if (!silent) {
            uni.showToast({ title: res.msg, icon: "none", mask: true });
          }
          return reject(res);
        }
        resolve(res);
      } catch {
        reject(new Error("响应解析失败"));
      }
    };
    xhr.onerror = () => reject(new Error("网络异常"));
    xhr.send(fd);
  });
}
import { showConfirmDialog } from "vant";
/**
 * 401 未授权处理
 */
function handleUnAuth(res: ResponseResult): void {
  removeToken();
  showConfirmDialog({
    message: "登录过期，请重新登录",
  }).then(() => {
    uni.navigateTo({
      url: "/pages/login/login",
    });
  })
  .catch(() => {});
}

/**
 * 通用错误提示
 */
function handleCommonError(res: { msg: string }): void {
  uni.showToast({
    title: res.msg,
    icon: "none",
    mask: true,
  });
}
