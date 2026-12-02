import request from "@/utils/request";

export interface ReportCreateRequest {
  targetType: string;
  targetId: number;
  reasonType: string;
  reason?: string;
  mediaIds?: number[];
}

// 我的举报记录
export const myReports = (params?: any) => {
  return request({
    url: `/api/v1/reports`,
    method: "GET",
    params,
    isToken: true
  });
};

// 提交举报
export const createReport = (data: ReportCreateRequest, silent = false) => {
  return request({
    url: `/api/v1/reports`,
    method: "POST",
    data,
    isToken: true,
    silent,
  });
};

// 举报详情
export const reportDetail = (id: number) => {
  return request({
    url: `/api/v1/reports/${id}`,
    method: "GET",
    isToken: true
  });
};
