import request from "@/utils/request";

// 打卡记录列表
export const getCheckinList = () => {
  return request({
    url: "/api/v1/checkins",
    method: "GET",
    isToken: true,
  });
};

// 打卡记录详情
export const getCheckinDetail = (id: number) => {
  return request({
    url: `/api/v1/checkins/${id}`,
    method: "GET",
    isToken: true,
  });
};

// 编辑打卡记录
export const updateCheckin = (id: number, data: { note?: string; mediaIds?: number[] }) => {
  return request({
    url: `/api/v1/checkins/${id}`,
    method: "PUT",
    data,
    isToken: true,
  });
};

// 删除打卡记录
export const deleteCheckin = (id: number) => {
  return request({
    url: `/api/v1/checkins/${id}`,
    method: "DELETE",
    isToken: true,
  });
};

// 打卡统计
export const getCheckinStats = () => {
  return request({
    url: "/api/v1/checkins/stats",
    method: "GET",
    isToken: true,
  });
};

// 打卡日历
export const getCheckinCalendar = (yearMonth: string) => {
  return request({
    url: "/api/v1/checkins/calendar",
    method: "GET",
    params: { yearMonth },
    isToken: true,
  });
};